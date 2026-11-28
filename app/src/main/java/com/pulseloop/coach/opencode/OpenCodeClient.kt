package com.pulseloop.coach.opencode

import com.pulseloop.coach.config.OpenCodeConsoleModel
import com.pulseloop.coach.openai.FunctionCallOutput
import com.pulseloop.coach.openai.MessageOutput
import com.pulseloop.coach.openai.OpenAIResponse
import com.pulseloop.coach.openai.ResponseOutputItem
import com.pulseloop.coach.openai.ResponsesClient
import com.pulseloop.coach.openai.ResponsesError
import com.pulseloop.coach.openai.ResponsesHttp
import com.pulseloop.coach.openai.ResponsesToolSpecs
import com.pulseloop.coach.openai.TextContent
import com.pulseloop.coach.orchestration.CoachResponseSchema
import kotlinx.serialization.json.*
import java.util.UUID

/**
 * Adapts the app's [ResponsesClient] interface to OpenCode's **Chat Completions** gateway
 * (`https://opencode.ai/inference/openai/v1/chat/completions` for Console pay-as-you-go, and
 * `https://opencode.ai/inference/go/openai/v1/chat/completions` for OpenCode Go).
 *
 * OpenCode serves every paid and Go text model through its Chat Completions endpoint — forwarding
 * directly when the model speaks Chat Completions natively and translating when it speaks Responses,
 * Anthropic Messages, or Gemini. Sending stateless `messages` on every call also avoids relying on
 * server-side `previous_response_id` state, which fails on non-Responses or zero-data-retention
 * models.
 *
 * OpenCode Go requires clients to identify themselves with a custom `User-Agent` and send a stable
 * `x-opencode-session` header (`ses_<hex>`) for routing and prompt caching. Both Console and Go
 * report exact USD billing in `usage.cost` (and `usage.opencode.tokens`), which is mapped into
 * [com.pulseloop.coach.usage.CoachTokenUsage.reportedCostUSD].
 */
