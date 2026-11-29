# Graph Report - PulseLoopAndroid  (2026-11-28)

## Corpus Check
- Large corpus: 488 files · ~537,782 words. Semantic extraction will be expensive (many Claude tokens). Consider running on a subfolder.

## Summary
- 7911 nodes · 23861 edges · 271 communities (162 shown, 109 thin omitted)
- Extraction: 96% EXTRACTED · 4% INFERRED · 0% AMBIGUOUS · INFERRED: 1060 edges (avg confidence: 0.81)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Room DAOs & Queries
- Ring BLE Protocol
- User Preferences
- Core / Composable + ClosedFloatingPointRange
- Sync Services
- Settings & UI Screens
- Ring BLE Protocol
- ViewModels
- Ring BLE Protocol
- Core / Composable + Color
- Ring BLE Protocol
- Sync Services
- Ring BLE Protocol
- Data Layer
- Settings & UI Screens
- Core / CoroutineWorker + Context
- Ring BLE Protocol
- Core / Context + Job
- Ring BLE Protocol
- Core / Composable + ImageVector
- Settings & UI Screens
- Health Connect
- Strava
- Settings & UI Screens
- Core / Device + NutritionExporter
- Core / Composable + Modifier
- Ring BLE Protocol
- Health Connect
- Ring BLE Protocol
- Settings & UI Screens
- OpenAI Responses Client
- Coach Agent Loop
- MQTT Integration
- Coach / JsonObject + GeminiClient
- Health Connect
- Onboarding
- Data Layer
- Ring BLE Protocol
- Diagnostics Export
- UI Components
- Sync Services
- Ring BLE Protocol
- Ring BLE Protocol
- Coach Response Schema
- Coach Summaries
- Ring BLE Protocol
- Core / Context + PendingBarcodeProduct
- Coach Tools
- Ring BLE Protocol
- Sync Services
- Coach / JsonObject + ByteArray
- Core / Composable + OptIn
- Ring BLE Protocol
- Ring BLE Protocol
- Ring BLE Protocol
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Widgets
- Sync Services
- Sync Services
- Health Connect
- Data Layer
- MQTT Integration
- Ring BLE Protocol
- Settings & UI Screens
- Coach / Test + CoachTurnError
- Ring BLE Protocol
- Coach / JsonElement + JsonObject
- Sync Services
- Widgets
- Coach / JsonObject + ByteArray
- Ring BLE Protocol
- Coach / JsonObject + Test
- Coach / ActivityUpdates + Serializable
- Ring BLE Protocol
- Widgets
- Core / SourceQuality + ESTIMATED
- MQTT Integration
- Ring BLE Protocol
- Ring BLE Protocol
- Core / Color + Composable
- Sync Services
- Sync Services
- Sync Services
- MQTT Integration
- Ring BLE Protocol
- Ring BLE Protocol
- Ring BLE Protocol
- Workflows
- Coach / CoachClientResolver + Resolution
- Ring BLE Protocol
- Coach / AnalysisEngine + ComparisonResult
- Health Connect
- Sync Services
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Sync Services
- Sync Services
- Dashboard
- Core / BarcodeSymbologies + Composable
- Ring BLE Protocol
- Ring BLE Protocol
- Core / Color + Composable
- MQTT Integration
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Ring BLE Protocol
- Local LLM Adapter
- Room Entities
- Health Connect
- ViewModels
- Local LLM Adapter
- Core / DiagnosticsViewModel + ViewModel
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Onboarding
- Room DAOs & Queries
- Health Connect
- Nutrition Tracking
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Dashboard
- Dashboard
- ViewModels
- Ring BLE Protocol
- Health Connect
- User Preferences
- Coach / CoachSleepSyncGate + CoachSleepSyncGateTest
- Coach Context
- Local LLM Adapter
- Coach Tools
- Room DAOs & Queries
- Data Layer
- Nutrition Tracking
- Ring BLE Protocol
- Sync Services
- Ring BLE Protocol
- User Preferences
- Workflows
- Coach Providers & Config
- Coach Providers & Config
- Notifications
- Ring BLE Protocol
- Ring BLE Protocol
- Update
- Coach / ReasoningEfforts + CoachModelCatalogTest
- Core / Bundle + ComponentActivity
- MQTT Integration
- Ring BLE Protocol
- Coach / JsonElement + CoachSummaryGenerator
- Coach Tools
- Ring BLE Protocol
- Health Connect
- Ring BLE Protocol
- Sync Services
- Core / Context + AppServices
- Local LLM Adapter
- Data Layer
- Exporters
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Sync Services
- Core / Context + CoroutineWorker
- Ring BLE Protocol
- Sync Services
- Core / Context + Serializable
- Ring BLE Protocol
- Ring BLE Protocol
- UI Components
- Widgets
- Health Connect
- Core / Test + PhoneStepSourceTest
- Settings & UI Screens
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Sync Services
- Ring BLE Protocol
- Core / CoachNotificationDataTrigger + CoachNotificationDataTriggerTest
- Core / Context + HealthConnectClient
- Ring BLE Protocol
- Sync Services
- Sync Services
- Coach / Test
- Coach / CoachModelPresetsTest + Test
- Nutrition Tracking
- Ring BLE Protocol
- Sync Services
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Sync Services
- Sync Services
- Data Layer
- Notifications
- Coach / CoachResponseParser + CoachResponseParserTest
- Notifications
- Nutrition Tracking
- Ring BLE Protocol
- Ring BLE Protocol
- UI Components
- Core / GaugeGeometry + ClosedFloatingPointRange
- Ring BLE Protocol
- Notifications
- Sync Services
- UI Components
- UI Components
- Coach Providers & Config
- Ring BLE Protocol
- Sync Services
- Coach / CoachVarietyHints + CoachVarietyHintsTest
- Diagnostics Export
- Ring BLE Protocol
- Sync Services
- Coach / Test
- Coach Providers & Config
- Sync Services
- Notifications
- Ring BLE Protocol
- Ring BLE Protocol
- Sync Services
- Dashboard
- Coach Providers & Config
- OpenAI Responses Client
- Coach Agent Loop
- Data Layer
- Room DAOs & Queries
- Health Connect
- Core / HealthConnectRationaleActivity + Bundle
- Nutrition Tracking
- Coach Providers & Config
- Coach Context
- Coach / CoachResolveStartTest + Test
- Room DAOs & Queries
- Ring BLE Protocol
- Coach Response Schema
- Health Connect
- Data Layer
- Ring BLE Protocol
- Settings & UI Screens
- Core / CurrentDayValuesTest + OptIn
- Token Usage & Pricing
- Core / Flow + OptIn
- Ring BLE Protocol
- Sync Services
- UI Components
- Settings & UI Screens
- Ring BLE Protocol
- Ui

