# Graph Report - opengluco  (2026-12-29)

## Corpus Check
- 161 files · ~143,218 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 37 file(s) not represented in the graph (top: .xml 26, .bat 4, (none) 3)

## Summary
- 2053 nodes · 5710 edges · 148 communities (73 shown, 75 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 107 edges (avg confidence: 0.89)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `42ca9711`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- InstallOutcome
- QrScannerScreen
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- wear/MainActivity.kt
- ConfigurationDiagnosticsDialog.kt
- WearBluetoothRfcommService.kt
- MobileSettingsScreen
- ClinicalReportsCalculatorTest
- GlucoseMeasurement
- AlarmRepository
- Dp
- OpenGluco Ecosystem
- WearDashboardScreen.kt
- EmpiricalStressChallengeTest
- E2ETier2BoundaryCornerCasesTest.kt
- WidgetChartRenderer.kt
- MobileLegalComplianceTest
- SensorLifecycleState
- ClinicalReportsCalculator
- UserPreferencesRepository.kt
- QrAuthHelper
- OpenGlucoRepository.kt
- Test
- ConnectionItem
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- .parseEpoch
- WearDashboardViewModel
- MobileStatDetailModal
- LocalGlucoseDatabase
- getGlucoseValueColor
- QrLoginCarScreen.kt
- GlucoseTileService.kt
- getClinicalStatusColor
- LegalNoticeType
- WearApkInstaller.kt
- DualFloatingOrbs
- Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- E2ETier4RealWorldScenariosTest.kt
- .purgeAllLocalData
- 2. Test Tiers & Methodology
- BRIEFING.md
- ReportsHubScreen
- E2ETier1FeatureCoverageTest
- AlarmSeverity
- MobileDashboardScreen
- UserSettings
- fillmaxwidth
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- OpenGlucoInterceptor
- QrPairingPayload
- PULL_REQUEST_TEMPLATE.md
- TEST_READY.md
- WearStatDetailModal
- no_emojis.md
- PROMPT PARA RETOMAR EL PROYECTO CON AGENTES (ANTIGRAVITY / TEAMWORK)
- rules/graphify.md
- workflows/graphify.md
- WearSettingsScreen
- ClinicalErrorType
- WearLoginViewModel.kt
- GlucoseAlarm
- WearUpdateDialog
- MobileGlucoseChart
- ClinicalReportsCalculator.kt
- GlucoseUnit
- GlucoseAlarmWorker.kt
- MetricPeriod
- ClinicalSparklineWithSensor
- Sistema de Diseno: OpenGluco (Minimalista Clinico)
- [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer
- .decrypt
- 4.2 Invariantes de Seguridad Implementadas en OpenGluco:
- copyCustomAudioToInternalStorage
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- DashboardTimeframe
- WindowHeightClass
- WearBluetoothSecurityTest
- mobile/MainActivity.kt
- dispatchers
- TirCategory
- file
- OpenGlucoProvider.kt
- AppUpdateRepository
- EmpiricalStressChallengeTest.kt
- QrAuthHelper.kt
- AutoTtsAlertManager
- WindowWidthClass
- MobileAlarmSyncHelper.kt
- LocalGlucoseDatabaseTest
- app.js
- AlarmSerializationSyncTest.kt
- UnifiedSensorQualitySection
- WearClinicalDesignAndSafetyTest
- GlucoseWidgetUpdater.kt
- .generateCsv
- OpenGlucoRepository
- WearLegalNoticeType
- object@L2458
- WearDashboardScreen
- WearAuthMessageListenerService
- WearGlucoseGauge
- LocalGlucoseDatabase.kt
- AlarmType
- PatientListCarScreen.kt
- mobile/ui/theme/Theme.kt
- ModelSanityTest.kt
- WearQrLoginScreen
- SensorDurationDialog
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- write_adrs.js

## God Nodes (most connected - your core abstractions)
1. `GlucoseMeasurement` - 150 edges
2. `UserPreferencesRepository` - 106 edges
3. `GlucoseUnit` - 60 edges
4. `SensorInfo` - 60 edges
5. `GlucoseAlarm` - 59 edges
6. `AlarmRepository` - 44 edges
7. `ClinicalModelsTest` - 41 edges
8. `OpenGlucoRepository` - 40 edges
9. `ConnectionItem` - 40 edges
10. `MobileDashboardScreen()` - 39 edges

## Surprising Connections (you probably didn't know these)
- `2. App Movil (`app-mobile`)` --references--> `MobileSettingsScreen()`  [INFERRED]
  AGENTS.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt
- `3. Decision Elegida` --references--> `WearBluetoothRfcommService`  [INFERRED]
  docs/adr/0003-sincronizacion-dual-bluetooth-datalayer.md → app-wear/src/main/java/com/example/opengluco/wear/service/WearBluetoothRfcommService.kt
- `2. Empaquetado y Verificacion Criptografica` --references--> `AppUpdateRepository`  [INFERRED]
  .agents/skills/opengluco-release-ota/SKILL.md → core/data/src/main/java/com/example/opengluco/core/data/AppUpdateRepository.kt
- `Data Portability CSV Contract (`HealthDataExporter`)` --references--> `HealthDataExporter`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/HealthDataExporter.kt
- `Cryptographic Contract (`KeystoreCryptoHelper`)` --references--> `KeystoreCryptoHelper`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/KeystoreCryptoHelper.kt

## Import Cycles
- None detected.

## Communities (148 total, 75 thin omitted)

### Community 0 - "InstallOutcome"
Cohesion: 0.15
Nodes (9): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+1 more)

### Community 1 - "QrScannerScreen"
Cohesion: 0.21
Nodes (7): CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90(), transferSessionToDevice()

### Community 2 - "MobileAlarmNotificationHelper"
Cohesion: 0.09
Nodes (11): MobileAlarmNotificationHelper, GlucoseMonitorForegroundService, SensorExpirationAlert, AlarmSoundType, ALERT_STANDARD, CUSTOM, DEFAULT, DISCRETE_CHIME (+3 more)

### Community 5 - "wear/MainActivity.kt"
Cohesion: 0.16
Nodes (3): MainActivity, WearAppNavigation(), WearLoginScreen()

### Community 8 - "MobileSettingsScreen"
Cohesion: 0.28
Nodes (12): AmbientClinicalWash(), DailyStatItem(), DashboardStatsCard(), MinimalStatColumn(), MobileSettingsScreen(), SettingsDivider(), SettingsGroupCard(), SettingsLegalChip() (+4 more)

### Community 10 - "GlucoseMeasurement"
Cohesion: 0.10
Nodes (3): GlucoseMeasurement, SensorInfo, ClinicalModelsTest

### Community 15 - "OpenGluco Ecosystem"
Cohesion: 0.05
Nodes (35): MobileDualFloatingOrbs(), 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854) (+27 more)