class OpenCodeClient(
    private val apiKey: String,
    private val model: String = OpenCodeConsoleModel.DEFAULT.slug,
    private val endpoint: String = CONSOLE_ENDPOINT,
    private val sessionId: String = DEFAULT_SESSION_ID,
) : ResponsesClient {
    private val json = Json { ignoreUnknownKeys = true }

    // Accumulated Chat Completions messages for this turn.
    private var messages = mutableListOf<JsonObject>()
    // Maps generated response IDs → the assistant message (content + tool_calls)
    // so a continuation turn can re-insert it before the matching tool results.
    private val storedAssistantMessage = mutableMapOf<String, JsonObject>()

    override suspend fun send(requestBody: ByteArray): OpenAIResponse {
        if (apiKey.isBlank()) throw ResponsesError.MissingAPIKey

        val req = try {
            json.parseToJsonElement(String(requestBody)).jsonObject
        } catch (_: Exception) {
            throw ResponsesError.Decoding("OpenCodeClient: invalid request body")
        }

        val body = buildRequestBody(req)
        val bodyBytes = json.encodeToString(JsonObject.serializer(), body).toByteArray()

        val responseBody = ResponsesHttp.post(endpoint, bodyBytes, mapOf(
            "Authorization" to "Bearer $apiKey",
            "User-Agent" to USER_AGENT,
            "x-opencode-session" to sessionId,
        ))

        val root = try {
            json.parseToJsonElement(responseBody).jsonObject
        } catch (_: Exception) {
            throw ResponsesError.Decoding("OpenCodeClient: response was not a JSON object")
        }
        return ingestResponse(root)
    }

    // ── Request assembly (internal for unit tests) ───────────────────────

    /** Translates one Responses-API request into the Chat Completions body,
     *  updating the accumulated conversation state. */
    internal fun buildRequestBody(req: JsonObject): JsonObject {
        val input = (req["input"] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()
        val tools = (req["tools"] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()
        val previousResponseId = (req["previous_response_id"] as? JsonPrimitive)?.contentOrNull
        val reasoningEffort = ((req["reasoning"] as? JsonObject)?.get("effort") as? JsonPrimitive)?.contentOrNull
        val callerFormat = callerJsonSchema(req)

        if (previousResponseId == null) {
            setupConversation(input, callerFormat != null)
        } else {
            appendContinuation(previousResponseId, input)
        }

        return buildChatBody(convertTools(tools), reasoningEffort, callerFormat)
    }

    internal fun callerJsonSchema(req: JsonObject): JsonObject? {
        val format = (req["text"] as? JsonObject)?.get("format") as? JsonObject ?: return null
        if ((format["type"] as? JsonPrimitive)?.contentOrNull != "json_schema") return null
        if (format["schema"] !is JsonObject) return null
        return format
    }

    // ── Conversation setup ───────────────────────────────────────────────

    private fun setupConversation(input: List<JsonObject>, callerSuppliedSchema: Boolean = false) {
        messages = mutableListOf()
        storedAssistantMessage.clear()
        for (item in input) {
            val role = (item["role"] as? JsonPrimitive)?.contentOrNull ?: continue
            if (item["content"] == null) continue
            messages.add(JsonObject(mapOf(
                "role" to JsonPrimitive(chatRole(role)),
                "content" to chatContent(item),
            )))
        }
        // Belt-and-suspenders for models on Console/Go that don't enforce `response_format`
        // out-of-band (e.g. Claude, MiniMax, Qwen): inject the schema instruction as a system
        // message so the model produces valid JSON from the prompt alone.
        val instruction = if (!callerSuppliedSchema) CoachResponseSchema.promptInstruction else ""
        if (instruction.isNotBlank()) {
            messages.add(JsonObject(mapOf(
                "role" to JsonPrimitive("system"),
                "content" to JsonPrimitive(instruction),
            )))
        }
    }

    private fun appendContinuation(previousId: String, input: List<JsonObject>) {
        storedAssistantMessage[previousId]?.let { messages.add(it) }
        for (item in input) {
            val type = (item["type"] as? JsonPrimitive)?.contentOrNull
            val callId = (item["call_id"] as? JsonPrimitive)?.contentOrNull
            val output = (item["output"] as? JsonPrimitive)?.contentOrNull
            if (type == "function_call_output" && callId != null && output != null) {
                messages.add(JsonObject(mapOf(
                    "role" to JsonPrimitive("tool"),
                    "tool_call_id" to JsonPrimitive(callId),
                    "content" to JsonPrimitive(output),
                )))
            } else {
                val role = (item["role"] as? JsonPrimitive)?.contentOrNull ?: continue
                if (item["content"] == null) continue
                messages.add(JsonObject(mapOf(
                    "role" to JsonPrimitive(chatRole(role)),
                    "content" to chatContent(item),
                )))
            }
        }
    }

    private fun chatRole(responsesRole: String): String =
        if (responsesRole == "developer") "system" else responsesRole

    private fun chatContent(item: JsonObject): JsonElement {
        val content = item["content"]
        if (content is JsonPrimitive && content.isString) return content
        val parts = (content as? JsonArray)?.mapNotNull { it as? JsonObject }
            ?: return JsonPrimitive("")
        val out = mutableListOf<JsonObject>()
        for (part in parts) {
            when ((part["type"] as? JsonPrimitive)?.contentOrNull) {
                "input_text", "text" -> {
                    (part["text"] as? JsonPrimitive)?.contentOrNull?.let {
                        out.add(JsonObject(mapOf(
                            "type" to JsonPrimitive("text"),
                            "text" to JsonPrimitive(it),
                        )))
                    }
                }
                "input_image" -> {
                    (part["image_url"] as? JsonPrimitive)?.contentOrNull?.let {
                        out.add(JsonObject(mapOf(
                            "type" to JsonPrimitive("image_url"),
                            "image_url" to JsonObject(mapOf("url" to JsonPrimitive(it))),
                        )))
                    }
                }
            }
        }
        return JsonArray(out)
    }

    // ── Tool conversion (Responses flat → Chat Completions nested) ───────

    private fun convertTools(tools: List<JsonObject>): List<JsonObject> {
        val parsed = ResponsesToolSpecs.parse(tools)
        return parsed.functions.map { spec ->
            val fn = mutableMapOf<String, JsonElement>("name" to JsonPrimitive(spec.name))
            spec.description?.let { fn["description"] = JsonPrimitive(it) }
            spec.parameters?.let { fn["parameters"] = it }
            spec.strict?.let { fn["strict"] = JsonPrimitive(it) }
            JsonObject(mapOf(
                "type" to JsonPrimitive("function"),
                "function" to JsonObject(fn),
            ))
        }
    }

    // ── Build request body ───────────────────────────────────────────────

    private fun buildChatBody(
        tools: List<JsonObject>,
        reasoningEffort: String?,
        callerFormat: JsonObject?,
    ): JsonObject {
        val allMessages = messages.toMutableList()
        if (callerFormat != null) {
            val instruction = schemaInstruction(callerFormat)
            if (instruction.isNotBlank()) {
                allMessages.add(JsonObject(mapOf(
                    "role" to JsonPrimitive("system"),
                    "content" to JsonPrimitive(instruction),
                )))
            }
        }

        val body = mutableMapOf<String, JsonElement>(
            "model" to JsonPrimitive(model),
            "messages" to JsonArray(allMessages),
        )
        if (tools.isNotEmpty()) {
            body["tools"] = JsonArray(tools)
        } else {
            // Only attach `response_format` on non-tool rounds so models whose backend lacks
            // `structured_output` or conflicts between tool calls and grammar aren't blocked.
            chatResponseFormat(callerFormat)?.let { body["response_format"] = it }
        }
        if (!reasoningEffort.isNullOrBlank()) {
            body["reasoning_effort"] = JsonPrimitive(reasoningEffort)
        }
        return JsonObject(body)
    }

    private fun chatResponseFormat(textFormat: JsonObject?): JsonObject? {
        if (textFormat == null) return null
        if ((textFormat["type"] as? JsonPrimitive)?.contentOrNull != "json_schema") return null
        val schema = textFormat["schema"] as? JsonObject ?: return null
        val jsonSchema = mutableMapOf<String, JsonElement>(
            "schema" to schema,
            "strict" to JsonPrimitive(true),
        )
        (textFormat["name"] as? JsonPrimitive)?.contentOrNull?.let {
            jsonSchema["name"] = JsonPrimitive(it)
        }
        return JsonObject(mapOf(
            "type" to JsonPrimitive("json_schema"),
            "json_schema" to JsonObject(jsonSchema),
        ))
    }

    internal fun schemaInstruction(callerFormat: JsonObject): String {
        val name = (callerFormat["name"] as? JsonPrimitive)?.contentOrNull ?: "response"
        val schema = callerFormat["schema"] as? JsonObject ?: return ""
        if (name == "coach_response" && schema == CoachResponseSchema.schema) {
            return CoachResponseSchema.promptInstruction
        }
        return "Your final answer MUST be a single JSON object (no Markdown, no code fences, " +
            "no prose before or after) matching this exact `$name` JSON Schema. Every key listed " +
            "in \"required\" must be present:\n" +
            json.encodeToString(JsonObject.serializer(), schema)
    }

    // ── Parse Chat Completions response → OpenAIResponse (internal for tests) ─

    internal fun ingestResponse(root: JsonObject): OpenAIResponse {
        (root["error"] as? JsonObject)?.let { err ->
            val msg = (err["message"] as? JsonPrimitive)?.contentOrNull ?: "unknown error"
            throw ResponsesError.Decoding("OpenCode error: $msg")
        }

        val first = (root["choices"] as? JsonArray)?.firstOrNull() as? JsonObject
        val message = first?.get("message") as? JsonObject
            ?: throw ResponsesError.Decoding(
                "OpenCodeClient: no choices in response — ${root.toString().take(300)}")

        val responseId = (root["id"] as? JsonPrimitive)?.contentOrNull
            ?.takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString()
        val outputItems = mutableListOf<ResponseOutputItem>()
        val assistantMessage = mutableMapOf<String, JsonElement>(
            "role" to JsonPrimitive("assistant"),
        )

        val content = (message["content"] as? JsonPrimitive)?.contentOrNull?.let { stripThinking(it) }
        if (!content.isNullOrEmpty()) {
            outputItems.add(MessageOutput(role = "assistant", content = listOf(TextContent(content))))
            assistantMessage["content"] = JsonPrimitive(content)
        } else {
            assistantMessage["content"] = JsonNull
        }

        val toolCalls = (message["tool_calls"] as? JsonArray)?.mapNotNull { it as? JsonObject }
        if (toolCalls != null) {
            val storedCalls = mutableListOf<JsonObject>()
            for (call in toolCalls) {
                val fn = call["function"] as? JsonObject ?: continue
                val name = (fn["name"] as? JsonPrimitive)?.contentOrNull ?: continue
                val callId = (call["id"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotEmpty() }
                    ?: ("oc_call_" + UUID.randomUUID().toString().replace("-", "").take(12))
                val args = when (val a = fn["arguments"]) {
                    is JsonPrimitive -> a.contentOrNull ?: "{}"
                    is JsonObject -> a.toString()
                    else -> "{}"
                }
                outputItems.add(FunctionCallOutput(id = callId, callId = callId, name = name, arguments = args))
                storedCalls.add(JsonObject(mapOf(
                    "id" to JsonPrimitive(callId),
                    "type" to JsonPrimitive("function"),
                    "function" to JsonObject(mapOf(
                        "name" to JsonPrimitive(name),
                        "arguments" to JsonPrimitive(args),
                    )),
                )))
            }
            if (storedCalls.isNotEmpty()) assistantMessage["tool_calls"] = JsonArray(storedCalls)
        }

        if (outputItems.isEmpty()) throw ResponsesError.EmptyOutput

        storedAssistantMessage[responseId] = JsonObject(assistantMessage)
        return OpenAIResponse(id = responseId, output = outputItems, usage = usage(root))
    }

    /**
     * Maps OpenCode's `usage` block. OpenCode reports `prompt_tokens`, `completion_tokens`,
     * `cost` (exact USD charged to balance, or 0 on Go within allowance), and
     * `opencode.tokens.cache_read`.
     */
    private fun usage(root: JsonObject): com.pulseloop.coach.usage.CoachTokenUsage? {
        val usage = root["usage"] as? JsonObject ?: return null
        val ocTokens = (usage["opencode"] as? JsonObject)?.get("tokens") as? JsonObject
        val cached = (usage["prompt_tokens_details"] as? JsonObject)
            ?.get("cached_tokens")?.jsonPrimitive?.intOrNull
            ?: ocTokens?.get("cache_read")?.jsonPrimitive?.intOrNull
            ?: 0
        val cost = (usage["cost"] as? JsonPrimitive)?.doubleOrNull
        val input = usage["prompt_tokens"]?.jsonPrimitive?.intOrNull
            ?: ocTokens?.get("input")?.jsonPrimitive?.intOrNull?.plus(cached)
            ?: return null
        val output = usage["completion_tokens"]?.jsonPrimitive?.intOrNull
            ?: ocTokens?.get("output")?.jsonPrimitive?.intOrNull
            ?: return null
        return com.pulseloop.coach.usage.CoachTokenUsage(
            inputTokens = input,
            outputTokens = output,
            cachedInputTokens = cached,
            reportedCostUSD = cost,
        )
    }

    private fun stripThinking(text: String): String {
        var body = text
        val firstClose = body.indexOf("</think>")
        if (firstClose >= 0) {
            val firstOpen = body.indexOf("<think>")
            if (firstOpen < 0 || firstClose < firstOpen) body = body.substring(firstClose + 8)
        }
        val out = StringBuilder()
        var scan = 0
        while (true) {
            val open = body.indexOf("<think>", scan)
            if (open < 0) break
            out.append(body, scan, open)
            val close = body.indexOf("</think>", open + 7)
            if (close < 0) { scan = body.length; break }
            scan = close + 8
        }
        out.append(body, scan, body.length)
        return out.toString().trim()
    }

    companion object {
        const val CONSOLE_ENDPOINT = "https://opencode.ai/inference/openai/v1/chat/completions"
        const val GO_ENDPOINT = "https://opencode.ai/inference/go/openai/v1/chat/completions"
        const val USER_AGENT = "PulseLoopAndroid/1.0"

        /** Process-stable session ID (`ses_<hex>`) for OpenCode routing and prompt caching. */
        val DEFAULT_SESSION_ID: String =
            "ses_" + UUID.randomUUID().toString().replace("-", "").take(24)
    }
}
