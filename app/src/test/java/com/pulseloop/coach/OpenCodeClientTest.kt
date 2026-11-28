package com.pulseloop.coach.opencode

import com.pulseloop.coach.openai.FunctionCallOutput
import com.pulseloop.coach.openai.ResponsesError
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests the Responses-API → OpenCode Chat Completions payload conversion and response ingestion.
 */
class OpenCodeClientTest {

    private fun msg(role: String, content: String) = JsonObject(mapOf(
        "role" to JsonPrimitive(role),
        "content" to JsonPrimitive(content),
    ))

    private fun request(
        input: List<JsonObject>,
        tools: List<JsonObject> = emptyList(),
        textFormat: JsonObject? = null,
        previousResponseId: String? = null,
        reasoning: JsonObject? = null,
    ) = JsonObject(buildMap {
        put("model", JsonPrimitive("claude-sonnet-5-5"))
        put("input", JsonArray(input))
        put("tools", JsonArray(tools))
        textFormat?.let { put("text", JsonObject(mapOf("format" to it))) }
        previousResponseId?.let { put("previous_response_id", JsonPrimitive(it)) }
        reasoning?.let { put("reasoning", it) }
    })

    private val functionTool = JsonObject(mapOf(
        "type" to JsonPrimitive("function"),
        "name" to JsonPrimitive("get_hr"),
        "description" to JsonPrimitive("desc"),
        "parameters" to JsonObject(mapOf("type" to JsonPrimitive("object"))),
        "strict" to JsonPrimitive(true),
    ))

    private fun chatResponse(
        content: String? = "hello",
        toolCalls: JsonArray? = null,
        id: String = "gen-123",
        usage: JsonObject? = null,
    ) = JsonObject(buildMap {
        put("id", JsonPrimitive(id))
        put("choices", JsonArray(listOf(JsonObject(mapOf(
            "message" to JsonObject(buildMap {
                put("role", JsonPrimitive("assistant"))
                put("content", content?.let { JsonPrimitive(it) } ?: JsonNull)
                toolCalls?.let { put("tool_calls", it) }
            }),
        )))))
        usage?.let { put("usage", it) }
    })

    @Test
    fun testDeveloperFoldsIntoSystemAndSchemaInstructionAppended() {
        val client = OpenCodeClient("oc_sk_test", model = "claude-sonnet-5-5")
        val body = client.buildRequestBody(request(listOf(
            msg("system", "SYS"), msg("developer", "DEV"), msg("user", "hi"),
        )))

        assertEquals("claude-sonnet-5-5", body["model"]!!.jsonPrimitive.content)
        val messages = body["messages"]!!.jsonArray.map { it.jsonObject }
        assertEquals(listOf("system", "system", "user", "system"),
            messages.map { it["role"]!!.jsonPrimitive.content })
        assertTrue(messages.last()["content"]!!.jsonPrimitive.content.contains("coach_response"))
    }

    @Test
    fun testReasoningMapsToReasoningEffort() {
        val client = OpenCodeClient("oc_sk_test")
        val body = client.buildRequestBody(request(
            listOf(msg("user", "hi")),
            reasoning = JsonObject(mapOf("effort" to JsonPrimitive("high"))),
        ))
        assertEquals("high", body["reasoning_effort"]!!.jsonPrimitive.content)
    }

    @Test
    fun testResponseFormatOmittedDuringToolRoundsAndPresentOnFinalRound() {
        val format = JsonObject(mapOf(
            "type" to JsonPrimitive("json_schema"),
            "name" to JsonPrimitive("coach_response"),
            "schema" to JsonObject(mapOf("type" to JsonPrimitive("object"))),
            "strict" to JsonPrimitive(true),
        ))
        val client = OpenCodeClient("oc_sk_test")
        val withTools = client.buildRequestBody(request(
            listOf(msg("user", "hi")), tools = listOf(functionTool), textFormat = format,
        ))
        assertNull(withTools["response_format"])
        assertNotNull(withTools["tools"])

        val withoutTools = OpenCodeClient("oc_sk_test").buildRequestBody(request(
            listOf(msg("user", "hi")), tools = emptyList(), textFormat = format,
        ))
        assertNotNull(withoutTools["response_format"])
    }

    @Test
    fun testIngestsUsageWithExactOpenCodeCostAndCacheRead() {
        val client = OpenCodeClient("oc_sk_test")
        val usageJson = JsonObject(mapOf(
            "prompt_tokens" to JsonPrimitive(1200),
            "completion_tokens" to JsonPrimitive(300),
            "cost" to JsonPrimitive(0.00412),
            "opencode" to JsonObject(mapOf(
                "billing_source" to JsonPrimitive("balance"),
                "tokens" to JsonObject(mapOf(
                    "input" to JsonPrimitive(400),
                    "output" to JsonPrimitive(300),
                    "cache_read" to JsonPrimitive(800),
                )),
            )),
        ))
        val response = client.ingestResponse(chatResponse(content = """{"title":"ok"}""", usage = usageJson))
        val usage = response.usage!!
        assertEquals(1200, usage.inputTokens)
        assertEquals(300, usage.outputTokens)
        assertEquals(800, usage.cachedInputTokens)
        assertEquals(0.00412, usage.reportedCostUSD!!, 1e-7)
    }