### Community 19 - "WidgetChartRenderer.kt"
Cohesion: 0.11
Nodes (4): WidgetChartRenderer, CgmCurveSmoother, CubicBezierSegment, CgmCurveSmootherTest

### Community 21 - "SensorLifecycleState"
Cohesion: 0.43
Nodes (6): DashboardSensorCard(), Active, Expired, lifecycleState(), SensorLifecycleState, WarmingUp

### Community 27 - "ConnectionItem"
Cohesion: 0.24
Nodes (11): ActiveSensorEntry, AuthTicket, BaseResponse, ConnectionItem, DeviceInfo, GraphData, LoginData, LoginRequest (+3 more)

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.19
Nodes (4): GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 30 - ".parseEpoch"
Cohesion: 0.16
Nodes (5): clinicalStatusLabel(), DashboardHeroSection(), formatChartTime(), FastDateParser, FastDateParserTest

### Community 31 - "WearDashboardViewModel"
Cohesion: 0.21
Nodes (6): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel

### Community 33 - "MobileStatDetailModal"
Cohesion: 0.24
Nodes (8): DetailListContainer(), DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "getGlucoseValueColor"
Cohesion: 0.18
Nodes (6): PatientHeaderChip(), PatientSelectorModal(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor(), getGlucoseValueColor()

### Community 37 - "QrLoginCarScreen.kt"
Cohesion: 0.13
Nodes (6): AutoMobileSyncHelper, GlucoseCarSession, onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 38 - "GlucoseTileService.kt"
Cohesion: 0.06
Nodes (12): 1. Directrices de Interfaz y Tokens Clinicos, 2. App Movil (`app-mobile`), 3. App Reloj (`app-wear`), 4. Persistencia y Datos (`core:data`), 5. Invariantes de Telemetria y Formato, 6. Mencion a Abbott Laboratories y Blindaje Legal, 7. Arquitectura y Grafo de Conocimiento (Graphify), 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda) (+4 more)

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.38
Nodes (3): getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 45 - "LegalNoticeType"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

