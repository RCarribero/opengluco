# Graph Report - opengluco  (2026-12-29)

## Corpus Check
- 161 files · ~144,153 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 37 file(s) not represented in the graph (top: .xml 26, .bat 4, (none) 3)

## Summary
- 2061 nodes · 5735 edges · 154 communities (73 shown, 81 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.89)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2ec05d56`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppUpdateInstaller.kt
- MobileAppNavigation
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- ClinicalReportsCalculatorTest
- wear/MainActivity.kt
- MobileDualFloatingOrbs
- WearBluetoothRfcommService.kt
- MobileDashboardScreen
- .decryptAesGcm
- SensorInfo
- OpenGlucoRepository.kt
- AlarmRepository
- GlucoseMonitorForegroundService.kt
- ResponsiveLayout.kt
- OpenGluco Ecosystem
- EmpiricalStressChallengeTest
- E2ETier2BoundaryCornerCasesTest.kt
- WearDashboardScreen.kt
- MobileLegalComplianceTest
- ConnectionItem
- GlucoseComplicationService.kt
- UserPreferencesRepository.kt
- QrAuthHelper.kt
- QrPairingPayload
- Test
- OpenGlucoInterceptor
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- SensorLifecycleState
- WearDashboardViewModel
- MobileStatDetailModal
- LocalGlucoseDatabase
- getGlucoseValueColor
- QrLoginCarScreen.kt
- GlucoseTileService.kt
- getClinicalStatusColor
- LegalNoticeType
- WearApkInstaller
- DualFloatingOrbs
- Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- GlucoseMeasurement
- .purgeAllLocalData
- 2. Test Tiers & Methodology
- BRIEFING.md
- ConfigurationDiagnosticsDialog.kt
- E2ETier1FeatureCoverageTest
- AlarmSeverity
- Reglas de Proyecto: OpenGluco Ecosystem
- UserSettings
- ClinicalReportsCalculator
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- GlucoseEventMarker
- wearable
- PULL_REQUEST_TEMPLATE.md
- TEST_READY.md
- WearStatDetailModal
- no_emojis.md
- PROMPT PARA RETOMAR EL PROYECTO CON AGENTES (ANTIGRAVITY / TEAMWORK)
- rules/graphify.md
- workflows/graphify.md
- WearSettingsScreen
- AlarmSerializationSyncTest
- WearDashboardViewModel.kt
- GlucoseAlarm
- WearApkUpdateSender.kt
- WearBluetoothSecurityTest
- MobileDashboardScreen.kt
- ClinicalReportsCalculator.kt
- GlucoseUnit
- GlucoseAlarmWorker.kt
- MetricPeriod
- fillmaxwidth
- Sistema de Diseno: OpenGluco (Minimalista Clinico)
- .decrypt
- 4.2 Invariantes de Seguridad Implementadas en OpenGluco:
- MobileLoginScreen.kt
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- MobileGlucoseChart
- LocalGlucoseDatabase.kt
- Test
- first
- Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem
- file
- dispatchers
- AppUpdateRepository
- EmpiricalStressChallengeTest.kt
- WearUpdatePromptActivity
- AutoTtsAlertManager
- AlarmSoundType
- LocalGlucoseDatabaseTest
- app.js
- AlarmSerializationSyncTest.kt
- UnifiedSensorQualitySection
- WearClinicalDesignAndSafetyTest
- GlucoseWidgetUpdater.kt
- .generateCsv
- OpenGlucoRepository
- WearApkInstaller.kt
- WearDashboardScreen
- WearAuthMessageListenerService.kt
- WearGlucoseGauge
- E2ETier4RealWorldScenariosTest.kt
- QrAuthHelper
- PatientListCarScreen.kt
- build
- .parseEpoch
- WearApkInstallResultReceiver.kt
- SensorDurationDialog
- OpenGlucoRegion
- coroutinescope
- MobileAlarmSyncHelper.kt
- WearUpdatePromptScreen
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- TirCategory
- ClinicalSparklineWithSensor
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- write_adrs.js

## God Nodes (most connected - your core abstractions)
1. `GlucoseMeasurement` - 155 edges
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

## Communities (154 total, 81 thin omitted)

### Community 0 - "AppUpdateInstaller.kt"
Cohesion: 0.13
Nodes (9): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+1 more)

### Community 1 - "MobileAppNavigation"
Cohesion: 0.17
Nodes (8): MobileAppNavigation(), CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90(), transferSessionToDevice()

### Community 2 - "MobileAlarmNotificationHelper"
Cohesion: 0.09
Nodes (4): MainActivity, AlarmDismissReceiver, MobileAlarmNotificationHelper, SensorExpirationAlert

### Community 5 - "wear/MainActivity.kt"
Cohesion: 0.14
Nodes (4): MainActivity, WearAppNavigation(), WearLoginScreen(), LibreWearTheme()

### Community 6 - "MobileDualFloatingOrbs"
Cohesion: 0.29
Nodes (5): MobileDualFloatingOrbs(), 1. App Movil (`app-mobile`), 2. App Reloj (`app-wear`), 3. App Coche (`app-auto`), Caracteristicas Principales

### Community 7 - "WearBluetoothRfcommService.kt"
Cohesion: 0.11
Nodes (5): WearBluetoothRfcommService, 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 8 - "MobileDashboardScreen"
Cohesion: 0.20
Nodes (15): AmbientClinicalWash(), DailyStatItem(), DashboardClinicalErrorBanner(), DashboardStatsCard(), MinimalStatColumn(), MobileDashboardScreen(), MobileSettingsScreen(), SettingsDivider() (+7 more)

### Community 10 - "SensorInfo"
Cohesion: 0.09
Nodes (3): 4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`), SensorInfo, ClinicalModelsTest