## God Nodes (most connected - your core abstractions)
1. `PulseLoopDatabase` - 202 edges
2. `RingDecodedEvent` - 172 edges
3. `RingBLEClient` - 112 edges
4. `RingSyncCoordinator` - 88 edges
5. `ColmiSyncEngine` - 78 edges
6. `SleepStageBlockEntity` - 71 edges
7. `MeasurementKind` - 69 edges
8. `ApiKeyStore` - 67 edges
9. `ActivitySessionEntity` - 65 edges
10. `PulseLoopApp()` - 64 edges

## Surprising Connections (you probably didn't know these)
- `CoachSummaryCoordinator` --calls--> `CoachSummaryService`  [INFERRED]
  app/src/main/java/com/pulseloop/coach/summaries/CoachSummaryCoordinator.kt → app/src/main/java/com/pulseloop/coach/summaries/CoachSummaryService.kt
- `ActionTools` --calls--> `ToolResult`  [INFERRED]
  app/src/main/java/com/pulseloop/coach/tools/ToolImplementations.kt → app/src/main/java/com/pulseloop/coach/tools/CoachTool.kt
- `AnalysisTools` --calls--> `ToolResult`  [INFERRED]
  app/src/main/java/com/pulseloop/coach/tools/ToolImplementations.kt → app/src/main/java/com/pulseloop/coach/tools/CoachTool.kt
- `PulseLoopApp()` --calls--> `ToolExecutionContext`  [INFERRED]
  app/src/main/java/com/pulseloop/ui/PulseLoopApp.kt → app/src/main/java/com/pulseloop/coach/tools/CoachTool.kt
- `PulseLoopApp()` --calls--> `CoachFeatureFlags`  [INFERRED]
  app/src/main/java/com/pulseloop/ui/PulseLoopApp.kt → app/src/main/java/com/pulseloop/coach/tools/CoachTool.kt

## Import Cycles
- None detected.

## Communities (271 total, 109 thin omitted)

### Community 0 - "Room DAOs & Queries"
Cohesion: 0.03
Nodes (26): ActivityDailyDao, ActivityEventDao, ActivityGpsPointDao, BatterySampleDao, Bucket, CoachConversationDao, CoachMessageDao, CoachToolCallDao (+18 more)

### Community 1 - "Ring BLE Protocol"
Cohesion: 0.06
Nodes (5): JringClock, RingDecoder, RingEncoder, JringClockTest, RingDecoderTest

### Community 2 - "User Preferences"
Cohesion: 0.06
Nodes (6): QuietHoursPrefs, ZenModeListener, ZenModeTracker, ZenWindow, QuietHoursPrefsTest, ZenModeTrackerTest

### Community 3 - "Core / Composable + ClosedFloatingPointRange"
Cohesion: 0.04
Nodes (16): timeLabel(), ZoneLineChart(), AnalysisPhase, Analyzing, Failed, Input, Review, decodeSubsampled() (+8 more)

### Community 4 - "Sync Services"
Cohesion: 0.05
Nodes (19): EnvironmentContext, PendingActionExecutor, ActionTools, CoachMemoryDao, ActivitySampleEntity, ActivitySensorPollEntity, CoachMemoryEntity, CoachNotificationRecordEntity (+11 more)

### Community 5 - "Settings & UI Screens"
Cohesion: 0.05
Nodes (31): UnitConverter, UnitSystem, IMPERIAL, METRIC, ActivityMeta, ActivityMetricSet, ActivityTypeButton(), ActivityTypeGrid() (+23 more)

### Community 6 - "Ring BLE Protocol"
Cohesion: 0.06
Nodes (4): RingSyncEngine, YCBTSyncEngine, YCBTSyncEngineTest, FakeWriter

### Community 7 - "ViewModels"
Cohesion: 0.05
Nodes (29): HeartRateZones, Zone, CARDIO, FAT_BURN, MAX, PEAK, REST, bpZone() (+21 more)

### Community 8 - "Ring BLE Protocol"
Cohesion: 0.10
Nodes (3): YCBTHealthRecords, SleepSegment, YCBTHealthRecordsTest

### Community 9 - "Core / Composable + Color"
Cohesion: 0.05
Nodes (16): CoachActionCardView(), BarChartPlot(), chartColor(), CoachChartView(), LineChartPlot(), ScatterPlot(), CoachResponseView(), NoteRow() (+8 more)

### Community 10 - "Ring BLE Protocol"
Cohesion: 0.04
Nodes (49): CRPCoordinator, LuckRingCoordinator, DeviceIdentified, Diagnostic, BLEState, DiscoveredRing, SupportFunctions, RWfitCoordinator (+41 more)

### Community 11 - "Sync Services"
Cohesion: 0.09
Nodes (12): ActivityGpsPointEntity, ActivityEventEntity, GpsRouteRecorder, RouteState, ActivityTrackingProfile, RouteDistanceEngine, Accumulator, Splits (+4 more)

### Community 13 - "Data Layer"
Cohesion: 0.07
Nodes (11): DemoDataSeeder, SeedNap, MeasurementDeletion, SleepRecordDeletion, RestatedRow, ActivityExporter, PendingActivity, EventPersistenceSubscriber (+3 more)

### Community 14 - "Settings & UI Screens"
Cohesion: 0.06
Nodes (14): CoachAttachmentRef, CoachAttachmentStore, CoachHeader(), CoachScreen(), Composer(), MessageBubble(), MealAnalysisLogic, Estimate (+6 more)