### Community 46 - "WearApkInstaller.kt"
Cohesion: 0.07
Nodes (17): 0. Gate Previo, 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1), 2. Empaquetado y Verificacion Criptografica, 3. Git y Publicacion en GitHub Releases, 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS, OpenGluco Release Local y Wear OS OTA Runbook, Error, NeedsInstallPermission (+9 more)

### Community 47 - "DualFloatingOrbs"
Cohesion: 0.29
Nodes (5): DualFloatingOrbs(), 3. Jerarquia y Distribucion Espacial en Wear OS, A. Esferas Flotantes Superiores (`DualFloatingOrbs`), B. Grafica Sparkline + Badge de Sensor, Especificaciones de Componentes:

### Community 48 - "Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem"
Cohesion: 0.22
Nodes (6): 1. Paleta de Colores y Tokens Clinicos Oficiales, 2. Directrices de Interfaz Movil (`app-mobile`), 4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`), 5. Invariantes de Telemetria y Formateo, Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem, Superficies OLED y Lienzo Unificado

### Community 49 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 50 - "1. Reglas Innegociables del Proyecto"
Cohesion: 0.20
Nodes (9): 1. Reglas Innegociables del Proyecto, 2. Flujo de Trabajo para Contribuciones, 3. Estructura de Modulos, 4. Convenciones de Codigo, A. Prohibicion Estricta de Emojis, B. Invariante de Seguridad Clinica (MDDS), C. Tokens de Diseno y Formato, D. Mencion a Abbott Laboratories y Marcas (+1 more)

### Community 51 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 53 - ".purgeAllLocalData"
Cohesion: 0.15
Nodes (11): Architecture, Code Layout, Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Feature Inventory, Interface Contracts, Legal & Regulatory String Constants, Milestones (+3 more)

### Community 54 - "2. Test Tiers & Methodology"
Cohesion: 0.17
Nodes (11): 1. Test Architecture Overview, 2. Test Tiers & Methodology, 3. Detailed Feature-to-Test Mapping Matrix, 4. Test Execution & Verification, Global Test Command, Module-Specific Unit Test Tasks, Tier 1: Feature Coverage (>=5 Test Cases per Feature across all 18 Features), Tier 2: Boundary & Corner Cases (>=5 Test Cases per Feature) (+3 more)

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 56 - "ReportsHubScreen"
Cohesion: 0.17
Nodes (5): MetricColumn(), ReportsHubScreen(), ReportUnifiedSection(), TirCategoryRow(), HealthDataExporter

### Community 58 - "AlarmSeverity"
Cohesion: 0.12
Nodes (6): WearAlarmDismissReceiver, WearAlarmNotificationHelper, AlarmSeverity, ALERT, INFORMATIVE, URGENT

### Community 61 - "fillmaxwidth"
Cohesion: 0.15
Nodes (3): WearSensorChip(), WearSparklineChart(), object@L73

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

### Community 67 - "QrPairingPayload"
Cohesion: 0.24
Nodes (4): QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

### Community 68 - "PULL_REQUEST_TEMPLATE.md"
Cohesion: 0.40
Nodes (4): Descripcion del Cambio, Lista de Verificacion de Calidad y Cumplimiento, Modulos Modificados, Tipo de Cambio

### Community 69 - "TEST_READY.md"
Cohesion: 0.40
Nodes (4): 1. Executive Summary, 2. Test Suite Breakdown by Module, 3. Tier Coverage Matrix, 4. How to Run the Tests

### Community 70 - "WearStatDetailModal"
Cohesion: 0.22
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, StatRow(), WearStatDetailModal()

### Community 75 - "WearSettingsScreen"
Cohesion: 0.32
Nodes (7): WearLegalNoticeDialog(), WearLegalSectionBox(), WearPassiveLegalFooter(), CompactActionRow(), CompactLegalChip(), CompactSettingsRow(), WearSettingsScreen()

### Community 76 - "ClinicalErrorType"
Cohesion: 0.20
Nodes (10): DashboardClinicalErrorBanner(), AuthExpired, ClinicalErrorType, Generic, NetworkError, None, NoPatients, NoSensor (+2 more)

### Community 77 - "WearLoginViewModel.kt"
Cohesion: 0.24
Nodes (6): Error, Idle, Loading, Success, WearLoginUiState, WearLoginViewModel

### Community 78 - "GlucoseAlarm"
Cohesion: 0.25
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 79 - "WearUpdateDialog"
Cohesion: 0.20
Nodes (4): WatchOtaStatus, WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 80 - "MobileGlucoseChart"
Cohesion: 0.16
Nodes (21): EmptyNotesState(), EventCategoryTile(), eventColor(), eventIcon(), EventNoteTimelineRow(), formatDayGroupHeader(), GlucoseEventDeleteDialog(), GlucoseEventEditorDialog() (+13 more)

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.16
Nodes (16): AverageGlucoseReport, BlockMetric, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile (+8 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.24
Nodes (10): AlarmConfigSection(), AlarmCreationDialog(), AlarmGroupSection(), AlarmSoundPickerSheet(), AlarmUnifiedRow(), ClinicalRangeSummaryStrip(), TimeStepperBlock(), GlucoseUnit (+2 more)

### Community 88 - "MetricPeriod"
Cohesion: 0.40
Nodes (5): MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

### Community 90 - "Sistema de Diseno: OpenGluco (Minimalista Clinico)"
Cohesion: 0.20
Nodes (9): 1. Filosofia y Estilo Visual, 2. Paleta de Colores Oficial, 4. Interactividad y Feedback Haptico, 5. Mapeo de Codigo Jetpack Compose, 6. Mencion a Abbott Laboratories y Marcas Registradas, Estados Clinicos de Glucosa, Fondos y Superficies OLED, Sistema de Diseno: OpenGluco (Minimalista Clinico) (+1 more)

### Community 91 - "[ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer"
Cohesion: 0.40
Nodes (4): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 93 - "4.2 Invariantes de Seguridad Implementadas en OpenGluco:"
Cohesion: 0.32
Nodes (4): AutoClinicalSafetyTest, 4.1 Análisis bajo la Guía MDCG 2019-11 (Regla 11 del Anexo VIII MDR), 4.2 Invariantes de Seguridad Implementadas en OpenGluco:, 4. Clasificación Regulatoria de Dispositivos Médicos (MDR UE 2017/745 y FDA MDDS)

### Community 95 - "[ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido"
Cohesion: 0.20
Nodes (9): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), 6. Reglas de Validacion y Cumplimiento (Enforcement), [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido, Consecuencias Negativas / Riesgos Asumidos: (+1 more)

### Community 96 - "DashboardTimeframe"
Cohesion: 0.29
Nodes (6): DashboardTimeframe, H1, H12, H2, H24, H6

### Community 97 - "WindowHeightClass"
Cohesion: 0.50
Nodes (4): WindowHeightClass, COMPACT, EXPANDED, MEDIUM

### Community 99 - "mobile/MainActivity.kt"
Cohesion: 0.17
Nodes (3): MainActivity, MobileAppNavigation(), MobileLoginScreen()

### Community 100 - "dispatchers"
Cohesion: 0.15
Nodes (3): BootReceiver, MobileWearableMessageListenerService, MobilePairingHelper

### Community 101 - "TirCategory"
Cohesion: 0.22
Nodes (8): TimeInRangeReport, TirBucket, TirCategory, HIGH, IN_RANGE, LOW, VERY_HIGH, VERY_LOW

### Community 104 - "AppUpdateRepository"
Cohesion: 0.15
Nodes (4): Guardrails Obligatorios, Protocolo de Publicacion y Actualizaciones OTA (Bajo Demanda), AppUpdateRepository, AppReleaseInfo

### Community 106 - "QrAuthHelper.kt"
Cohesion: 0.13
Nodes (4): E2ETier3CrossFeatureCombinationsTest, QrDeviceType, ANDROID_AUTO, WEAR_OS

### Community 108 - "WindowWidthClass"
Cohesion: 0.50
Nodes (4): WindowWidthClass, COMPACT, EXPANDED, MEDIUM

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 115 - "GlucoseWidgetUpdater.kt"
Cohesion: 0.09
Nodes (4): GlucoseCarAppService, GlucoseChartWidgetProvider, GlucoseCompactWidgetProvider, GlucoseWidgetUpdater

### Community 117 - "OpenGlucoRepository"
Cohesion: 0.11
Nodes (11): AuthExpiredException, NetworkException, OpenGlucoRegion, AP, DE, EU, FR, JP (+3 more)

### Community 118 - "WearLegalNoticeType"
Cohesion: 0.33
Nodes (6): WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS

### Community 120 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 126 - "AlarmType"
Cohesion: 0.11
Nodes (15): AlarmSerializationSyncTest, AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30 (+7 more)

### Community 140 - "SensorDurationDialog"
Cohesion: 0.83
Nodes (3): DurationOption, DurationOptionRow(), SensorDurationDialog()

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
- **248 isolated node(s):** `H24`, `H12`, `H6`, `H2`, `H1` (+243 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 530 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **75 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `UserPreferencesRepository`, `ModelSanityTest.kt`, `WearBluetoothRfcommService.kt`, `MobileSettingsScreen`, `ClinicalReportsCalculatorTest`, `GlucoseMonitorForegroundService.kt`, `OpenGluco Ecosystem`, `WearDashboardScreen.kt`, `EmpiricalStressChallengeTest`, `E2ETier2BoundaryCornerCasesTest.kt`, `WidgetChartRenderer.kt`, `ClinicalReportsCalculator`, `UserPreferencesRepository.kt`, `QrAuthHelper`, `OpenGlucoRepository.kt`, `ConnectionItem`, `GlucoseDashboardCarScreen.kt`, `.parseEpoch`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `DualFloatingOrbs`, `E2ETier4RealWorldScenariosTest.kt`, `.purgeAllLocalData`, `ReportsHubScreen`, `E2ETier1FeatureCoverageTest`, `UserSettings`, `fillmaxwidth`, `MobileGlucoseChart`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `ClinicalSparklineWithSensor`, `WearBluetoothSecurityTest`, `TirCategory`, `EmpiricalStressChallengeTest.kt`, `QrAuthHelper.kt`, `LocalGlucoseDatabaseTest`, `AlarmSerializationSyncTest.kt`, `UnifiedSensorQualitySection`, `GlucoseWidgetUpdater.kt`, `.generateCsv`, `OpenGlucoRepository`, `object@L2458`, `WearDashboardScreen`, `.getHistoricalReadingsList`, `WearGlucoseGauge`, `LocalGlucoseDatabase.kt`?**
  _High betweenness centrality (0.191) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `MobileAlarmNotificationHelper`, `WearQrLoginScreen`, `wear/MainActivity.kt`, `WearBluetoothRfcommService.kt`, `AlarmConfigSection.kt`, `GlucoseMonitorForegroundService.kt`, `WearDashboardScreen.kt`, `UserPreferencesRepository.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `GlucoseTileService.kt`, `Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem`, `.purgeAllLocalData`, `ReportsHubScreen`, `AlarmSeverity`, `MobileDashboardScreen`, `UserSettings`, `WearSettingsScreen`, `WearLoginViewModel.kt`, `MobileGlucoseChart`, `MobileDashboardScreen.kt`, `GlucoseUnit`, `GlucoseAlarmWorker.kt`, `.decrypt`, `mobile/MainActivity.kt`, `dispatchers`, `OpenGlucoProvider.kt`, `GlucoseWidgetUpdater.kt`, `.getHistoricalReadingsList`, `LocalGlucoseDatabase.kt`?**
  _High betweenness centrality (0.174) - this node is a cross-community bridge._
- **Why does `GlucoseAlarm` connect `GlucoseAlarm` to `MobileAlarmNotificationHelper`, `AlarmType`, `MobileSettingsScreen`, `AlarmConfigSection.kt`, `AlarmRepository`, `MobileAlarmSyncHelper.kt`, `OpenGluco Ecosystem`, `WearDashboardScreen.kt`, `MobileDashboardScreen.kt`, `MobileGlucoseChart`, `AlarmSerializationSyncTest.kt`, `GlucoseUnit`, `UserPreferencesRepository.kt`, `AlarmSeverity`, `.parseEpoch`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Are the 23 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testSubsampleOneOfThree_eliminatesMicroOscillationSpikes()` and `.testSubsampleOneOfThree_preservesExactLiveMeasurementAtTheTip()`) actually correct?**
  _`GlucoseMeasurement` has 23 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 16 inferred relationships involving `SensorInfo` (e.g. with `4. Persistencia y Datos (`core:data`)` and `2. Directrices de Interfaz Movil (`app-mobile`)`) actually correct?**
  _`SensorInfo` has 16 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H6` to the rest of the system?**
  _248 weakly-connected nodes found - possible documentation gaps or missing edges._