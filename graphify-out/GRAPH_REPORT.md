# Graph Report - opengluco  (2026-12-29)

## Corpus Check
- 164 files · ~150,753 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 29, .bat 4, (none) 3)

## Summary
- 2145 nodes · 6076 edges · 152 communities (68 shown, 84 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.89)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `105039d0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppUpdateInstaller.kt
- OpenGlucoRepository
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- ClinicalReportsCalculatorTest
- GlucoseComplicationService.kt
- WearBluetoothRfcommService.kt
- MobileDashboardScreen
- ConfigurationDiagnosticsDialog.kt
- SensorInfo
- QrAuthHelper
- AlarmRepository
- QrLoginCarScreen.kt
- ResponsiveLayout.kt
- WearDashboardScreen.kt
- EmpiricalStressChallengeTest
- .generateCsv
- ClinicalActionButtonRow
- WearSettingsScreen
- WearQrLoginScreen.kt
- wear/MainActivity.kt
- QrScannerScreen
- OpenGlucoRepository.kt
- QrPairingPayload
- Test
- OpenGlucoInterceptor
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- SensorLifecycleState
- WearDashboardViewModel.kt
- MobileStatDetailModal
- LocalGlucoseDatabase
- getGlucoseValueColor
- UserPreferencesRepository.kt
- LocalGlucoseDatabase.kt
- getClinicalStatusColor
- GlucoseMonitorForegroundService.kt
- WearApkInstaller.kt
- GlucoseTileService.kt
- Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- GlucoseMeasurement
- .purgeAllLocalData
- OpenGlucoProvider.kt
- BRIEFING.md
- WearQrLoginScreen
- E2ETier1FeatureCoverageTest
- Reglas de Proyecto: OpenGluco Ecosystem
- UserSettings
- ReportsHubScreen
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- GlucoseEventMarker
- launch
- PULL_REQUEST_TEMPLATE.md
- TEST_READY.md
- OpenGluco Ecosystem
- no_emojis.md
- PROMPT PARA RETOMAR EL PROYECTO CON AGENTES (ANTIGRAVITY / TEAMWORK)
- rules/graphify.md
- workflows/graphify.md
- ResponsiveLayoutTest.kt
- AlarmSerializationSyncTest.kt
- intent
- GlucoseAlarm
- WearUpdateDialog
- WearBluetoothSecurityTest
- ClinicalReportsCalculator.kt
- GlucoseUnit
- GlucoseAlarmWorker.kt
- MetricPeriod
- WearLoginViewModel.kt
- AutoTtsAlertManager
- WearStatDetailModal
- .decrypt
- Sistema de Diseno: OpenGluco (Minimalista Clinico)
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- MobileGlucoseChart
- WatchUpdateUiStage
- LegalNoticeDialog
- DashboardTimeframe
- .onEnabled
- DualFloatingOrbs
- log
- WearDashboardScreen
- AlarmDismissReceiver.kt
- KeystoreCryptoHelper
- E2ETier4RealWorldScenariosTest.kt
- Test
- AlarmSoundType
- LocalGlucoseDatabaseTest
- app.js
- asserttrue
- UnifiedSensorQualitySection
- AutoManifestAndSecurityTest.kt
- HealthDataExporter.kt
- EmpiricalStressChallengeTest.kt
- BaseResponse
- mobile/ui/theme/Theme.kt
- AppUpdateRepositoryTest.kt
- SensorDurationDialog
- AlarmSeverity
- copyCustomAudioToInternalStorage
- ModelSanityTest.kt
- .onEnabled
- ConnectionItem
- WearGlucoseGauge
- .parseEpoch
- AppUpdateRepository
- first
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- PatientListCarScreen.kt
- WearApkUpdateSender.kt
- ClinicalSparklineWithSensor
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- write_adrs.js

## God Nodes (most connected - your core abstractions)
1. `GlucoseMeasurement` - 157 edges
2. `UserPreferencesRepository` - 104 edges
3. `GlucoseUnit` - 60 edges
4. `SensorInfo` - 60 edges
5. `GlucoseAlarm` - 59 edges
6. `AlarmRepository` - 44 edges
7. `OpenGlucoRepository` - 42 edges
8. `MobileDashboardScreen()` - 41 edges
9. `ClinicalModelsTest` - 41 edges
10. `ConnectionItem` - 40 edges

## Surprising Connections (you probably didn't know these)
- `2. Empaquetado y Verificacion Criptografica` --references--> `AppUpdateRepository`  [INFERRED]
  .agents/skills/opengluco-release-ota/SKILL.md → core/data/src/main/java/com/example/opengluco/core/data/AppUpdateRepository.kt
- `Data Portability CSV Contract (`HealthDataExporter`)` --references--> `HealthDataExporter`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/HealthDataExporter.kt
- `Cryptographic Contract (`KeystoreCryptoHelper`)` --references--> `KeystoreCryptoHelper`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/KeystoreCryptoHelper.kt
- `4. Decision Elegida` --references--> `CgmCurveSmoother`  [INFERRED]
  docs/adr/0001-arquitectura-modular-compartida.md → core/model/src/main/java/com/example/opengluco/core/model/CgmCurveSmoother.kt
- `2. App Movil (`app-mobile`)` --references--> `MobileSettingsScreen()`  [INFERRED]
  AGENTS.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt

## Import Cycles
- None detected.

## Communities (152 total, 84 thin omitted)

### Community 0 - "AppUpdateInstaller.kt"
Cohesion: 0.13
Nodes (9): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+1 more)

### Community 1 - "OpenGlucoRepository"
Cohesion: 0.13
Nodes (10): AuthExpiredException, NetworkException, OpenGlucoRegion, AP, DE, EU, FR, JP (+2 more)

### Community 7 - "WearBluetoothRfcommService.kt"
Cohesion: 0.12
Nodes (5): WearBluetoothRfcommService, 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 8 - "MobileDashboardScreen"
Cohesion: 0.23
Nodes (16): AmbientClinicalWash(), DailyStatItem(), DashboardClinicalErrorBanner(), DashboardSensorCard(), DashboardStatsCard(), MinimalStatColumn(), MobileDashboardScreen(), MobileSettingsScreen() (+8 more)

### Community 10 - "SensorInfo"
Cohesion: 0.09
Nodes (3): 4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`), SensorInfo, ClinicalModelsTest