### Community 15 - "Core / CoroutineWorker + Context"
Cohesion: 0.05
Nodes (7): HealthConnectExportWorker, HealthConnectRemovalWorker, MqttExportWorker, CoachNotificationWorker, asCachedProduct(), OpenFoodFactsClient, WorkoutCompleteDismissWorker

### Community 18 - "Core / Context + Job"
Cohesion: 0.05
Nodes (14): MqttLivePublisher, PulseLoopApplication, DeviceStateChanged, PulseEventBus, RingConnectionState, CONNECTED, CONNECTING, DISCONNECTED (+6 more)

### Community 19 - "Ring BLE Protocol"
Cohesion: 0.05
Nodes (37): DecodeConfidence, KNOWN, PARTIAL, UNKNOWN, RingDecodedEvent, ActivityBucket, ActivityUpdate, Battery (+29 more)

### Community 20 - "Core / Composable + ImageVector"
Cohesion: 0.08
Nodes (25): CapabilityChips(), InlineEmptyState(), PrimaryButton(), SecondaryButton(), SignalStrengthDots(), BaselineMilestone, BaselineStep(), GoalsStep() (+17 more)

### Community 21 - "Settings & UI Screens"
Cohesion: 0.08
Nodes (35): CoachProviderSettingsStore, ApiKeyStore, DeviceHeroStatus, PulseLoopApp(), Tab, AnalysisRequest, MacroBar(), MealLogDialog() (+27 more)

### Community 22 - "Health Connect"
Cohesion: 0.09
Nodes (10): ChunkProgress, effectiveWatermark(), HealthConnectExporter, PassResult, healthConnectInsertChunked(), insertChunkWithRouteShrink(), shrinkOversizedRoute(), watermarkAdvance() (+2 more)

### Community 23 - "Strava"
Cohesion: 0.08
Nodes (13): StravaAuth, Athlete, TokenResponse, StravaTokens, StravaSportMapping, StravaTokenStore, StravaUploader, ActivitySummary (+5 more)

### Community 24 - "Settings & UI Screens"
Cohesion: 0.08
Nodes (23): StepSourcePrefs, ActivityDayNavHeader(), ActivityNavChevron(), ActivityRecordsCard(), ActivityScreen(), ActivityWorkoutRow(), DailyActivitySummaryCard(), dayHeaderLabel() (+15 more)

### Community 25 - "Core / Device + NutritionExporter"
Cohesion: 0.06
Nodes (7): NutritionExporter, PendingNutrition, RestingHeartRateExporter, PendingRestingHr, WorkoutExporter, PendingWorkouts, HealthConnectWorkoutDeletion

### Community 26 - "Core / Composable + Modifier"
Cohesion: 0.07
Nodes (11): DeviceHeroCard(), fallbackRingImage(), MarkdownLite(), RingClockStallCard(), SettingsRow(), SettingsRowItem, SettingsSection(), CardHeader() (+3 more)

### Community 28 - "Health Connect"
Cohesion: 0.08
Nodes (3): HealthConnectPrefsStoreTest, FakeSharedPreferences, FakeEditor

### Community 29 - "Ring BLE Protocol"
Cohesion: 0.10
Nodes (4): YCBTEncoder, YCBTSettingKey, YCBTSettingsEncoder, YCBTEncoderTest

### Community 30 - "Settings & UI Screens"
Cohesion: 0.09
Nodes (29): SleepFormat, aggregateItems(), clockTime(), dayItems(), dayLabel(), daySubLabel(), editLimitMessage(), LegendItem() (+21 more)

### Community 31 - "OpenAI Responses Client"
Cohesion: 0.11
Nodes (20): FunctionCallOutput, MessageContent, MessageOutput, OpenAIRequestBuilder, OpenAIResponse, OpenAIResponsesClient, ResponseOutputItem, ResponsesClient (+12 more)

### Community 32 - "Coach Agent Loop"
Cohesion: 0.08
Nodes (21): CoachImagePayload, CoachContextPacket, DeviceContext, GoalContext, ProfileContext, TrendsContext, CoachPromptBuilder, CoachFallbacks (+13 more)

### Community 33 - "MQTT Integration"
Cohesion: 0.10
Nodes (6): MqttProtocol, ConnAck, MqttPacket, MqttProtocolTest, BrokerMessage, MockBroker

### Community 35 - "Health Connect"
Cohesion: 0.07
Nodes (14): HealthConnectPermissionReconcile, Outcome, HealthConnectPrefsStore, HealthConnectWatermarks, Key, ACTIVITY, NUTRITION, RESTING_HR (+6 more)

### Community 36 - "Onboarding"
Cohesion: 0.08
Nodes (15): UserProfileDao, UserGoalEntity, UserProfileEntity, GoalDraft, LocalizedDecimalInput, OnboardingProgressStore, OnboardingStep, BASELINE (+7 more)

### Community 37 - "Data Layer"
Cohesion: 0.08
Nodes (10): ActivityBucketDeletion, ActivityBucketDao, DataRepairs, ActivityBucketEntity, LuckRingActivityRepair, DayTotal, DailyCalorieEstimator, Profile (+2 more)

### Community 38 - "Ring BLE Protocol"
Cohesion: 0.13
Nodes (5): resolvedSleepDayMillis(), TimeUtil, CRPSleepDayIndexTest, SleepDayDateTest, TimeUtilTest

### Community 39 - "Diagnostics Export"
Cohesion: 0.08
Nodes (6): CrashLogger, DiagnosticsExporter, DiagnosticsRedactor, LogcatCapture, DiagnosticsRedactorTest, DiagnosticsTransportMetadataTest

### Community 40 - "UI Components"
Cohesion: 0.10
Nodes (30): ActivityTile(), ActivityTileValue, background(), border(), buildSleepStageSegments(), ChipTone, DOWN, NEUTRAL (+22 more)

### Community 41 - "Sync Services"
Cohesion: 0.09
Nodes (8): RingSyncCoordinator, MeasureState, DONE, FAILED, IDLE, MEASURING, SettledRun, MeasurementModal()

