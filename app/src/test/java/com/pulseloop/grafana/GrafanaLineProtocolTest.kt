package com.pulseloop.grafana

import com.pulseloop.mqtt.MqttDataSnapshot
import com.pulseloop.mqtt.SensorDescriptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GrafanaLineProtocolTest {

    private fun descriptor(key: String, jsonField: String = key) = SensorDescriptor(
        key = key,
        name = key,
        jsonField = jsonField,
    )

    // ------------------------------------------------------------------
    // Line construction
    // ------------------------------------------------------------------

    @Test
    fun `builds line with measurement, device tag and active fields`() {
        val sensors = listOf(
            descriptor("heart_rate"),
            descriptor("spo2"),
            descriptor("fatigue"),
        )
        val snapshot = MqttDataSnapshot(
            heartRateBpm = 76,
            spo2Percent = 96,
            fatigueScore = 8,
        )

        assertEquals(
            "pulseloop,device=air_8d67 heart_rate=76,spo2=96,fatigue=8",
            GrafanaLineProtocol.buildLine(snapshot, sensors, "air_8d67"),
        )
    }

    @Test
    fun `fields for inactive sensors are omitted`() {
        val sensors = listOf(descriptor("heart_rate"))
        val snapshot = MqttDataSnapshot(
            heartRateBpm = 76,
            spo2Percent = 96,   // no spo2 sensor active
        )

        val line = GrafanaLineProtocol.buildLine(snapshot, sensors, "ring")!!
        assertTrue(line.contains("heart_rate=76"))
        assertTrue(!line.contains("spo2"))
    }

    @Test
    fun `null values are omitted even when the sensor is active`() {
        val sensors = listOf(descriptor("heart_rate"), descriptor("fatigue"))
        val snapshot = MqttDataSnapshot(heartRateBpm = 76, fatigueScore = null)

        val line = GrafanaLineProtocol.buildLine(snapshot, sensors, "ring")!!
        assertTrue(line.contains("heart_rate=76"))
        assertTrue(!line.contains("fatigue"))
    }

    @Test
    fun `workout_active emits a boolean and workout_type is never emitted`() {
        // workout_type is a string field: the Grafana endpoint does not ingest string
        // values, so it must be absent even when its sensor is active.
        val sensors = listOf(descriptor("workout_active"), descriptor("workout_type"))
        val snapshot = MqttDataSnapshot(workoutActive = true, workoutType = "Running")

        val line = GrafanaLineProtocol.buildLine(snapshot, sensors, "ring")!!
        assertTrue(line.contains("workout_active=true"))
        assertTrue(!line.contains("workout_type"))
        assertTrue(!line.contains("Running"))
    }

    @Test
    fun `inactive workout leaves workout_active false`() {
        val sensors = listOf(descriptor("workout_active"))
        val snapshot = MqttDataSnapshot(workoutActive = false)

        assertEquals(
            "pulseloop,device=ring workout_active=false",
            GrafanaLineProtocol.buildLine(snapshot, sensors, "ring"),
        )
    }

    @Test
    fun `returns null when no active sensor has a value`() {
        assertNull(GrafanaLineProtocol.buildLine(MqttDataSnapshot(), emptyList(), "ring"))

        val activeButEmpty = listOf(descriptor("heart_rate"))
        assertNull(GrafanaLineProtocol.buildLine(MqttDataSnapshot(), activeButEmpty, "ring"))
    }

    @Test
    fun `device tag values with separators are escaped`() {
        val sensors = listOf(descriptor("heart_rate"))
        val snapshot = MqttDataSnapshot(heartRateBpm = 60)

        assertEquals(
            "pulseloop,device=my\\ ring\\,\\ v2 heart_rate=60",
            GrafanaLineProtocol.buildLine(snapshot, sensors, "my ring, v2"),
        )
    }

    @Test
    fun `every documented snapshot field maps to a line field`() {
        val sensors = listOf(
            descriptor("battery"),
            descriptor("heart_rate"),
            descriptor("resting_heart_rate"),
            descriptor("spo2"),
            descriptor("hrv"),
            descriptor("stress"),
            descriptor("fatigue"),
            descriptor("temperature"),
            descriptor("steps"),
            descriptor("calories"),
            descriptor("distance"),
            descriptor("active_minutes"),
            descriptor("sleep_duration"),
            descriptor("sleep_score"),
            descriptor("sleep_deep"),
            descriptor("sleep_light"),
            descriptor("sleep_rem"),
            descriptor("sleep_awake"),
            descriptor("blood_pressure_systolic"),
            descriptor("blood_pressure_diastolic"),
            descriptor("blood_sugar"),
            descriptor("respiratory_rate"),
            descriptor("vo2_max"),
            descriptor("workout_active"),
        )
        val snapshot = MqttDataSnapshot(
            batteryPercent = 84,
            heartRateBpm = 72,
            restingHeartRateBpm = 58,
            spo2Percent = 98,
            hrvMs = 46.5,
            stressScore = 31,
            fatigueScore = 12,
            temperatureCelsius = 36.4,
            steps = 6840,
            caloriesKcal = 428.0,
            distanceMeters = 4925,
            activeMinutes = 34,
            sleepTotalMinutes = 450,
            sleepScore = 70,
            sleepDeepMinutes = 115,
            sleepLightMinutes = 245,
            sleepRemMinutes = 90,
            sleepAwakeMinutes = 25,
            bpSystolicMmhg = 118,
            bpDiastolicMmhg = 76,
            bloodSugarMmol = 94.0,
            respiratoryRateBrpm = 14.2,
            vo2Max = 42.5,
            workoutActive = false,
        )

        val line = GrafanaLineProtocol.buildLine(snapshot, sensors, "colmi_r11")!!

        assertEquals(
            "pulseloop,device=colmi_r11 " +
                "battery=84,heart_rate=72,resting_heart_rate=58,spo2=98,hrv=46.5," +
                "stress=31,fatigue=12,temperature=36.4,steps=6840,calories=428.0," +
                "distance=4925,active_minutes=34,sleep_duration=450,sleep_score=70," +
                "sleep_deep=115,sleep_light=245,sleep_rem=90,sleep_awake=25," +
                "blood_pressure_systolic=118,blood_pressure_diastolic=76,blood_sugar=94.0," +
                "respiratory_rate=14.2,vo2_max=42.5,workout_active=false",
            line,
        )
    }

    @Test
    fun `buildFields exposes the field map for counting`() {
        val sensors = listOf(descriptor("heart_rate"), descriptor("fatigue"))
        val snapshot = MqttDataSnapshot(heartRateBpm = 70, fatigueScore = 5)

        val fields = GrafanaLineProtocol.buildFields(snapshot, sensors)

        assertEquals(mapOf("heart_rate" to "70", "fatigue" to "5"), fields)
        assertEquals(2, fields.size)
    }

    // ------------------------------------------------------------------
    // Escaping
    // ------------------------------------------------------------------

    @Test
    fun `tag value escaping covers commas spaces equals and backslashes`() {
        assertEquals("a\\ b", GrafanaLineProtocol.escapeTagValue("a b"))
        assertEquals("a\\,b", GrafanaLineProtocol.escapeTagValue("a,b"))
        assertEquals("a\\=b", GrafanaLineProtocol.escapeTagValue("a=b"))
        assertEquals("a\\\\b", GrafanaLineProtocol.escapeTagValue("a\\b"))
    }
}