### Community 14 - "ResponsiveLayout.kt"
Cohesion: 0.17
Nodes (10): rememberResponsiveDimensions(), ResponsiveDimensions, WindowHeightClass, COMPACT, EXPANDED, MEDIUM, WindowWidthClass, COMPACT (+2 more)

### Community 15 - "OpenGluco Ecosystem"
Cohesion: 0.12
Nodes (17): 1. Exencion de Dispositivo Medico (MDR UE 2017/745 y FDA MDDS 21 CFR 880.6310), 2. Aviso de Marcas y No Afiliacion, 3. Dossier de Conformidad Legal y Respaldo Normativo, Comandos Principales, Criptografia Hardware-Backed (AES-256-GCM), Descargos Legales y Regulatorios, Licencia, Modulos del Ecosistema (+9 more)

### Community 21 - "ConnectionItem"
Cohesion: 0.24
Nodes (11): ActiveSensorEntry, AuthTicket, BaseResponse, ConnectionItem, DeviceInfo, GraphData, LoginData, LoginRequest (+3 more)

### Community 25 - "QrPairingPayload"
Cohesion: 0.24
Nodes (7): QrDeviceType, ANDROID_AUTO, WEAR_OS, QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.19
Nodes (4): GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 30 - "SensorLifecycleState"
Cohesion: 0.15
Nodes (15): DashboardSensorCard(), Active, AuthExpired, ClinicalErrorType, Expired, Generic, lifecycleState(), NetworkError (+7 more)

### Community 31 - "WearDashboardViewModel"
Cohesion: 0.25
Nodes (6): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel

### Community 33 - "MobileStatDetailModal"
Cohesion: 0.24
Nodes (8): DetailListContainer(), DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "getGlucoseValueColor"
Cohesion: 0.20
Nodes (6): PatientHeaderChip(), PatientSelectorModal(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor(), getGlucoseValueColor()

### Community 37 - "QrLoginCarScreen.kt"
Cohesion: 0.24
Nodes (4): onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.38
Nodes (3): getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 45 - "LegalNoticeType"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

### Community 47 - "DualFloatingOrbs"
Cohesion: 0.29
Nodes (5): DualFloatingOrbs(), 3. Jerarquia y Distribucion Espacial en Wear OS, A. Esferas Flotantes Superiores (`DualFloatingOrbs`), B. Grafica Sparkline + Badge de Sensor, Especificaciones de Componentes:

### Community 48 - "Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem"
Cohesion: 0.33
Nodes (5): 1. Paleta de Colores y Tokens Clinicos Oficiales, 2. Directrices de Interfaz Movil (`app-mobile`), 5. Invariantes de Telemetria y Formateo, Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem, Superficies OLED y Lienzo Unificado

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
Cohesion: 0.14
Nodes (4): CgmCurveSmoother, CubicBezierSegment, GlucoseMeasurement, CgmCurveSmootherTest

### Community 53 - ".purgeAllLocalData"
Cohesion: 0.15
Nodes (11): Architecture, Code Layout, Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Feature Inventory, Interface Contracts, Legal & Regulatory String Constants, Milestones (+3 more)

### Community 54 - "2. Test Tiers & Methodology"
Cohesion: 0.17
Nodes (11): 1. Test Architecture Overview, 2. Test Tiers & Methodology, 3. Detailed Feature-to-Test Mapping Matrix, 4. Test Execution & Verification, Global Test Command, Module-Specific Unit Test Tasks, Tier 1: Feature Coverage (>=5 Test Cases per Feature across all 18 Features), Tier 2: Boundary & Corner Cases (>=5 Test Cases per Feature) (+3 more)

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 58 - "AlarmSeverity"
Cohesion: 0.18
Nodes (5): WearAlarmNotificationHelper, AlarmSeverity, ALERT, INFORMATIVE, URGENT

### Community 59 - "Reglas de Proyecto: OpenGluco Ecosystem"
Cohesion: 0.22
Nodes (8): 1. Directrices de Interfaz y Tokens Clinicos, 2. App Movil (`app-mobile`), 4. Persistencia y Datos (`core:data`), 5. Invariantes de Telemetria y Formato, 6. Mencion a Abbott Laboratories y Blindaje Legal, 7. Arquitectura y Grafo de Conocimiento (Graphify), 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda), Reglas de Proyecto: OpenGluco Ecosystem

### Community 61 - "ClinicalReportsCalculator"
Cohesion: 0.19
Nodes (6): MetricColumn(), ReportsHubScreen(), ReportUnifiedSection(), TirCategoryRow(), ClinicalReportsCalculator, HealthDataExporter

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
Cohesion: 0.16
Nodes (18): EmptyNotesState(), EventCategoryTile(), eventColor(), eventIcon(), EventNoteTimelineRow(), formatDayGroupHeader(), GlucoseEventDeleteDialog(), GlucoseEventEditorDialog() (+10 more)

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
Cohesion: 0.18
Nodes (13): WearLegalNoticeDialog(), WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, WearLegalSectionBox() (+5 more)

### Community 77 - "WearDashboardViewModel.kt"
Cohesion: 0.14
Nodes (6): Error, Idle, Loading, Success, WearLoginUiState, WearLoginViewModel