### Community 44 - "Coach Response Schema"
Cohesion: 0.09
Nodes (20): CoachCard, CoachChart, CoachChartPoint, CoachConfidence, HIGH, LOW, MEDIUM, CoachResponse (+12 more)

### Community 45 - "Coach Summaries"
Cohesion: 0.08
Nodes (14): CoachLanguage, CoachSummaryKind, SLEEP_DAY, SLEEP_RANGE_DAY, SLEEP_RANGE_MONTH, SLEEP_RANGE_WEEK, SLEEP_RANGE_YEAR, TODAY (+6 more)

### Community 47 - "Core / Context + PendingBarcodeProduct"
Cohesion: 0.06
Nodes (6): ringModelLabel(), ringNameWithoutSerial(), PendingBarcodeProduct, PulseColors, ApkInstaller, L10n

### Community 48 - "Coach Tools"
Cohesion: 0.09
Nodes (11): CoachDataAccess, Stats, roundTo(), CoachToolDef, ToolResult, ChartTools, MemoryTools, RetrievalTools (+3 more)

### Community 49 - "Ring BLE Protocol"
Cohesion: 0.14
Nodes (4): CRPTeardownGate, Ticket, CRPTeardownMonitor, CRPTeardownGateTest

### Community 50 - "Sync Services"
Cohesion: 0.14
Nodes (20): addedMinutes(), asleepMinutes(), measuredAsleepMinutes(), SleepRecordRun, ClampedEditPick, clampEndPick(), clampStartPick(), editedRecordBlocks() (+12 more)

### Community 52 - "Core / Composable + OptIn"
Cohesion: 0.08
Nodes (21): DecimalValueSheet(), FormCard(), GoalEditor(), GoalSliderCard(), heightLabel(), NumberPickerSheet(), PickerRow(), ProfileEditor() (+13 more)

### Community 53 - "Ring BLE Protocol"
Cohesion: 0.14
Nodes (4): ColmiMeasurementSettingsTest, RecordingWriter, ColmiSleepSyncTest, RecordingWriter

### Community 54 - "Ring BLE Protocol"
Cohesion: 0.22
Nodes (3): RWfitDriver, RWfitDriverTest, RecordingWriter

### Community 55 - "Ring BLE Protocol"
Cohesion: 0.10
Nodes (6): RWfitEncoder, RWfitFraming, JIELI, LEGACY, Outbound, RWfitSyncEngine

### Community 56 - "Ring BLE Protocol"
Cohesion: 0.15
Nodes (3): RWfitDecoder, SyncManifest, RWfitDecoderTest

### Community 57 - "Ring BLE Protocol"
Cohesion: 0.15
Nodes (5): PendingMeasurementReplies, Reply, YCBTDriver, YCBTDriverTest, FakeWriter

### Community 58 - "Sync Services"
Cohesion: 0.11
Nodes (8): ZoneSeverity, CRITICAL, HIGH, NORMAL, OPTIMAL, UNKNOWN, WATCH, VitalsThresholdEngineTest

### Community 59 - "Widgets"
Cohesion: 0.12
Nodes (15): colorToHex(), MetricDownsampler, metricKindFromWidgetKey(), vitalColorTokenFrom(), WidgetActivityPayload, WidgetBandPayload, WidgetColorSteps, WidgetMetricPayload (+7 more)

### Community 60 - "Sync Services"
Cohesion: 0.11
Nodes (5): ActivitySessionDao, ActivitySessionEntity, LiveWorkoutManager, WorkoutState, WorkoutSensorPollingService

### Community 61 - "Sync Services"
Cohesion: 0.05
Nodes (38): ActivityDailyUpdate, CalibrationState, DailyMetricPoint, DataFreshness, CALIBRATING, DEMO, EXPERIMENTAL, LIVE (+30 more)

### Community 63 - "Data Layer"
Cohesion: 0.16
Nodes (29): ActivityBucketDTO, ActivityDailyDTO, ActivityEventDTO, ActivityGpsPointDTO, ActivitySampleDTO, ActivitySensorPollDTO, ActivitySessionDTO, BatterySampleDTO (+21 more)

### Community 64 - "MQTT Integration"
Cohesion: 0.13
Nodes (7): MqttClient, MqttConnection, MqttEndpointConfig, MqttException, MqttMessage, MqttSessionPool, LiveMosquittoBrokerTest

### Community 65 - "Ring BLE Protocol"
Cohesion: 0.05
Nodes (39): RingCommandID, ACTIVITY_SUMMARY, ALARM, ALERT_NOTIFICATION, ANTI_LOST, APP_IDENTIFIER, AUTO_HR_MODE, BLOOD_DATA_NOTIFY (+31 more)

### Community 66 - "Settings & UI Screens"
Cohesion: 0.12
Nodes (25): toColor(), ZonePalette, CustomizeCardsButton(), HiddenMetricsTray(), rememberDashboardEditState(), ReorderDoneBar(), BpGaugeColumn(), dateLabel() (+17 more)

### Community 67 - "Coach / Test + CoachTurnError"
Cohesion: 0.10
Nodes (3): CoachTurnError, CoachTurnErrorTest, ResponsesHttpTest

### Community 70 - "Sync Services"
Cohesion: 0.10
Nodes (19): SleepRangeKey, DAY, MONTH, WEEK, YEAR, roundToInt(), SleepBar, SleepCoach (+11 more)

### Community 71 - "Widgets"
Cohesion: 0.21
Nodes (6): colorFromHex(), WidgetTileRenderer, Weight, BOLD, MEDIUM, SEMIBOLD

### Community 75 - "Coach / ActivityUpdates + Serializable"
Cohesion: 0.12
Nodes (9): ActivityUpdates, PendingAction, PendingActionKind, DELETE_ACTIVITY_SESSION, DELETE_MEAL_ENTRY, UPDATE_ACTIVITY_SESSION, UPDATE_MEAL_ENTRY, ResolvedUpdate (+1 more)

### Community 76 - "Ring BLE Protocol"
Cohesion: 0.17
Nodes (3): LuckRingEncoder, LuckRingFrame, LuckRingEncoderTest

