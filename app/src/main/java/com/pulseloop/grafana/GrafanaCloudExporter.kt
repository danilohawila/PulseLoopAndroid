package com.pulseloop.grafana

import android.content.Context
import com.pulseloop.data.PulseLoopDatabase
import com.pulseloop.mqtt.MqttDiscovery
import com.pulseloop.mqtt.MqttExporter
import com.pulseloop.mqtt.MqttPrefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Pushes the current health snapshot to Grafana Cloud's Influx line-protocol write
 * endpoint (`/api/v1/push/influx/write`) over HTTPS.
 *
 * The snapshot and the sensor selection are the MQTT exporter's own
 * [MqttExporter.collectSnapshot] / `MqttDiscovery.sensorsFor` — one source of truth for
 * what is exported, so the two integrations cannot disagree about which metrics exist.
 * Only real ring data rides along, for the same reason as MQTT: demo/seeded rows are
 * filtered by the shared snapshot builders.
 */
object GrafanaCloudExporter {

    sealed class Result {
        data class Success(val fieldCount: Int) : Result()
        data object Skipped : Result()
        data class Failure(
            val reason: String,
            val error: Throwable? = null
        ) : Result()
    }

    private val LINE_BODY = "text/plain; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Collects the current snapshot from the local database and pushes it to the
     * configured endpoint. Updates the store's publish bookkeeping on success/failure.
     * Never swallows [CancellationException].
     */
    suspend fun publishNow(context: Context): Result = withContext(Dispatchers.IO) {
        val store = GrafanaCloudPrefsStore.get(context)
        val prefs = store.current
        if (!prefs.isConfigured) {
            return@withContext Result.Failure("Endpoint URL is required")
        }
        val db = PulseLoopDatabase.getInstance(context)
        val device = db.deviceDao().currentReal()
            ?: return@withContext Result.Failure("No paired ring found")

        val snapshot = MqttExporter.collectSnapshot(db, device)
        // Default MqttPrefs: the Grafana path has no name override of its own, so the
        // slug is derived from the device's display name exactly as MQTT would.
        val identity = MqttDiscovery.resolveDeviceIdentity(device, MqttPrefs())
        val sensors = MqttDiscovery.sensorsFor(device, snapshot)
        val fields = GrafanaLineProtocol.buildFields(snapshot, sensors)
        if (fields.isEmpty()) return@withContext Result.Skipped
        val line = GrafanaLineProtocol.buildLine(fields, identity.slug)

        val fieldCount = fields.size
        val authorization = authorizationHeader(prefs.username.trim(), store.getToken())
        try {
            post(prefs.normalizedEndpointUrl, authorization, line)
            store.update {
                it.copy(
                    lastPublishAt = System.currentTimeMillis(),
                    lastPublishSummary = "$fieldCount field(s)",
                    lastError = null,
                )
            }
            Result.Success(fieldCount)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            val message = t.message ?: t.javaClass.simpleName
            store.update { it.copy(lastError = message) }
            Result.Failure("Push failed: $message", t)
        }
    }

    /**
     * Basic auth for Grafana Cloud (metrics instance ID + access policy token);
     * bare bearer token when no username is set, for token-only self-hosted endpoints.
     */
    internal fun authorizationHeader(username: String, token: String): String? = when {
        username.isNotEmpty() && token.isNotEmpty() -> Credentials.basic(username, token)
        token.isNotEmpty() -> "Bearer $token"
        else -> null
    }

    /**
     * Posts one line-protocol body. Exposed [internal] for MockWebServer tests; the URL
     * is taken verbatim so a test server's URL works unchanged.
     *
     * @throws IOException on transport failure; any non-2xx response also throws with
     *   the status code in the message so callers surface it as a push failure.
     */
    @Throws(IOException::class)
    internal fun post(endpointUrl: String, authorization: String?, body: String) {
        val request = Request.Builder()
            .url(endpointUrl)
            .post(body.toRequestBody(LINE_BODY))
            .apply {
                if (authorization != null) header("Authorization", authorization)
            }
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}: ${response.message}")
            }
        }
    }
}