### Community 78 - "GlucoseAlarm"
Cohesion: 0.25
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 79 - "WearApkUpdateSender.kt"
Cohesion: 0.15
Nodes (4): WatchOtaStatus, WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.14
Nodes (17): AverageGlucoseReport, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile, LowGlucoseEvent (+9 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.19
Nodes (12): AlarmConfigSection(), AlarmCreationDialog(), AlarmGroupSection(), AlarmSoundPickerSheet(), AlarmUnifiedRow(), ClinicalRangeSummaryStrip(), copyCustomAudioToInternalStorage(), getFileNameFromUri() (+4 more)

### Community 87 - "GlucoseAlarmWorker.kt"
Cohesion: 0.19
Nodes (3): GlucoseAlarmWorker, WearGlucoseSyncWorker, withCustomDuration()

### Community 88 - "MetricPeriod"
Cohesion: 0.40
Nodes (5): MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

### Community 89 - "fillmaxwidth"
Cohesion: 0.15
Nodes (3): WearSensorChip(), WearSparklineChart(), object@L73

### Community 90 - "Sistema de Diseno: OpenGluco (Minimalista Clinico)"
Cohesion: 0.20
Nodes (9): 1. Filosofia y Estilo Visual, 2. Paleta de Colores Oficial, 4. Interactividad y Feedback Haptico, 5. Mapeo de Codigo Jetpack Compose, 6. Mencion a Abbott Laboratories y Marcas Registradas, Estados Clinicos de Glucosa, Fondos y Superficies OLED, Sistema de Diseno: OpenGluco (Minimalista Clinico) (+1 more)

### Community 93 - "4.2 Invariantes de Seguridad Implementadas en OpenGluco:"
Cohesion: 0.32
Nodes (4): AutoClinicalSafetyTest, 4.1 Análisis bajo la Guía MDCG 2019-11 (Regla 11 del Anexo VIII MDR), 4.2 Invariantes de Seguridad Implementadas en OpenGluco:, 4. Clasificación Regulatoria de Dispositivos Médicos (MDR UE 2017/745 y FDA MDDS)

### Community 95 - "[ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido"
Cohesion: 0.20
Nodes (9): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), 6. Reglas de Validacion y Cumplimiento (Enforcement), [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido, Consecuencias Negativas / Riesgos Asumidos: (+1 more)

### Community 96 - "MobileGlucoseChart"
Cohesion: 0.12
Nodes (14): GlucoseEventNotesMenuButton(), clinicalStatusLabel(), DashboardChartCard(), DashboardHeroSection(), DashboardTimeframe, H1, H12, H2 (+6 more)

### Community 100 - "first"
Cohesion: 0.18
Nodes (3): AutoMobileSyncHelper, GlucoseCarSession, MobileWearableMessageListenerService

### Community 101 - "Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem"
Cohesion: 0.13
Nodes (13): 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854), 3.4 Derecho a la Portabilidad y Exención Doméstica (RGPD) (+5 more)

### Community 104 - "AppUpdateRepository"
Cohesion: 0.15
Nodes (4): Guardrails Obligatorios, Protocolo de Publicacion y Actualizaciones OTA (Bajo Demanda), AppUpdateRepository, AppReleaseInfo

### Community 106 - "WearUpdatePromptActivity"
Cohesion: 0.18
Nodes (7): 0. Gate Previo, 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1), 2. Empaquetado y Verificacion Criptografica, 3. Git y Publicacion en GitHub Releases, 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS, OpenGluco Release Local y Wear OS OTA Runbook, WearUpdatePromptActivity

### Community 109 - "AlarmSoundType"
Cohesion: 0.09
Nodes (22): AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30, MIN_4 (+14 more)

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 112 - "AlarmSerializationSyncTest.kt"
Cohesion: 0.14
Nodes (3): GlucoseDashboardLegalTest, AppUpdateRepositoryTest, ModelSanityTest

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 115 - "GlucoseWidgetUpdater.kt"
Cohesion: 0.06
Nodes (5): GlucoseCarAppService, GlucoseChartWidgetProvider, GlucoseCompactWidgetProvider, GlucoseWidgetUpdater, WidgetChartRenderer

### Community 117 - "OpenGlucoRepository"
Cohesion: 0.20
Nodes (3): AuthExpiredException, NetworkException, OpenGlucoRepository

### Community 118 - "WearApkInstaller.kt"
Cohesion: 0.16
Nodes (7): Error, NeedsInstallPermission, Ready, SessionCommitted, WearInstallOutcome, WearOtaMetadata, WearReceiveResult

### Community 120 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 140 - "SensorDurationDialog"
Cohesion: 0.83
Nodes (3): DurationOption, DurationOptionRow(), SensorDurationDialog()

### Community 144 - "OpenGlucoRegion"
Cohesion: 0.25
Nodes (7): OpenGlucoRegion, AP, DE, EU, FR, JP, US

### Community 148 - "OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema"
Cohesion: 0.40
Nodes (4): Archivos, Novedades Principales, OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema, Visualización