### Community 77 - "Widgets"
Cohesion: 0.12
Nodes (10): PulseActivityWidget, PulseActivityWidgetReceiver, PulseDualMetricWidget, PulseDualMetricWidgetReceiver, PulseMetricWidget, PulseMetricWidgetReceiver, TileBitmap(), WidgetCard() (+2 more)

### Community 78 - "Core / SourceQuality + ESTIMATED"
Cohesion: 0.07
Nodes (14): SourceQuality, ESTIMATED, GOOD, LOOSE_FIT, MOTION_ARTIFACT, NEEDS_CALIBRATION, STALE, UNKNOWN (+6 more)

### Community 79 - "MQTT Integration"
Cohesion: 0.20
Nodes (7): DeviceEntity, DeviceIdentity, MqttDataSnapshot, MqttDiscovery, SensorDescriptor, MqttPrefs, MqttDiscoveryTest

### Community 80 - "Ring BLE Protocol"
Cohesion: 0.19
Nodes (4): CRPSyncEngine, TimingFrameRequest, CRPSyncEngineTest, FakeWriter

### Community 81 - "Ring BLE Protocol"
Cohesion: 0.08
Nodes (32): PacketDirection, INCOMING, OUTGOING, PulseEvent, ActivityBucket, ActivitySyncReset, ActivityUpdate, BatteryLevel (+24 more)

### Community 82 - "Core / Color + Composable"
Cohesion: 0.10
Nodes (9): drawTrendSeries(), LegendDot(), MetricWithSparkline(), SimpleLineChart(), timeAxisTicks(), TrendChart(), zoneGradientStops(), LocaleFormats (+1 more)

### Community 83 - "Sync Services"
Cohesion: 0.18
Nodes (5): awakeMinutes(), betweenRecordAwakeMinutes(), hypnogramBlocks(), AwakeMinutesTest, SleepGapsTest

### Community 84 - "Sync Services"
Cohesion: 0.17
Nodes (13): VitalsThresholdEngine, BaselineStats, MeasurementContext, ACTIVE, FASTING, POST_MEAL, RANDOM, RESTING (+5 more)

### Community 85 - "Sync Services"
Cohesion: 0.17
Nodes (3): SleepStageBlockEntity, SleepScore, SleepInsightsTest

### Community 86 - "MQTT Integration"
Cohesion: 0.14
Nodes (3): MqttPrefsStore, MqttPrefsStoreTest, FakeSharedPreferences

### Community 87 - "Ring BLE Protocol"
Cohesion: 0.12
Nodes (8): CRPDriver, RequiredSubscription, RingCommandWriter, SubscriptionMode, INDICATION, NOTIFICATION, WearableDriver, YCBTFamilyProfile

### Community 88 - "Ring BLE Protocol"
Cohesion: 0.14
Nodes (7): RWfitLegacyCodec, RWfitLegacyInbound, AckNeeded, ChecksumFailed, DeviceAck, Frame, RWfitCodecTest

### Community 90 - "Workflows"
Cohesion: 0.06
Nodes (33): KEY_ALIAS, KEY_PASSWORD, KEYSTORE_BASE64, RELEASE_KEY_ALIAS, RELEASE_KEY_PASSWORD, RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, STORE_PASSWORD (+25 more)

### Community 91 - "Coach / CoachClientResolver + Resolution"
Cohesion: 0.18
Nodes (5): CoachClientResolver, Resolution, CoachProviderSettings, CoachClientResolverTest, FakeClient

### Community 93 - "Coach / AnalysisEngine + ComparisonResult"
Cohesion: 0.13
Nodes (8): AnalysisEngine, ComparisonResult, CorrelationResult, DistributionResult, Outlier, TrendResult, AnalysisTools, AnalysisEngineTest

### Community 94 - "Health Connect"
Cohesion: 0.07
Nodes (5): SleepExporter, PendingSleep, WorkoutNetting, CRPCommands, CRPUUIDs

### Community 95 - "Sync Services"
Cohesion: 0.11
Nodes (10): BatteryNotifications, BatteryAlertEngine, Result, BatteryAlertKind, Critical, Low, BatteryAlertState, BatteryAlertMonitor (+2 more)

### Community 98 - "Sync Services"
Cohesion: 0.10
Nodes (8): BiologicalSex, FEMALE, MALE, UNSPECIFIED, GlucoseUnit, MGDL, MMOL, VitalsZoneModelTest

### Community 101 - "Dashboard"
Cohesion: 0.13
Nodes (7): MetricScope, TODAY, VITALS, MetricPrefs, MetricPrefsStore, CoachModelPicker(), MenuHeader()

### Community 102 - "Core / BarcodeSymbologies + Composable"
Cohesion: 0.09
Nodes (9): awaitFuture(), BarcodeScannerDialog(), BarcodeScannerScreen(), object@L127, BarcodeSymbologies, ScanAvailability, Checking, Granted (+1 more)

### Community 103 - "Ring BLE Protocol"
Cohesion: 0.08
Nodes (18): DemoDataPolicy, LiveSampleGate, MeasurementKind, BLOOD_PRESSURE_DIASTOLIC, BLOOD_PRESSURE_SYSTOLIC, BLOOD_SUGAR, FATIGUE, HEART_RATE (+10 more)

### Community 104 - "Ring BLE Protocol"
Cohesion: 0.09
Nodes (17): YCBTBytes, YCBTChipScheme, YCBTCommand, YCBTDevControl, YCBTFrame, YCBTFrameError, CRC, DATA (+9 more)

### Community 105 - "Core / Color + Composable"
Cohesion: 0.10
Nodes (6): AppHeader(), CardEyebrow(), ConnectionStatusPill(), greetingForHour(), SectionHeaderCaps(), RingArtView()

### Community 106 - "MQTT Integration"
Cohesion: 0.15
Nodes (4): MqttWebSocket, WebSocketInputStream, WebSocketOutputStream, MqttWebSocketTest

### Community 107 - "Ring BLE Protocol"
Cohesion: 0.15
Nodes (4): ColmiAutoHRReadout, ColmiDecoder, ColmiDeviceSupport, ColmiPacket