### Community 13 - "QrLoginCarScreen.kt"
Cohesion: 0.24
Nodes (4): onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 14 - "ResponsiveLayout.kt"
Cohesion: 0.16
Nodes (10): rememberResponsiveDimensions(), ResponsiveDimensions, WindowHeightClass, COMPACT, EXPANDED, MEDIUM, WindowWidthClass, COMPACT (+2 more)

### Community 16 - "WearDashboardScreen.kt"
Cohesion: 0.12
Nodes (4): PatientSelectorChip(), WearSparklineChart(), object@L73, WearLegalTexts

### Community 18 - ".generateCsv"
Cohesion: 0.15
Nodes (3): HealthDataExporter, E2ETier2BoundaryCornerCasesTest, HealthDataExporterTest

### Community 19 - "ClinicalActionButtonRow"
Cohesion: 0.27
Nodes (7): MobileLoginScreen(), ClinicalActionButtonRow(), ClinicalBottomSheetDialog(), ClinicalKeyValueRow(), ClinicalPrimaryButton(), ClinicalSecondaryButton(), TargetRangeDialog()

### Community 20 - "WearSettingsScreen"
Cohesion: 0.05
Nodes (30): AutoClinicalSafetyTest, MobileLegalComplianceTest, WearLegalNoticeDialog(), WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR (+22 more)

### Community 22 - "wear/MainActivity.kt"
Cohesion: 0.14
Nodes (4): MainActivity, WearAppNavigation(), WearLoginScreen(), LibreWearTheme()

### Community 23 - "QrScannerScreen"
Cohesion: 0.17
Nodes (8): MobileAppNavigation(), CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90(), transferSessionToDevice()

### Community 25 - "QrPairingPayload"
Cohesion: 0.29
Nodes (4): QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.20
Nodes (4): GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 30 - "SensorLifecycleState"
Cohesion: 0.16
Nodes (14): Active, AuthExpired, ClinicalErrorType, Expired, Generic, lifecycleState(), NetworkError, None (+6 more)

### Community 31 - "WearDashboardViewModel.kt"
Cohesion: 0.18
Nodes (6): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel

### Community 33 - "MobileStatDetailModal"
Cohesion: 0.24
Nodes (8): DetailListContainer(), DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "getGlucoseValueColor"
Cohesion: 0.20
Nodes (6): PatientHeaderChip(), PatientSelectorModal(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor(), getGlucoseValueColor()

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.29
Nodes (3): getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 46 - "WearApkInstaller.kt"
Cohesion: 0.06
Nodes (18): 0. Gate Previo, 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1), 2. Empaquetado y Verificacion Criptografica, 3. Git y Publicacion en GitHub Releases, 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS, OpenGluco Release Local y Wear OS OTA Runbook, WearAuthMessageListenerService, Error (+10 more)

