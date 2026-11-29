package com.pulseloop.grafana

import com.pulseloop.mqtt.MqttDataSnapshot
import com.pulseloop.mqtt.SensorDescriptor

/**
 * Serializes a [MqttDataSnapshot] into Influx line protocol for Grafana Cloud's
 * `/api/v1/push/influx/write` endpoint.
 *
 * Grafana Cloud converts each pushed field into a Prometheus series
 * `<measurement>_<field>{device="…"}` (see the "Push metrics from Influx Telegraf to
 * Prometheus" doc), so the field keys here are the MQTT snapshot's JSON field names:
 * `pulseloop,device=air_8d67 heart_rate=76,spo2=96` lands as
 * `pulseloop_heart_rate{device="air_8d67"} 76`.
 *
 * Two endpoint limitations shape this serializer:
 * - **String fields are not ingested** — `workout_type` and `last_sync` are skipped
 *   rather than sent to be dropped server-side.
 * - **Booleans are cast to 0/1** on ingest, so `workout_active` is sent as a line
 *   protocol boolean (`true`/`false`).
 *
 * No timestamp is written: the endpoint stamps arrival in millisecond precision, and a
 * client-supplied one must be in nanoseconds — easy to get wrong for no benefit.
 *
 * Pure Kotlin with no Android dependencies: safe to run directly in JVM unit tests.
 */
object GrafanaLineProtocol {

    /** The measurement (series) name pushed for every field. */
    const val MEASUREMENT = "pulseloop"

    /**
     * Builds one line-protocol record from the snapshot, gated to the same active
     * sensors the MQTT exporter would advertise (capability + real-data checks).
     *
     * @param activeSensors the descriptors returned by `MqttDiscovery.sensorsFor`;
     *   their `jsonField`s decide which snapshot values are exported.
     * @param deviceSlug the MQTT device slug, used as the `device` tag/label.
     * @return the line without trailing newline, or null when no active sensor has a
     *   value to send (nothing worth a push).
     */
    fun buildLine(
        snapshot: MqttDataSnapshot,
        activeSensors: List<SensorDescriptor>,
        deviceSlug: String,
    ): String? {
        val fields = buildFields(snapshot, activeSensors)
        if (fields.isEmpty()) return null
        return buildLine(fields, deviceSlug)
    }

    /**
     * Renders already-collected fields as a line-protocol record. The field map must
     * be non-empty — callers gate on that (an empty push is nothing worth sending).
     */
    fun buildLine(fields: Map<String, String>, deviceSlug: String): String =
        buildString {
            append(escapeTagOrKey(MEASUREMENT))
            append(",device=")
            append(escapeTagValue(deviceSlug))
            append(' ')
            append(fields.entries.joinToString(",") { entry ->
                "${escapeTagOrKey(entry.key)}=${entry.value}"
            })
        }
    }

    /**
     * Collects the exportable field map from the snapshot, gated to [activeSensors]'s
     * JSON fields. Exposed separately so callers can report the field count without
     * re-parsing the rendered line.
     */
    fun buildFields(
        snapshot: MqttDataSnapshot,
        activeSensors: List<SensorDescriptor>,
    ): Map<String, String> {
        val activeFields = activeSensors.map { it.jsonField }.toSet()

        val fields = LinkedHashMap<String, String>()
        if ("battery" in activeFields) {
            snapshot.batteryPercent?.let { fields["battery"] = it.toString() }
        }
        if ("heart_rate" in activeFields) {
            snapshot.heartRateBpm?.let { fields["heart_rate"] = it.toString() }
        }
        if ("resting_heart_rate" in activeFields) {
            snapshot.restingHeartRateBpm?.let { fields["resting_heart_rate"] = it.toString() }
        }
        if ("spo2" in activeFields) {
            snapshot.spo2Percent?.let { fields["spo2"] = it.toString() }
        }
        if ("hrv" in activeFields) {
            snapshot.hrvMs?.let { fields["hrv"] = it.toString() }
        }
        if ("stress" in activeFields) {
            snapshot.stressScore?.let { fields["stress"] = it.toString() }
        }
        if ("fatigue" in activeFields) {
            snapshot.fatigueScore?.let { fields["fatigue"] = it.toString() }
        }
        if ("temperature" in activeFields) {
            snapshot.temperatureCelsius?.let { fields["temperature"] = it.toString() }
        }
        if ("steps" in activeFields) {
            snapshot.steps?.let { fields["steps"] = it.toString() }
        }
        if ("calories" in activeFields) {
            snapshot.caloriesKcal?.let { fields["calories"] = it.toString() }
        }
        if ("distance" in activeFields) {
            snapshot.distanceMeters?.let { fields["distance"] = it.toString() }
        }
        if ("active_minutes" in activeFields) {
            snapshot.activeMinutes?.let { fields["active_minutes"] = it.toString() }
        }
        if ("sleep_duration" in activeFields) {
            snapshot.sleepTotalMinutes?.let { fields["sleep_duration"] = it.toString() }
        }
        if ("sleep_score" in activeFields) {
            snapshot.sleepScore?.let { fields["sleep_score"] = it.toString() }
        }
        if ("sleep_deep" in activeFields) {
            snapshot.sleepDeepMinutes?.let { fields["sleep_deep"] = it.toString() }
        }
        if ("sleep_light" in activeFields) {
            snapshot.sleepLightMinutes?.let { fields["sleep_light"] = it.toString() }
        }
        if ("sleep_rem" in activeFields) {
            snapshot.sleepRemMinutes?.let { fields["sleep_rem"] = it.toString() }
        }
        if ("sleep_awake" in activeFields) {
            snapshot.sleepAwakeMinutes?.let { fields["sleep_awake"] = it.toString() }
        }
        if ("blood_pressure_systolic" in activeFields) {
            snapshot.bpSystolicMmhg?.let { fields["blood_pressure_systolic"] = it.toString() }
        }
        if ("blood_pressure_diastolic" in activeFields) {
            snapshot.bpDiastolicMmhg?.let { fields["blood_pressure_diastolic"] = it.toString() }
        }
        if ("blood_sugar" in activeFields) {
            snapshot.bloodSugarMmol?.let { fields["blood_sugar"] = it.toString() }
        }
        if ("respiratory_rate" in activeFields) {
            snapshot.respiratoryRateBrpm?.let { fields["respiratory_rate"] = it.toString() }
        }
        if ("vo2_max" in activeFields) {
            snapshot.vo2Max?.let { fields["vo2_max"] = it.toString() }
        }
        if ("workout_active" in activeFields) {
            // Always emitted (never null): a workout either is or isn't running, and
            // the endpoint casts booleans to 1/0 on ingest.
            fields["workout_active"] = if (snapshot.workoutActive) "true" else "false"
        }
        // workout_type and last_sync are string fields: the endpoint does not ingest
        // string values, so they are deliberately not sent.

        return fields
    }

    /** Escapes characters that would break a tag *value*: commas, spaces, equals. */
    internal fun escapeTagValue(value: String): String =
        value.replace("\\", "\\\\")
            .replace(",", "\\,")
            .replace(" ", "\\ ")
            .replace("=", "\\=")

    /** Escapes characters that would break a measurement name, tag key, or field key. */
    private fun escapeTagOrKey(key: String): String =
        key.replace("\\", "\\\\")
            .replace(",", "\\,")
            .replace(" ", "\\ ")
            .replace("=", "\\=")
}