### Community 108 - "Ring BLE Protocol"
Cohesion: 0.15
Nodes (10): RWfitJLCodec, Pending, RWfitJLInbound, ChecksumFailed, Frame, RWfitProtocol, JieLi, JLDataType (+2 more)

### Community 109 - "Sync Services"
Cohesion: 0.29
Nodes (3): SpotMeasurementGate, Token, SpotMeasurementGateTest

### Community 111 - "Local LLM Adapter"
Cohesion: 0.15
Nodes (4): LocalOpenAICompatClient, FunctionToolSpec, ParsedToolSpecs, CoachTokenUsage

### Community 112 - "Room Entities"
Cohesion: 0.11
Nodes (12): WearableLogCategory, BATTERY, CONNECTION, ERROR, SYNC, WearableLogEntity, WearableLogLevel, ERROR (+4 more)

### Community 114 - "ViewModels"
Cohesion: 0.28
Nodes (6): UserPhysiologyProfile, VitalSample, ReferenceBand, VitalCardState, VitalsCardFactory, Inputs

### Community 115 - "Local LLM Adapter"
Cohesion: 0.10
Nodes (22): LocalStructuredOutput, JSON_OBJECT, JSON_SCHEMA, OFF, Engine, LLAMA_CPP, LM_STUDIO, OLLAMA (+14 more)

### Community 116 - "Core / DiagnosticsViewModel + ViewModel"
Cohesion: 0.12
Nodes (5): DiagnosticsViewModel, DebugCard(), DebugScreen(), EventRow(), PacketRow()

### Community 118 - "Ring BLE Protocol"
Cohesion: 0.22
Nodes (4): JringCoordinator, JringDriver, JringHistorySyncTest, FakeWriter

### Community 119 - "Sync Services"
Cohesion: 0.15
Nodes (12): awaitsRingsCopy(), buildStageBlocks(), completeSessionSurvivors(), ConnectPurge, connectPurge(), NOTHING, isConnectTransition(), replaceOverlappingSleepBlocks() (+4 more)

### Community 121 - "Room DAOs & Queries"
Cohesion: 0.12
Nodes (3): MeasurementDeletionDao, SleepRecordEditBounds, MeasurementDeletionEntity

### Community 122 - "Health Connect"
Cohesion: 0.09
Nodes (20): HealthConnectPermissions, DataTypeRow, BLOOD_GLUCOSE, BLOOD_PRESSURE, BODY_TEMPERATURE, HEART_RATE, HEART_RATE_VARIABILITY, NUTRITION (+12 more)

### Community 123 - "Nutrition Tracking"
Cohesion: 0.17
Nodes (8): OFFBrands, OFFBrandsSerializer, OFFNumber, OFFNumberSerializer, OFFNutriments, OFFProductDTO, OFFProductResponse, OFFSearchResponse

### Community 128 - "Dashboard"
Cohesion: 0.14
Nodes (13): DashboardCard, ACTIVITY, BLOOD_PRESSURE, FATIGUE, GLUCOSE, HEART_RATE, HRV, SLEEP (+5 more)

### Community 129 - "ViewModels"
Cohesion: 0.18
Nodes (8): CoachToolTraceDisclosure(), collapsedLabel(), displayLabel(), ToolTraceRow(), CoachToolCallEntity, CoachViewModel, ChatMessage, CoachState

### Community 134 - "Coach Context"
Cohesion: 0.16
Nodes (4): WeatherContextService, WeatherContextStore, Cached, Place

### Community 135 - "Local LLM Adapter"
Cohesion: 0.17
Nodes (7): LocalEndpoint, Problem, BLANK, MALFORMED, PUBLIC_CLEARTEXT, UNSUPPORTED_SCHEME, LocalEndpointTest

### Community 137 - "Room DAOs & Queries"
Cohesion: 0.17
Nodes (4): FoodProductDao, CachedFoodProductEntity, MealEntryEntity, FoodProductCache

### Community 138 - "Data Layer"
Cohesion: 0.22
Nodes (3): resolveAdjustedTime(), SleepRecordDeletionTest, FakeDeletionDao

### Community 140 - "Nutrition Tracking"
Cohesion: 0.16
Nodes (3): asFoodProduct(), FoodDatabaseClient, OpenFoodFactsClientTest

### Community 142 - "Sync Services"
Cohesion: 0.19
Nodes (10): SleepTimeline, SleepStage, ADDED, AWAKE, DEEP, LIGHT, REM, UNKNOWN (+2 more)

### Community 143 - "Ring BLE Protocol"
Cohesion: 0.18
Nodes (6): YCBTHistoryTransfer, State, IDLE, RECEIVING, REQUEST_SENT, YCBTHistoryType

### Community 144 - "User Preferences"
Cohesion: 0.16
Nodes (3): ScheduledSpo2Worker, ScheduledSpo2Prefs, ScheduledSpo2PrefsTest

### Community 145 - "Workflows"
Cohesion: 0.08
Nodes (23): jobs, test, name, on, pull_request, push, workflow_dispatch, permissions (+15 more)

### Community 146 - "Coach Providers & Config"
Cohesion: 0.24
Nodes (6): CoachModelCatalog, Cached, Entry, Result, Failure, Success

### Community 147 - "Coach Providers & Config"
Cohesion: 0.09
Nodes (21): GeminiModel, FLASH_LATEST, FLASH_LITE_LATEST, PRO_LATEST, MiniMaxModel, M2, M21, M21_HIGHSPEED (+13 more)

### Community 148 - "Notifications"
Cohesion: 0.12
Nodes (15): CoachNotificationOutcome, Sent, SkippedDisabled, SkippedDuplicate, SkippedNoData, SkippedNoSleepData, SkippedNoSlot, SkippedStaleData (+7 more)

### Community 151 - "Update"
Cohesion: 0.17
Nodes (11): GithubAsset, GithubRelease, UpdateChecker, UpdateCheckResult, Failed, Skipped, UpdateAvailable, UpToDate (+3 more)

### Community 154 - "MQTT Integration"
Cohesion: 0.23
Nodes (6): MqttExporter, Result, Failure, Skipped, Success, MqttSettingsScreen()

