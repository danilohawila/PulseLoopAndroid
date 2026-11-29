package com.pulseloop.grafana

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrafanaCloudPrefsStoreTest {

    // ---------------------------------------------------------------------
    // Minimal fake SharedPreferences (no Mockito/MockK/Robolectric)
    // ---------------------------------------------------------------------

    private class FakeSharedPreferences : SharedPreferences {
        val map = HashMap<String, Any?>()

        val editor = object : SharedPreferences.Editor {
            private val pending = HashMap<String, Any?>()
            private val removals = HashSet<String>()
            private var cleared = false

            override fun putString(key: String?, value: String?): SharedPreferences.Editor {
                if (key != null) {
                    if (value == null) removals.add(key) else { pending[key] = value; removals.remove(key) }
                }
                return this
            }

            override fun putStringSet(key: String?, values: MutableSet<String>?): SharedPreferences.Editor {
                if (key != null) {
                    if (values == null) removals.add(key) else { pending[key] = HashSet(values); removals.remove(key) }
                }
                return this
            }

            override fun putInt(key: String?, value: Int): SharedPreferences.Editor {
                if (key != null) { pending[key] = value; removals.remove(key) }
                return this
            }

            override fun putLong(key: String?, value: Long): SharedPreferences.Editor {
                if (key != null) { pending[key] = value; removals.remove(key) }
                return this
            }

            override fun putFloat(key: String?, value: Float): SharedPreferences.Editor {
                if (key != null) { pending[key] = value; removals.remove(key) }
                return this
            }

            override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor {
                if (key != null) { pending[key] = value; removals.remove(key) }
                return this
            }

            override fun remove(key: String?): SharedPreferences.Editor {
                if (key != null) { removals.add(key); pending.remove(key) }
                return this
            }

            override fun clear(): SharedPreferences.Editor {
                cleared = true
                return this
            }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                if (cleared) {
                    map.clear()
                    cleared = false
                }
                removals.forEach { map.remove(it) }
                removals.clear()
                pending.forEach { (k, v) -> map[k] = v }
                pending.clear()
            }
        }

        override fun edit(): SharedPreferences.Editor = editor

        override fun getAll(): MutableMap<String, *> = HashMap(map)

        override fun getString(key: String?, defValue: String?): String? =
            if (map.containsKey(key)) map[key] as? String ?: defValue else defValue

        @Suppress("UNCHECKED_CAST")
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            if (map.containsKey(key)) map[key] as? MutableSet<String> ?: defValues else defValues

        override fun getInt(key: String?, defValue: Int): Int =
            if (map.containsKey(key)) map[key] as Int else defValue

        override fun getLong(key: String?, defValue: Long): Long =
            if (map.containsKey(key)) map[key] as Long else defValue

        override fun getFloat(key: String?, defValue: Float): Float =
            if (map.containsKey(key)) map[key] as Float else defValue

        override fun getBoolean(key: String?, defValue: Boolean): Boolean =
            if (map.containsKey(key)) map[key] as Boolean else defValue

        override fun contains(key: String?): Boolean = map.containsKey(key)

        override fun registerOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit

        override fun unregisterOnSharedPreferenceChangeListener(
            listener: SharedPreferences.OnSharedPreferenceChangeListener?
        ) = Unit
    }

    // ---------------------------------------------------------------------
    // Fake secure prefs for the token (same shape, but token is read through
    // getToken()/setToken() rather than the JSON blob).
    // ---------------------------------------------------------------------

    private class FakeSecurePreferences : FakeSharedPreferences()

    // ---------------------------------------------------------------------
    // Tests
    // ---------------------------------------------------------------------

    @Test
    fun freshEmptyPrefsReturnDefaults() {
        val store = GrafanaCloudPrefsStore(FakeSharedPreferences(), null)

        val prefs = store.state.value
        assertFalse(prefs.enabled)
        assertEquals("", prefs.endpointUrl)
        assertEquals("", prefs.username)
        assertFalse(prefs.isConfigured)

        assertEquals(prefs, store.current)
    }

    @Test
    fun updateRoundTripsPersistsAndSurvivesSecondStore() {
        val fake = FakeSharedPreferences()
        val store = GrafanaCloudPrefsStore(fake, null)

        val updated = store.update {
            it.copy(
                enabled = true,
                endpointUrl = "https://prometheus-prod-03-prod-us-central-0.grafana.net/api/v1/push/influx/write",
                username = "123456",
            )
        }
        assertTrue(updated.isConfigured)

        assertEquals(updated, store.state.value)
        assertEquals(updated, store.current)
        assertTrue(fake.map.containsKey(GrafanaCloudPrefsStore.KEY_PREFS))

        val second = GrafanaCloudPrefsStore(fake, null)
        assertEquals(updated, second.state.value)
        assertEquals(updated, second.current)
    }

    @Test
    fun isConfiguredRequiresHttpUrlAndEnabled() {
        val fake = FakeSharedPreferences()
        val store = GrafanaCloudPrefsStore(fake, null)

        // Disabled: never configured even with a valid URL.
        store.update { it.copy(endpointUrl = "https://example.grafana.net/api/v1/push/influx/write") }
        assertFalse(store.current.isConfigured)

        // Enabled but no URL.
        store.update { it.copy(enabled = true, endpointUrl = "") }
        assertFalse(store.current.isConfigured)

        // Enabled with a non-http URL (e.g. pasted remote-write protobuf path variant).
        store.update { it.copy(endpointUrl = "grafana.net/api/v1/push/influx/write") }
        assertFalse(store.current.isConfigured)

        // Enabled with http:// (self-hosted, cleartext warned in the UI, still valid).
        store.update { it.copy(endpointUrl = "http://192.168.1.50:9009/api/v1/push/influx/write") }
        assertTrue(store.current.isConfigured)
    }

    @Test
    fun normalizedEndpointUrlTrimsWhitespace() {
        val fake = FakeSharedPreferences()
        val store = GrafanaCloudPrefsStore(fake, null)

        store.update { it.copy(endpointUrl = "  https://example.grafana.net/write  ") }
        assertEquals("https://example.grafana.net/write", store.current.normalizedEndpointUrl)
    }

    @Test
    fun tokenRoundTripsThroughSecureStorageAndClearingRemovesIt() {
        val secure = FakeSecurePreferences()
        val store = GrafanaCloudPrefsStore(FakeSharedPreferences(), secure)

        assertFalse(store.hasToken())

        store.setToken("glc_eyJrIjoiabc")
        assertTrue(store.hasToken())
        assertEquals("glc_eyJrIjoiabc", store.getToken())

        // Empty token removes the stored entry entirely.
        store.setToken("")
        assertFalse(store.hasToken())
        assertEquals("", store.getToken())
        assertFalse(secure.map.containsKey(GrafanaCloudPrefsStore.KEY_TOKEN))
    }

    @Test
    fun tokenNeverLandsInPlainPreferences() {
        val plain = FakeSharedPreferences()
        val store = GrafanaCloudPrefsStore(plain, FakeSecurePreferences())

        store.update { it.copy(enabled = true) }
        store.setToken("secret-token")

        assertNull(plain.map[GrafanaCloudPrefsStore.KEY_TOKEN])
    }

    @Test
    fun malformedStoredJsonFallsBackToDefaults() {
        val fake = FakeSharedPreferences()
        fake.map[GrafanaCloudPrefsStore.KEY_PREFS] = "{not valid json"
        val store = GrafanaCloudPrefsStore(fake, null)

        assertEquals(GrafanaCloudPrefs(), store.current)
    }
}