### Community 47 - "GlucoseTileService.kt"
Cohesion: 0.07
Nodes (4): 3. App Reloj (`app-wear`), WearLiveSnapshot, WearSurfaceUpdater, GlucoseTileService

### Community 48 - "Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem"
Cohesion: 0.29
Nodes (6): 1. Paleta de Colores y Tokens Clinicos Oficiales, 2. Directrices de Interfaz Movil (`app-mobile`), 3. Directrices Wear OS (`app-wear`), 5. Invariantes de Telemetria y Formateo, Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem, Superficies OLED y Lienzo Unificado

### Community 49 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 50 - "1. Reglas Innegociables del Proyecto"
Cohesion: 0.20
Nodes (9): 1. Reglas Innegociables del Proyecto, 2. Flujo de Trabajo para Contribuciones, 3. Estructura de Modulos, 4. Convenciones de Codigo, A. Prohibicion Estricta de Emojis, B. Invariante de Seguridad Clinica (MDDS), C. Tokens de Diseno y Formato, D. Mencion a Abbott Laboratories y Marcas (+1 more)

### Community 51 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 52 - "GlucoseMeasurement"
Cohesion: 0.13
Nodes (4): CgmCurveSmoother, CubicBezierSegment, GlucoseMeasurement, CgmCurveSmootherTest

### Community 53 - ".purgeAllLocalData"
Cohesion: 0.15
Nodes (11): Architecture, Code Layout, Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Feature Inventory, Interface Contracts, Legal & Regulatory String Constants, Milestones (+3 more)

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 58 - "Reglas de Proyecto: OpenGluco Ecosystem"
Cohesion: 0.22
Nodes (8): 1. Directrices de Interfaz y Tokens Clinicos, 2. App Movil (`app-mobile`), 4. Persistencia y Datos (`core:data`), 5. Invariantes de Telemetria y Formato, 6. Mencion a Abbott Laboratories y Blindaje Legal, 7. Arquitectura y Grafo de Conocimiento (Graphify), 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda), Reglas de Proyecto: OpenGluco Ecosystem

### Community 61 - "ReportsHubScreen"
Cohesion: 0.27
Nodes (5): MetricColumn(), ReportsHubScreen(), ReportUnifiedSection(), TirCategoryRow(), ClinicalReportsCalculator

### Community 62 - "bug_report.md"
Cohesion: 0.29
Nodes (6): Comportamiento Esperado, Contexto Adicional, Descripcion del Problema, Informacion del Dispositivo, Modulo Afectado, Pasos para Reproducir

### Community 63 - "feature_request.md"
Cohesion: 0.29
Nodes (6): Alternativas Consideradas, Conformidad Regulatoria (MDDS), Contexto Adicional, Descripcion de la Funcionalidad, Justificacion y Caso de Uso, Modulo Objetivo

### Community 64 - "Codigo de Conducta del Contribuyente"
Cohesion: 0.33
Nodes (5): Atribucion, Codigo de Conducta del Contribuyente, Nuestro Compromiso, Nuestros Estandares, Responsabilidades de Aplicacion

### Community 65 - "ConfigurationDiagnosticsDialog"
Cohesion: 0.31
Nodes (4): ConfigurationDiagnosticsDialog(), DiagnosticItemRow(), SystemDiagnosticsHelper, SystemDiagnosticsState

### Community 66 - "GlucoseEventMarker"
Cohesion: 0.14
Nodes (20): EmptyNotesState(), EventCategoryTile(), eventColor(), eventIcon(), EventNoteTimelineRow(), formatDayGroupHeader(), GlucoseEventDeleteDialog(), GlucoseEventEditorDialog() (+12 more)

### Community 68 - "PULL_REQUEST_TEMPLATE.md"
Cohesion: 0.40
Nodes (4): Descripcion del Cambio, Lista de Verificacion de Calidad y Cumplimiento, Modulos Modificados, Tipo de Cambio

### Community 69 - "TEST_READY.md"
Cohesion: 0.40
Nodes (4): 1. Executive Summary, 2. Test Suite Breakdown by Module, 3. Tier Coverage Matrix, 4. How to Run the Tests

### Community 70 - "OpenGluco Ecosystem"
Cohesion: 0.05
Nodes (35): MobileDualFloatingOrbs(), 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854) (+27 more)

