# Grafana Cloud Integration

PulseLoop Android can push your synced ring health metrics directly to Grafana Cloud as
Prometheus metrics, using the hosted Prometheus **Influx line-protocol write endpoint**
(`/api/v1/push/influx/write`) over plain HTTPS — no MQTT broker, gateway, or extra
infrastructure needed.

> **Real ring data only:** exactly as with MQTT export, demo / seeded rows (`source` in
> `demo` / `mock`) are excluded. The snapshot and the sensor selection are the MQTT
> exporter's own builders, so the two integrations can never disagree about which
> metrics exist.

---

## Configuration (`Settings → Grafana Cloud`)

| Setting | Notes |
|---|---|
| **Enable Grafana Cloud push** | Turns the push on or off. Pushes fire on every completed ring sync and after every scheduled measurement. |
| **Endpoint URL** | The full Influx write URL, e.g. `https://prometheus-prod-03-prod-us-central-0.grafana.net/api/v1/push/influx/write`. Get it from the Cloud Portal: **Prometheus → Details**, take the Remote Write Endpoint and change the path `/api/prom/push` → `/api/v1/push/influx/write` (or the InfluxDB connectivity card's Configure button, which shows it already assembled). |
| **Username** | Your stack's **metrics instance ID** (a number, shown on the same portal page). Sent as HTTP Basic auth together with the token. Optional for a self-hosted endpoint with bearer-token-only auth. |
| **Access Token** | A Grafana Cloud access policy token with **metrics** scope. Stored in `EncryptedSharedPreferences` (`pulseloop_secure`), never in plain preferences. |
| **Send Now** | Collects the current snapshot and pushes it immediately; also the connection test. |

The push uses the same WorkManager machinery as the MQTT export (`GrafanaCloudExportWorker`),
with `ExistingWorkPolicy.KEEP` so bursts of measurement events coalesce into one pending
push instead of restarting it.

---

## Metric layout

Each push is one line-protocol record:

```text
pulseloop,device=<device_slug> heart_rate=76,spo2=96,fatigue=8,...
```

Grafana Cloud converts each field into a Prometheus series
`<measurement>_<field>{device="…"}` (per the
[Influx-to-Prometheus push docs](https://grafana.com/docs/grafana-cloud/send-data/metrics/metrics-influxdb/push-from-telegraf/)):

```text
pulseloop_heart_rate{device="air_8d67"} 76
pulseloop_spo2{device="air_8d67"} 96
```

So in Explore, your queries look like:

```promql
pulseloop_heart_rate{device="air_8d67"}
```

### Exported fields

The field set is identical to the MQTT sensor table (see [mqtt.md](mqtt.md)), including
capability gating: fields for metrics your ring cannot report are never sent. Two
endpoint-driven exceptions:

- `workout_type` and `last_sync` are **not** sent — Grafana Cloud's Influx endpoint does
  not ingest string values.
- `workout_active` is sent as a line protocol boolean, which the endpoint casts to `1`/`0`.

Every field from the 0x24 combined measurement (HR, blood pressure, SpO₂, fatigue, and
HRV when the firmware populates it) rides along with battery, today's activity, last
night's sleep, and workout state.

### Cadence and staleness

A push fires on every completed sync pass and after every scheduled measurement
(ScheduledSpo2Worker). This is a **snapshot stream**, not a backfill: each point carries
the latest value of each metric at push time, so a 30-minute background rhythm appears
in Grafana even when the underlying reading is older. To import everything collected
before enabling this, export the app's data archive and convert it offline.

Note on reading the first points: Prometheus range queries apply 5-minute staleness
handling, so a single pushed point can draw up to five minutes of repeated values on a
1-minute-step graph. That is expected query behavior, not duplicate ingestion.

---

## Security notes

- The endpoint should be `https://`. The settings screen warns when an `http://` URL is
  entered (self-hosted Mimir/Grafana on a LAN is the only legitimate case).
- The token lives in `EncryptedSharedPreferences`, exactly like the MQTT broker password.
- Nothing is sent when no paired ring exists or when the active sensors have no values
  yet (`Result.Skipped`).

---

## Troubleshooting

| Symptom | Cause |
|---|---|
| `Last error: HTTP 401` | Wrong username (must be the numeric metrics instance ID) or token without metrics scope. |
| `Last error: HTTP 400` | Malformed line or wrong endpoint path — the URL must end in `/api/v1/push/influx/write`, not `/api/prom/push`. |
| Nothing arrives, no error | No paired ring, or no measurement values yet (`Result.Skipped` pushes nothing). Take a measurement and press **Send Now**. |
| Metric visible but empty series | The ring's capability set gates fields (e.g. stress is only sent with real stress rows); check the MQTT sensor table's gating column. |