### Community 149 - "TirCategory"
Cohesion: 0.33
Nodes (6): TirCategory, HIGH, IN_RANGE, LOW, VERY_HIGH, VERY_LOW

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
- **248 isolated node(s):** `H24`, `H12`, `H8`, `H6`, `H2` (+243 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 530 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **81 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `UserPreferencesRepository`, `ClinicalReportsCalculatorTest`, `MobileDualFloatingOrbs`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `OpenGlucoRepository.kt`, `GlucoseMonitorForegroundService.kt`, `AlarmConfigSection.kt`, `EmpiricalStressChallengeTest`, `E2ETier2BoundaryCornerCasesTest.kt`, `WearDashboardScreen.kt`, `ConnectionItem`, `ClinicalSparklineWithSensor`, `UserPreferencesRepository.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `DualFloatingOrbs`, `.purgeAllLocalData`, `E2ETier1FeatureCoverageTest`, `UserSettings`, `ClinicalReportsCalculator`, `WearDashboardViewModel.kt`, `WearBluetoothSecurityTest`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `fillmaxwidth`, `MobileGlucoseChart`, `LocalGlucoseDatabase.kt`, `first`, `EmpiricalStressChallengeTest.kt`, `LocalGlucoseDatabaseTest`, `AlarmSerializationSyncTest.kt`, `UnifiedSensorQualitySection`, `GlucoseWidgetUpdater.kt`, `.generateCsv`, `OpenGlucoRepository`, `WearDashboardScreen`, `.getHistoricalReadingsList`, `WearGlucoseGauge`, `E2ETier4RealWorldScenariosTest.kt`?**
  _High betweenness centrality (0.225) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `MobileAppNavigation`, `MobileAlarmNotificationHelper`, `wear/MainActivity.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `GlucoseMonitorForegroundService.kt`, `AlarmConfigSection.kt`, `coroutinescope`, `WearDashboardScreen.kt`, `GlucoseComplicationService.kt`, `UserPreferencesRepository.kt`, `QrAuthHelper.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `GlucoseTileService.kt`, `.purgeAllLocalData`, `Reglas de Proyecto: OpenGluco Ecosystem`, `UserSettings`, `ClinicalReportsCalculator`, `GlucoseEventMarker`, `WearSettingsScreen`, `WearDashboardViewModel.kt`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `GlucoseUnit`, `GlucoseAlarmWorker.kt`, `WearQrLoginScreen.kt`, `.decrypt`, `MobileLoginScreen.kt`, `LocalGlucoseDatabase.kt`, `QrScannerScreen.kt`, `first`, `dispatchers`, `EmpiricalStressChallengeTest.kt`, `GlucoseWidgetUpdater.kt`, `.getHistoricalReadingsList`, `WearAuthMessageListenerService.kt`?**
  _High betweenness centrality (0.146) - this node is a cross-community bridge._
- **Why does `GlucoseUnit` connect `GlucoseUnit` to `MobileDualFloatingOrbs`, `MobileDashboardScreen`, `AlarmConfigSection.kt`, `E2ETier2BoundaryCornerCasesTest.kt`, `WearDashboardScreen.kt`, `GlucoseComplicationService.kt`, `ClinicalSparklineWithSensor`, `UserPreferencesRepository.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `MobileStatDetailModal`, `getGlucoseValueColor`, `GlucoseTileService.kt`, `DualFloatingOrbs`, `ConfigurationDiagnosticsDialog.kt`, `E2ETier1FeatureCoverageTest`, `UserSettings`, `ClinicalReportsCalculator`, `WearStatDetailModal`, `WearDashboardViewModel.kt`, `MobileDashboardScreen.kt`, `MobileGlucoseChart`, `first`, `EmpiricalStressChallengeTest.kt`, `GlucoseWidgetUpdater.kt`, `.generateCsv`, `WearDashboardScreen`, `WearGlucoseGauge`, `E2ETier4RealWorldScenariosTest.kt`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Are the 27 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testAggregateByTimeWindow_averagesCustomThreeMinuteClockBuckets()` and `.testAggregateByTimeWindow_deduplicatesAndHandlesTwoPointsInSameSlot()`) actually correct?**
  _`GlucoseMeasurement` has 27 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 16 inferred relationships involving `SensorInfo` (e.g. with `4. Persistencia y Datos (`core:data`)` and `2. Directrices de Interfaz Movil (`app-mobile`)`) actually correct?**
  _`SensorInfo` has 16 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H8` to the rest of the system?**
  _248 weakly-connected nodes found - possible documentation gaps or missing edges._