package com.pulseloop.grafana

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Serializable Grafana Cloud push preferences for PulseLoop.
 *
 * The endpoint is the full Influx line-protocol write URL from the Grafana Cloud
 * portal, for example
 * `https://prometheus-prod-03-prod-us-central-0.grafana.net/api/v1/push/influx/write`
 * (the remote-write endpoint with its path changed from `/api/prom/push` to
 * `/api/v1/push/influx/write`). The username is the stack's metrics instance ID.
 */
@Serializable
data class GrafanaCloudPrefs(
    val enabled: Boolean = false,
    val endpointUrl: String = "",
    val username: String = "",
    val lastPublishAt: Long? = null,
    val lastPublishSummary: String? = null,
    val lastError: String? = null,
) {
    /** Endpoint URL with surrounding whitespace removed. */
    val normalizedEndpointUrl: String
        get() = endpointUrl.trim()

    /**
     * True when the push settings are complete enough to attempt a publish: enabled
     * plus an absolute http(s) URL. Credentials are optional so a bare self-hosted
     * endpoint works without inventing a username.
     */
    val isConfigured: Boolean
        get() = enabled &&
            (normalizedEndpointUrl.startsWith("https://") || normalizedEndpointUrl.startsWith("http://"))
}

/**
 * Thread-safe store persisting [GrafanaCloudPrefs] to plain [SharedPreferences] and
 * the access token to [EncryptedSharedPreferences].
 *
 * The constructor is [internal] so tests can build instances with fake preferences.
 */
class GrafanaCloudPrefsStore internal constructor(
    private val prefs: SharedPreferences,
    private val securePrefs: SharedPreferences?,
) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val writeLock = Any()

    private val _state = MutableStateFlow(loadPrefs())

    /** Current preferences as a [StateFlow]. */
    val state: StateFlow<GrafanaCloudPrefs> = _state.asStateFlow()

    /** Current preferences snapshot. */
    val current: GrafanaCloudPrefs
        get() = _state.value

    /**
     * Atomically applies [transform] to the current state, persists the result, and returns it.
     */
    fun update(transform: (GrafanaCloudPrefs) -> GrafanaCloudPrefs): GrafanaCloudPrefs = synchronized(writeLock) {
        val next = transform(_state.value)
        prefs.edit().putString(KEY_PREFS, json.encodeToString(next)).apply()
        _state.value = next
        next
    }

    /**
     * Re-reads preferences from disk, publishes them to [state], and returns them.
     */
    fun reload(): GrafanaCloudPrefs = synchronized(writeLock) {
        val loaded = loadPrefs()
        _state.value = loaded
        loaded
    }

    /**
     * Reads the access token from encrypted storage; returns an empty string on any failure.
     */
    fun getToken(): String = synchronized(writeLock) {
        try {
            securePrefs?.getString(KEY_TOKEN, "") ?: ""
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read Grafana Cloud token", e)
            ""
        }
    }

    /**
     * Stores the access token in encrypted storage, or removes it when [token] is empty.
     * Never stores the token in plain preferences; a no-op if secure storage is unavailable.
     */
    fun setToken(token: String) {
        synchronized(writeLock) {
            val secure = securePrefs ?: return
            try {
                if (token.isEmpty()) {
                    secure.edit().remove(KEY_TOKEN).apply()
                } else {
                    secure.edit().putString(KEY_TOKEN, token).apply()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to store Grafana Cloud token", e)
            }
        }
    }

    /** True when an access token is set. */
    fun hasToken(): Boolean = getToken().isNotEmpty()

    private fun loadPrefs(): GrafanaCloudPrefs {
        val raw = prefs.getString(KEY_PREFS, null) ?: return GrafanaCloudPrefs()
        return try {
            json.decodeFromString<GrafanaCloudPrefs>(raw)
        } catch (e: SerializationException) {
            Log.w(TAG, "Malformed Grafana Cloud prefs JSON; using defaults", e)
            GrafanaCloudPrefs()
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Malformed Grafana Cloud prefs JSON; using defaults", e)
            GrafanaCloudPrefs()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load Grafana Cloud prefs; using defaults", e)
            GrafanaCloudPrefs()
        }
    }

    companion object {
        private const val TAG = "GrafanaCloudPrefs"
        private const val PREF_FILE = "pulseloop_prefs"
        private const val SECURE_PREF_FILE = "pulseloop_secure"
        internal const val KEY_PREFS = "pulseloop.grafana.v1"
        internal const val KEY_TOKEN = "grafana_token"

        @Volatile
        private var instance: GrafanaCloudPrefsStore? = null

        /**
         * Returns the process-wide singleton [GrafanaCloudPrefsStore], creating it on first use.
         */
        fun get(context: Context): GrafanaCloudPrefsStore {
            val existing = instance
            if (existing != null) return existing
            return synchronized(this) {
                val cached = instance
                if (cached != null) {
                    cached
                } else {
                    val appContext = context.applicationContext
                    val prefs = appContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
                    val store = GrafanaCloudPrefsStore(prefs, createSecurePrefs(appContext))
                    instance = store
                    store
                }
            }
        }

        /**
         * Creates [EncryptedSharedPreferences] for credential storage, or null on failure.
         */
        private fun createSecurePrefs(appContext: Context): SharedPreferences? = try {
            val masterKey = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
            EncryptedSharedPreferences.create(
                SECURE_PREF_FILE,
                masterKey,
                appContext,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to create encrypted preferences; token storage disabled", e)
            null
        }
    }
}