### Community 78 - "GlucoseAlarm"
Cohesion: 0.22
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 79 - "WearUpdateDialog"
Cohesion: 0.21
Nodes (4): WatchOtaStatus, WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.09
Nodes (24): AverageGlucoseReport, BlockMetric, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile (+16 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.24
Nodes (10): AlarmConfigSection(), AlarmCreationDialog(), AlarmGroupSection(), AlarmSoundPickerSheet(), AlarmUnifiedRow(), ClinicalRangeSummaryStrip(), TimeStepperBlock(), GlucoseUnit (+2 more)

### Community 87 - "GlucoseAlarmWorker.kt"
Cohesion: 0.14
Nodes (3): GlucoseAlarmWorker, WearGlucoseSyncWorker, withCustomDuration()

### Community 88 - "MetricPeriod"
Cohesion: 0.40
Nodes (5): MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

### Community 89 - "WearLoginViewModel.kt"
Cohesion: 0.27
Nodes (6): Error, Idle, Loading, Success, WearLoginUiState, WearLoginViewModel

### Community 91 - "WearStatDetailModal"
Cohesion: 0.22
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, StatRow(), WearStatDetailModal()

### Community 94 - "Sistema de Diseno: OpenGluco (Minimalista Clinico)"
Cohesion: 0.20
Nodes (9): 1. Filosofia y Estilo Visual, 2. Paleta de Colores Oficial, 4. Interactividad y Feedback Haptico, 5. Mapeo de Codigo Jetpack Compose, 6. Mencion a Abbott Laboratories y Marcas Registradas, Estados Clinicos de Glucosa, Fondos y Superficies OLED, Sistema de Diseno: OpenGluco (Minimalista Clinico) (+1 more)

### Community 95 - "[ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido"
Cohesion: 0.20
Nodes (9): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), 6. Reglas de Validacion y Cumplimiento (Enforcement), [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido, Consecuencias Negativas / Riesgos Asumidos: (+1 more)

### Community 96 - "MobileGlucoseChart"
Cohesion: 0.16
Nodes (6): clinicalStatusLabel(), DashboardHeroSection(), formatChartTime(), MobileGlucoseChart(), object@L2538, FastDateParser

### Community 97 - "WatchUpdateUiStage"
Cohesion: 0.25
Nodes (8): WatchUpdateUiStage, AVAILABLE, CHECKING, DOWNLOADING, ERROR, INSTALLING, READY_TO_INSTALL, UP_TO_DATE

### Community 98 - "LegalNoticeDialog"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

### Community 99 - "DashboardTimeframe"
Cohesion: 0.25
Nodes (7): DashboardTimeframe, H1, H12, H2, H24, H6, H8

### Community 101 - "DualFloatingOrbs"
Cohesion: 0.29
Nodes (5): DualFloatingOrbs(), 3. Jerarquia y Distribucion Espacial en Wear OS, A. Esferas Flotantes Superiores (`DualFloatingOrbs`), B. Grafica Sparkline + Badge de Sensor, Especificaciones de Componentes:

### Community 103 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 109 - "AlarmSoundType"
Cohesion: 0.09
Nodes (20): MobileAlarmSyncHelper, AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30 (+12 more)

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 116 - "EmpiricalStressChallengeTest.kt"
Cohesion: 0.14
Nodes (4): E2ETier3CrossFeatureCombinationsTest, QrDeviceType, ANDROID_AUTO, WEAR_OS

### Community 122 - "SensorDurationDialog"
Cohesion: 0.83
Nodes (3): DurationOption, DurationOptionRow(), SensorDurationDialog()

### Community 123 - "AlarmSeverity"
Cohesion: 0.10
Nodes (9): WearAlarmDismissReceiver, WearAlarmNotificationHelper, AlarmSeverity, ALERT, INFORMATIVE, URGENT, AlarmType, HIGH (+1 more)

### Community 127 - "ConnectionItem"
Cohesion: 0.53
Nodes (8): ActiveSensorEntry, AuthTicket, ConnectionItem, DeviceInfo, GraphData, LoginData, ResponseError, UserProfile

### Community 140 - "AppUpdateRepository"
Cohesion: 0.15
Nodes (4): Guardrails Obligatorios, Protocolo de Publicacion y Actualizaciones OTA (Bajo Demanda), AppUpdateRepository, AppReleaseInfo

### Community 148 - "OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema"
Cohesion: 0.40
Nodes (4): Archivos, Novedades Principales, OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema, Visualización

### Community 159 - "[ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion"
Cohesion: 0.29
Nodes (6): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion

### Community 168 - "[ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis"
Cohesion: 0.50
Nodes (3): 1. Contexto y Declaracion del Problema, 2. Reglas Deterministas Forzadas, [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis

### Community 174 - "write_adrs.js"
Cohesion: 0.33
Nodes (3): docsDir, fs, path

## Knowledge Gaps
- **255 isolated node(s):** `H24`, `H12`, `H8`, `H6`, `H2` (+250 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 550 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **84 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `WearGlucoseGauge`, `OpenGlucoRepository`, `UserPreferencesRepository`, `ClinicalReportsCalculatorTest`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `WearDashboardScreen.kt`, `EmpiricalStressChallengeTest`, `.generateCsv`, `OpenGlucoRepository.kt`, `ClinicalSparklineWithSensor`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `LocalGlucoseDatabase`, `UserPreferencesRepository.kt`, `LocalGlucoseDatabase.kt`, `GlucoseMonitorForegroundService.kt`, `GlucoseTileService.kt`, `.purgeAllLocalData`, `E2ETier1FeatureCoverageTest`, `UserSettings`, `ReportsHubScreen`, `GlucoseEventMarker`, `launch`, `OpenGluco Ecosystem`, `WearBluetoothSecurityTest`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `MobileGlucoseChart`, `DualFloatingOrbs`, `log`, `WearDashboardScreen`, `E2ETier4RealWorldScenariosTest.kt`, `LocalGlucoseDatabaseTest`, `asserttrue`, `UnifiedSensorQualitySection`, `HealthDataExporter.kt`, `EmpiricalStressChallengeTest.kt`, `BaseResponse`, `ModelSanityTest.kt`, `ConnectionItem`?**
  _High betweenness centrality (0.230) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `AlarmConfigSection.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `QrLoginCarScreen.kt`, `QrScannerScreen.kt`, `WearDashboardScreen.kt`, `first`, `ClinicalActionButtonRow`, `WearSettingsScreen`, `WearQrLoginScreen.kt`, `wear/MainActivity.kt`, `QrScannerScreen`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `LocalGlucoseDatabase`, `UserPreferencesRepository.kt`, `LocalGlucoseDatabase.kt`, `GlucoseMonitorForegroundService.kt`, `WearApkInstaller.kt`, `GlucoseTileService.kt`, `.purgeAllLocalData`, `OpenGlucoProvider.kt`, `WearQrLoginScreen`, `Reglas de Proyecto: OpenGluco Ecosystem`, `UserSettings`, `ReportsHubScreen`, `GlucoseEventMarker`, `launch`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `GlucoseUnit`, `GlucoseAlarmWorker.kt`, `WearLoginViewModel.kt`, `.decrypt`, `.instantPrefs`, `log`?**
  _High betweenness centrality (0.123) - this node is a cross-community bridge._
- **Why does `GlucoseUnit` connect `GlucoseUnit` to `WearGlucoseGauge`, `GlucoseComplicationService.kt`, `AlarmConfigSection.kt`, `MobileDashboardScreen`, `ConfigurationDiagnosticsDialog.kt`, `WearDashboardScreen.kt`, `.generateCsv`, `ClinicalActionButtonRow`, `ClinicalSparklineWithSensor`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `MobileStatDetailModal`, `getGlucoseValueColor`, `UserPreferencesRepository.kt`, `GlucoseTileService.kt`, `E2ETier1FeatureCoverageTest`, `UserSettings`, `ReportsHubScreen`, `GlucoseEventMarker`, `launch`, `OpenGluco Ecosystem`, `MobileDashboardScreen.kt`, `WearStatDetailModal`, `MobileGlucoseChart`, `DualFloatingOrbs`, `log`, `WearDashboardScreen`, `E2ETier4RealWorldScenariosTest.kt`, `EmpiricalStressChallengeTest.kt`?**
  _High betweenness centrality (0.034) - this node is a cross-community bridge._
- **Are the 27 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testAggregateByTimeWindow_averagesCustomThreeMinuteClockBuckets()` and `.testAggregateByTimeWindow_deduplicatesAndHandlesTwoPointsInSameSlot()`) actually correct?**
  _`GlucoseMeasurement` has 27 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 16 inferred relationships involving `SensorInfo` (e.g. with `4. Persistencia y Datos (`core:data`)` and `2. Directrices de Interfaz Movil (`app-mobile`)`) actually correct?**
  _`SensorInfo` has 16 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H8` to the rest of the system?**
  _255 weakly-connected nodes found - possible documentation gaps or missing edges._