### Community 155 - "Ring BLE Protocol"
Cohesion: 0.23
Nodes (3): LuckRingFrameAssembler, LuckRingPacketizer, LuckRingProtocolTest

### Community 156 - "Coach / JsonElement + CoachSummaryGenerator"
Cohesion: 0.15
Nodes (3): CoachSummaryGenerator, CoachSummaryPromptBuilder, OpenAIRequestBuilderTest

### Community 157 - "Coach Tools"
Cohesion: 0.21
Nodes (3): NutritionTools, roundToLong(), FoodProduct

### Community 158 - "Ring BLE Protocol"
Cohesion: 0.19
Nodes (8): SpotVitalNoReading, SpotVitalSample, SpotVital, HRV, STRESS, TEMPERATURE, SpotVitalWindow, SpotVitalWindowTest

### Community 162 - "Core / Context + AppServices"
Cohesion: 0.13
Nodes (5): AppServices, StartupGate, CoachSummaryCoordinator, CoachCheckinSettings, StartupGateTest

### Community 163 - "Local LLM Adapter"
Cohesion: 0.20
Nodes (6): LocalModelCatalog, ModelInfo, Result, Failure, Success, LocalModelCatalogTest

### Community 164 - "Data Layer"
Cohesion: 0.28
Nodes (3): historyMeasurementId(), MeasurementDeletionTest, FakeDeletionDao

### Community 165 - "Exporters"
Cohesion: 0.24
Nodes (3): VitalsExporter, PendingKind, VitalsExporterFilteringTest

### Community 167 - "Ring BLE Protocol"
Cohesion: 0.19
Nodes (11): LuckRingBytes, LuckRingCmdType, ACK, REQUEST, SEND, SEND_NO_ACK, LuckRingDataType, Partial (+3 more)

### Community 169 - "Sync Services"
Cohesion: 0.11
Nodes (20): MetricKind, BLOOD_PRESSURE, FATIGUE, GLUCOSE, HEART_RATE, HRV, SPO2, STRESS (+12 more)

### Community 170 - "Core / Context + CoroutineWorker"
Cohesion: 0.16
Nodes (3): toCardInputs(), WidgetRefreshWorker, WidgetSnapshotPublisher

### Community 173 - "Core / Context + Serializable"
Cohesion: 0.15
Nodes (4): MqttTransport, TCP, WEBSOCKET, defaultPortFor()

### Community 174 - "Ring BLE Protocol"
Cohesion: 0.23
Nodes (4): JringHistorySync, Leg, ACTIVITY, HEART_RATE

### Community 175 - "Ring BLE Protocol"
Cohesion: 0.26
Nodes (3): LuckRingDriver, LuckRingDriverTest, FakeWriter

### Community 176 - "UI Components"
Cohesion: 0.22
Nodes (3): ValuePoint, ZoneLineSplitter, ZoneLineSplitterTest

### Community 177 - "Widgets"
Cohesion: 0.11
Nodes (17): WidgetMetric, ACTIVITY, BLOOD_PRESSURE, FATIGUE, GLUCOSE, HEART_RATE, HRV, SLEEP (+9 more)

### Community 180 - "Settings & UI Screens"
Cohesion: 0.25
Nodes (5): CoachConversationSummary, CoachHistorySheet(), CoachHistoryText, HistoryRow(), CoachHistoryTextTest

### Community 182 - "Ring BLE Protocol"
Cohesion: 0.13
Nodes (7): BandFunction, JringBandCapabilities, RingPacket, RingProtocolError, InvalidHex, InvalidLength, RingUUIDs

### Community 183 - "Sync Services"
Cohesion: 0.24
Nodes (4): BatteryProjection, Estimate, Sample, BatteryProjectionTest

### Community 184 - "Sync Services"
Cohesion: 0.25
Nodes (3): DerivedStress, Reading, DerivedStressTest

### Community 190 - "Sync Services"
Cohesion: 0.31
Nodes (3): MetricsProfileValues, WorkoutMetricsEngine, WorkoutMetricsEngineTest

### Community 198 - "Sync Services"
Cohesion: 0.37
Nodes (3): clearPhoneStepsOnRow(), phoneStepRow(), EventPersistencePhoneWriteTest

### Community 204 - "Notifications"
Cohesion: 0.15
Nodes (9): NotificationContextPacket, DayContext, GoalContext, MemoryContext, MetricStats, SleepContext, VitalsContext, WorkoutContext (+1 more)

### Community 206 - "Ring BLE Protocol"
Cohesion: 0.21
Nodes (4): GattOp, CommandWrite, DescriptorWrite, Read

### Community 207 - "Ring BLE Protocol"
Cohesion: 0.35
Nodes (3): SubscriptionSetupGate, Observed, SubscriptionSetupGateTest

### Community 209 - "Core / GaugeGeometry + ClosedFloatingPointRange"
Cohesion: 0.24
Nodes (3): drawRoundTip(), GaugeGeometry, VitalRingGauge()

### Community 210 - "Ring BLE Protocol"
Cohesion: 0.35
Nodes (3): LuckRingHistorySyncTest, FakeWriter, Spy

### Community 212 - "Sync Services"
Cohesion: 0.24
Nodes (5): ManualActivityError, EndsInFuture, InvalidActivityType, InvalidDuration, ManualActivityServiceTest

### Community 213 - "UI Components"
Cohesion: 0.15
Nodes (11): RestartResult, NOT_CONNECTED, SENT, UNSUPPORTED, RingRestartDialog(), RingRestartStep, CHARGE, CONFIRM (+3 more)

### Community 215 - "Coach Providers & Config"
Cohesion: 0.17
Nodes (10): CoachProviderMode, BACKEND_PROXY, LOCAL_OPENAI_COMPAT, OFFLINE_STUB, USER_GEMINI_KEY, USER_MINIMAX_KEY, USER_OPENAI_KEY, USER_OPENCODE_GO_KEY (+2 more)

### Community 219 - "Diagnostics Export"
Cohesion: 0.31
Nodes (3): DiagnosticsRetention, DiagnosticsRetentionTest, Recorder