    @Test
    fun testIngestsToolCallsAndContinuationReplaysAssistant() {
        val client = OpenCodeClient("oc_sk_test")
        client.buildRequestBody(request(listOf(msg("user", "hi"))))
        val toolCalls = JsonArray(listOf(JsonObject(mapOf(
            "id" to JsonPrimitive("call_1"),
            "type" to JsonPrimitive("function"),
            "function" to JsonObject(mapOf(
                "name" to JsonPrimitive("get_hr"),
                "arguments" to JsonPrimitive("""{"days":7}"""),
            )),
        ))))
        val response = client.ingestResponse(chatResponse(content = null, toolCalls = toolCalls))
        val call = response.output.filterIsInstance<FunctionCallOutput>().single()
        assertEquals("get_hr", call.name)
        assertEquals("call_1", call.callId)

        val toolResult = JsonObject(mapOf(
            "type" to JsonPrimitive("function_call_output"),
            "call_id" to JsonPrimitive("call_1"),
            "output" to JsonPrimitive("""{"avg":61}"""),
        ))
        val nextBody = client.buildRequestBody(request(
            listOf(toolResult), previousResponseId = response.id,
        ))
        val messages = nextBody["messages"]!!.jsonArray.map { it.jsonObject }
        assertEquals("assistant", messages[messages.size - 2]["role"]!!.jsonPrimitive.content)
        assertEquals("tool", messages.last()["role"]!!.jsonPrimitive.content)
    }

    @Test
    fun testStripsThinkingTagsFromContent() {
        val client = OpenCodeClient("oc_sk_test")
        val response = client.ingestResponse(chatResponse(content = "<think>internal</think>{\"ok\":true}"))
        assertEquals("{\"ok\":true}", response.outputText)
    }

    @Test
    fun testUpstreamErrorOn200Throws() {
        val client = OpenCodeClient("oc_sk_test")
        val root = JsonObject(mapOf(
            "error" to JsonObject(mapOf("message" to JsonPrimitive("EntitlementError: OpenCode Go subscription required."))),
        ))
        try {
            client.ingestResponse(root)
            fail("Expected ResponsesError.Decoding")
        } catch (e: ResponsesError.Decoding) {
            assertTrue(e.msg.contains("EntitlementError"))
        }
    }

    @Test
    fun testImagePartsMapToImageUrl() {
        val content = JsonArray(listOf(
            JsonObject(mapOf("type" to JsonPrimitive("input_text"), "text" to JsonPrimitive("look"))),
            JsonObject(mapOf(
                "type" to JsonPrimitive("input_image"),
                "image_url" to JsonPrimitive("data:image/jpeg;base64,QUJD"),
            )),
        ))
        val item = JsonObject(mapOf("role" to JsonPrimitive("user"), "content" to content))
        val body = OpenCodeClient("oc_sk_test").buildRequestBody(request(listOf(item)))

        val parts = body["messages"]!!.jsonArray[0].jsonObject["content"]!!.jsonArray
        assertEquals("text", parts[0].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("image_url", parts[1].jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("data:image/jpeg;base64,QUJD",
            parts[1].jsonObject["image_url"]!!.jsonObject["url"]!!.jsonPrimitive.content)
    }

    @Test
    fun testCustomCallerSchemaReplacesCoachResponseInstruction() {
        val mealFormat = JsonObject(mapOf(
            "type" to JsonPrimitive("json_schema"),
            "name" to JsonPrimitive("meal_estimate"),
            "schema" to JsonObject(mapOf(
                "type" to JsonPrimitive("object"),
                "required" to JsonArray(listOf(JsonPrimitive("calories"))),
            )),
            "strict" to JsonPrimitive(true),
        ))
        val body = OpenCodeClient("oc_sk_test").buildRequestBody(request(
            listOf(msg("user", "apple")), textFormat = mealFormat,
        ))
        val messages = body["messages"]!!.jsonArray.map { it.jsonObject }
        val lastSystem = messages.last()["content"]!!.jsonPrimitive.content
        assertTrue(lastSystem.contains("meal_estimate"))
        assertFalse(lastSystem.contains("coach_response"))
    }

    @Test
    fun testToolCallArgumentsAsJsonObjectAreReEncoded() {
        val client = OpenCodeClient("oc_sk_test")
        client.buildRequestBody(request(listOf(msg("user", "hi"))))
        val toolCalls = JsonArray(listOf(JsonObject(mapOf(
            "id" to JsonPrimitive("call_obj"),
            "type" to JsonPrimitive("function"),
            "function" to JsonObject(mapOf(
                "name" to JsonPrimitive("get_hr"),
                "arguments" to JsonObject(mapOf("days" to JsonPrimitive(7))),
            )),
        ))))
        val response = client.ingestResponse(chatResponse(content = null, toolCalls = toolCalls))
        val call = response.output.filterIsInstance<FunctionCallOutput>().single()
        assertEquals("""{"days":7}""", call.arguments)
    }

    @Test
    fun testLeadingUnmatchedCloseThinkTagIsStripped() {
        val client = OpenCodeClient("oc_sk_test")
        val response = client.ingestResponse(chatResponse(content = "chain of thought</think>\n{\"ok\":true}"))
        assertEquals("{\"ok\":true}", response.outputText)
    }
}