### Community 220 - "Ring BLE Protocol"
Cohesion: 0.18
Nodes (11): HistoryType, BLOOD_PRESSURE, BLOOD_SUGAR, BREATHE, HEART_RATE, HRV, SLEEP, SPO2 (+3 more)

### Community 223 - "Coach Providers & Config"
Cohesion: 0.20
Nodes (10): OpenCodeConsoleModel, CLAUDE_HAIKU, CLAUDE_OPUS, CLAUDE_SONNET, DEEPSEEK, GEMINI_ARGON, GEMINI_FLASH, GLM (+2 more)

### Community 225 - "Notifications"
Cohesion: 0.51
Nodes (8): SerializablePacket, SerializableDayContext, SerializableGoalContext, SerializableMemoryContext, SerializableMetricStats, SerializableSleepContext, SerializableVitalsContext, SerializableWorkoutContext

### Community 226 - "Ring BLE Protocol"
Cohesion: 0.33
Nodes (3): ColmiBytes, ColmiCommandID, ColmiUUIDs

### Community 227 - "Ring BLE Protocol"
Cohesion: 0.20
Nodes (10): Stage, ACTIVITY, DONE, HEART_RATE, HRV, IDLE, SLEEP, SPO2 (+2 more)

### Community 228 - "Sync Services"
Cohesion: 0.40
Nodes (3): RingClockStall, Pass, State

### Community 230 - "Coach Providers & Config"
Cohesion: 0.22
Nodes (9): OpenRouterModel, CLAUDE_HAIKU, CLAUDE_OPUS, CLAUDE_SONNET, DEEPSEEK, GEMINI_FLASH, GEMINI_PRO, GPT_LUNA (+1 more)

### Community 232 - "Coach Agent Loop"
Cohesion: 0.22
Nodes (8): CoachTraceEvent, TraceStatus, COMPLETED_TOOL, DONE, FAILED_TOOL, RUNNING_TOOL, THINKING, WRITING_ANSWER

### Community 234 - "Room DAOs & Queries"
Cohesion: 0.42
Nodes (3): DebugDao, DebugDatabaseRow, DebugTableCount

### Community 235 - "Health Connect"
Cohesion: 0.28
Nodes (5): HealthConnectAvailability, AVAILABLE, PROVIDER_UPDATE_REQUIRED, UNAVAILABLE, HealthConnectSdk

### Community 237 - "Nutrition Tracking"
Cohesion: 0.28
Nodes (6): OpenFoodFactsError, Decoding, HttpStatus, InvalidUrl, Network, RateLimited

### Community 239 - "Coach Providers & Config"
Cohesion: 0.25
Nodes (8): OpenCodeGoModel, CLAUDE_HAIKU, DEEPSEEK, GEMINI_ARGON, GLM, GLM_FLASH, GPT_LUNA, KIMI_PRO

### Community 240 - "Coach Context"
Cohesion: 0.46
Nodes (3): CoachContextBuilder, DataQualityAnalyzer, Inputs

### Community 255 - "Sync Services"
Cohesion: 0.40
Nodes (5): Outcome, FAILED, REJECTED, RUNNING, SUCCEEDED

### Community 256 - "UI Components"
Cohesion: 0.40
Nodes (5): Action, CONNECT, DISCONNECT, PENDING, SET_UP

### Community 257 - "Settings & UI Screens"
Cohesion: 0.50
Nodes (4): ResetAction, ResetAppData, UnpairAndReset, UnpairRing

## Knowledge Gaps
- **502 isolated node(s):** `NONE`, `MINIMAL`, `LOW`, `MEDIUM`, `HIGH` (+497 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 1150 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **109 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PulseLoopDatabase` connect `Sync Services` to `Room DAOs & Queries`, `ViewModels`, `Core / Composable + ClosedFloatingPointRange`, `Settings & UI Screens`, `ViewModels`, `Room DAOs & Queries`, `Core / Composable + Color`, `Sync Services`, `Data Layer`, `Core / CoroutineWorker + Context`, `Core / Context + Job`, `Core / Composable + ImageVector`, `Settings & UI Screens`, `Health Connect`, `Strava`, `Core / Device + NutritionExporter`, `MQTT Integration`, `Core / Context + AppServices`, `Onboarding`, `Data Layer`, `Exporters`, `Diagnostics Export`, `Sync Services`, `Core / Context + CoroutineWorker`, `Coach Summaries`, `Core / Context + PendingBarcodeProduct`, `Coach Tools`, `Sync Services`, `Data Layer`, `Sync Services`, `MQTT Integration`, `Notifications`, `Sync Services`, `Ring BLE Protocol`, `Health Connect`, `Ring BLE Protocol`, `Coach Context`, `Room Entities`, `Core / DiagnosticsViewModel + ViewModel`, `Sync Services`, `Room DAOs & Queries`?**
  _High betweenness centrality (0.176) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `RingSyncCoordinator` (e.g. with `HRSampleWindow` and `LiveGateReopen`) actually correct?**
  _`RingSyncCoordinator` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NONE`, `MINIMAL`, `LOW` to the rest of the system?**
  _502 weakly-connected nodes found - possible missing edges._
- **Should `Room DAOs & Queries` be split into smaller, more focused modules?**
  _Cohesion score 0.02992925811717758 - nodes in this community are weakly interconnected._
- **Why does `RingDecodedEvent` connect `Ring BLE Protocol` to `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Sync Services`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `Ring BLE Protocol` be split into smaller, more focused modules?**
  _Cohesion score 0.05549450549450549 - nodes in this community are weakly interconnected._
- **Why does `RingSyncCoordinator` connect `Sync Services` to `Sync Services`, `Ring BLE Protocol`, `Core / Composable + Color`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Ring BLE Protocol`, `Core / Context + Job`, `Core / Composable + ImageVector`, `Settings & UI Screens`, `Core / Composable + Modifier`, `Ring BLE Protocol`, `Core / Context + AppServices`, `Sync Services`, `Sync Services`, `Sync Services`, `Ring BLE Protocol`, `UI Components`, `Sync Services`, `Core / DiagnosticsViewModel + ViewModel`, `Ring BLE Protocol`, `Ring BLE Protocol`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._