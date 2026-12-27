# Graph Report - opengluco  (2026-12-27)

## Corpus Check
- 160 files · ~136,226 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 37 file(s) not represented in the graph (top: .xml 26, .bat 4, (none) 3)

## Summary
- 2009 nodes · 5488 edges · 133 communities (71 shown, 62 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 97 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e070a12b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppUpdateInstaller.kt
- GlucoseCarAppService.kt
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- wear/MainActivity.kt
- ConfigurationDiagnosticsDialog.kt
- WearBluetoothRfcommService.kt
- MobileDashboardScreen
- ClinicalReportsCalculatorTest
- GlucoseMeasurement
- AlarmRepository
- GlucoseMonitorForegroundService.kt
- Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem
- OpenGluco Ecosystem
- WearDashboardScreen.kt
- EmpiricalStressChallengeTest
- E2ETier2BoundaryCornerCasesTest.kt
- GlucoseEventMarker
- MobileLegalComplianceTest
- WearAuthMessageListenerService.kt
- ClinicalReportsCalculator
- Dp
- QrAuthHelper
- OpenGlucoRepository.kt
- Test
- ConnectionItem
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- .parseEpoch
- WearDashboardViewModel
- AlarmConfigSection.kt
- DetailModalType
- LocalGlucoseDatabase
- mobile/ui/theme/Color.kt
- QrLoginCarScreen.kt
- UserSettings
- getClinicalStatusColor
- LegalNoticeType
- WearApkInstaller
- WearApkUpdateSender.kt
- GlucoseTileService.kt
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- .decryptAesGcm
- PROJECT.md
- 2. Test Tiers & Methodology
- BRIEFING.md
- ReportsHubScreen
- E2ETier1FeatureCoverageTest
- AlarmSeverity
- Procedimiento Paso a Paso:
- .calculateAvailableDays
- AppUpdateRepository
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- OpenGlucoInterceptorTest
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
- AlarmCooldown
- GlucoseAlarm
- KeystoreCryptoHelper
- SensorLifecycleState
- ClinicalReportsCalculator.kt
- GlucoseUnit
- GlucoseAlarmWorker.kt
- MetricPeriod
- Reglas de Proyecto: OpenGluco Ecosystem
- DualFloatingOrbs
- AlarmSerializationSyncTest
- .decrypt
- file
- OpenGlucoRepository
- OpenGlucoInterceptor
- MobileGlucoseChart
- .updateAllWidgets
- WearBluetoothSecurityTest
- UserPreferencesRepository.kt
- AutoManifestAndSecurityTest.kt
- .testCombination_qrSync_encryption_csvExport
- AutoTtsAlertManager
- WearApkInstaller.kt
- AlarmDismissReceiver.kt
- LocalGlucoseDatabaseTest
- app.js
- json
- UnifiedSensorQualitySection
- WearClinicalDesignAndSafetyTest
- Test
- .generateCsv
- QrScannerScreen
- WearLegalNoticeType
- SensorDurationDialog
- WearDashboardScreen
- WindowHeightClass
- WindowWidthClass
- ClinicalSparklineWithSensor
- ModelSanityTest.kt
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- mobile/ui/theme/Theme.kt
- write_adrs.js

## God Nodes (most connected - your core abstractions)
1. `GlucoseMeasurement` - 150 edges
2. `UserPreferencesRepository` - 99 edges
3. `GlucoseAlarm` - 59 edges
4. `GlucoseUnit` - 56 edges
5. `SensorInfo` - 55 edges
6. `AlarmRepository` - 44 edges
7. `OpenGlucoRepository` - 40 edges
8. `ConnectionItem` - 40 edges
9. `ClinicalModelsTest` - 40 edges
10. `MobileDashboardScreen()` - 39 edges

## Surprising Connections (you probably didn't know these)
- `2. App Movil (`app-mobile`)` --references--> `MobileSettingsScreen()`  [INFERRED]
  AGENTS.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt
- `1. App Movil (`app-mobile`)` --references--> `MobileDualFloatingOrbs()`  [INFERRED]
  README.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/components/MobileDualFloatingOrbs.kt
- `Data Portability CSV Contract (`HealthDataExporter`)` --references--> `HealthDataExporter`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/HealthDataExporter.kt
- `Cryptographic Contract (`KeystoreCryptoHelper`)` --references--> `KeystoreCryptoHelper`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/KeystoreCryptoHelper.kt
- `4. Persistencia y Datos (`core:data`)` --references--> `UserPreferencesRepository`  [INFERRED]
  AGENTS.md → core/data/src/main/java/com/example/opengluco/core/data/UserPreferencesRepository.kt

## Import Cycles
- None detected.

## Communities (133 total, 62 thin omitted)

### Community 0 - "AppUpdateInstaller.kt"
Cohesion: 0.13
Nodes (9): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+1 more)

### Community 3 - "UserPreferencesRepository"
Cohesion: 0.08
Nodes (6): PreferencesKeys, UserPreferencesRepository, Feature Inventory, 1. Arquitectura de Seguridad y Privacidad, 2. Reporte Responsable de Vulnerabilidades, Politica de Seguridad: OpenGluco Ecosystem

### Community 5 - "wear/MainActivity.kt"
Cohesion: 0.18
Nodes (3): MainActivity, WearAppNavigation(), WearLoginScreen()

### Community 7 - "WearBluetoothRfcommService.kt"
Cohesion: 0.11
Nodes (5): WearBluetoothRfcommService, 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 8 - "MobileDashboardScreen"
Cohesion: 0.25
Nodes (14): AmbientClinicalWash(), DailyStatItem(), DashboardSensorCard(), DashboardStatsCard(), MinimalStatColumn(), MobileDashboardScreen(), MobileSettingsScreen(), SettingsDivider() (+6 more)

### Community 10 - "GlucoseMeasurement"
Cohesion: 0.09
Nodes (3): GlucoseMeasurement, SensorInfo, ClinicalModelsTest

### Community 14 - "Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem"
Cohesion: 0.13
Nodes (13): 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854), 3.4 Derecho a la Portabilidad y Exención Doméstica (RGPD) (+5 more)

### Community 15 - "OpenGluco Ecosystem"
Cohesion: 0.10
Nodes (21): 1. App Movil (`app-mobile`), 1. Exencion de Dispositivo Medico (MDR UE 2017/745 y FDA MDDS 21 CFR 880.6310), 2. App Reloj (`app-wear`), 2. Aviso de Marcas y No Afiliacion, 3. App Coche (`app-auto`), 3. Dossier de Conformidad Legal y Respaldo Normativo, Caracteristicas Principales, Comandos Principales (+13 more)

### Community 19 - "GlucoseEventMarker"
Cohesion: 0.20
Nodes (13): DialogHeader(), EmptyNotesState(), eventColor(), eventIcon(), EventNoteCard(), GlucoseEventEditorDialog(), GlucoseEventListDialog(), GlucoseEventMarker (+5 more)

### Community 21 - "WearAuthMessageListenerService.kt"
Cohesion: 0.14
Nodes (4): WearAlarmNotificationHelper, WearAuthMessageListenerService, WearGlucoseSyncWorker, withCustomDuration()

### Community 23 - "Dp"
Cohesion: 0.11
Nodes (5): rememberResponsiveDimensions(), ResponsiveDimensions, WearSensorChip(), WearSparklineChart(), object@L73

### Community 24 - "QrAuthHelper"
Cohesion: 0.19
Nodes (3): ClinicalProgressSpinner(), WearQrLoginScreen(), QrAuthHelper

### Community 27 - "ConnectionItem"
Cohesion: 0.24
Nodes (11): ActiveSensorEntry, AuthTicket, BaseResponse, ConnectionItem, DeviceInfo, GraphData, LoginData, LoginRequest (+3 more)

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.13
Nodes (6): AutoMobileSyncHelper, GlucoseCarSession, GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 31 - "WearDashboardViewModel"
Cohesion: 0.21
Nodes (6): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel

### Community 33 - "DetailModalType"
Cohesion: 0.25
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 34 - "LocalGlucoseDatabase"
Cohesion: 0.07
Nodes (3): OpenGlucoProvider, LocalGlucoseDatabase, PeriodSummary

### Community 35 - "mobile/ui/theme/Color.kt"
Cohesion: 0.15
Nodes (7): MobileDualFloatingOrbs(), PatientHeaderChip(), PatientSelectorModal(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor(), getGlucoseValueColor()

### Community 37 - "QrLoginCarScreen.kt"
Cohesion: 0.11
Nodes (5): PatientListCarScreen, onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 38 - "UserSettings"
Cohesion: 0.18
Nodes (3): 3. App Reloj (`app-wear`), GlucoseComplicationService, UserSettings

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.27
Nodes (4): WearGlucoseGauge(), getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 45 - "LegalNoticeType"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

### Community 46 - "WearApkInstaller"
Cohesion: 0.10
Nodes (11): Error, NeedsInstallPermission, Ready, SessionCommitted, WearApkInstaller, WearInstallOutcome, WearOtaMetadata, WearReceiveResult (+3 more)

### Community 47 - "WearApkUpdateSender.kt"
Cohesion: 0.16
Nodes (3): WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 48 - "GlucoseTileService.kt"
Cohesion: 0.10
Nodes (7): 1. Paleta de Colores y Tokens Clinicos Oficiales, 2. Directrices de Interfaz Movil (`app-mobile`), 3. Directrices Wear OS (`app-wear`), 4. Persistencia y Telemetria Historica (`core:data` & `core:model`), 5. Invariantes de Telemetria y Formateo, Superficies OLED, GlucoseTileService

### Community 49 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 50 - "1. Reglas Innegociables del Proyecto"
Cohesion: 0.20
Nodes (9): 1. Reglas Innegociables del Proyecto, 2. Flujo de Trabajo para Contribuciones, 3. Estructura de Modulos, 4. Convenciones de Codigo, A. Prohibicion Estricta de Emojis, B. Invariante de Seguridad Clinica (MDDS), C. Tokens de Diseno y Formato, D. Mencion a Abbott Laboratories y Marcas (+1 more)

### Community 51 - "Acceptance Criteria"
Cohesion: 0.20
Nodes (9): Acceptance Criteria, Initial Request — 2026-08-27T10:10:46Z, Paridad de Interfaces y Configuración Legal, Privacidad y Control de Datos, R1. Paridad de Configuración Legal y Avisos Normativos en Todas las Vistas, R2. Privacidad y Gestión de Datos de Salud (RGPD Art. 9, 17 y 20), R3. Invariantes de Interfaz y Sistema de Diseño Clínico, Requirements (+1 more)

### Community 53 - "PROJECT.md"
Cohesion: 0.29
Nodes (6): Code Layout, Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Interface Contracts, Legal & Regulatory String Constants, Milestones

### Community 54 - "2. Test Tiers & Methodology"
Cohesion: 0.17
Nodes (11): 1. Test Architecture Overview, 2. Test Tiers & Methodology, 3. Detailed Feature-to-Test Mapping Matrix, 4. Test Execution & Verification, Global Test Command, Module-Specific Unit Test Tasks, Tier 1: Feature Coverage (>=5 Test Cases per Feature across all 18 Features), Tier 2: Boundary & Corner Cases (>=5 Test Cases per Feature) (+3 more)

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 56 - "ReportsHubScreen"
Cohesion: 0.29
Nodes (5): ClinicalExplanationBox(), MetricColumn(), ReportsHubScreen(), TirCategoryRow(), BlockMetric

### Community 58 - "AlarmSeverity"
Cohesion: 0.11
Nodes (17): MobileAlarmSyncHelper, AlarmSeverity, ALERT, INFORMATIVE, URGENT, AlarmSoundType, ALERT_STANDARD, CUSTOM (+9 more)

### Community 59 - "Procedimiento Paso a Paso:"
Cohesion: 0.18
Nodes (10): 1. Confirmación de Versión y Changelog, 2. Sincronización de Versiones en Gradle, 3. Validación y Pruebas Unitarias, 4. Compilación Local de APKs, 5. Empaquetado y Organización de Artefactos, 6. Versionado en Git, 7. Publicación de la Release, Principios Obligatorios: (+2 more)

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
Nodes (4): ConfigurationDiagnosticsDialog(), DiagnosticItemCard(), SystemDiagnosticsHelper, SystemDiagnosticsState

### Community 67 - "QrPairingPayload"
Cohesion: 0.24
Nodes (7): QrDeviceType, ANDROID_AUTO, WEAR_OS, QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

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

### Community 77 - "AlarmCooldown"
Cohesion: 0.20
Nodes (10): AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30, MIN_4 (+2 more)

### Community 78 - "GlucoseAlarm"
Cohesion: 0.23
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 80 - "SensorLifecycleState"
Cohesion: 0.43
Nodes (5): Active, Expired, lifecycleState(), SensorLifecycleState, WarmingUp

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.10
Nodes (23): AverageGlucoseReport, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile, LowGlucoseEvent (+15 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.14
Nodes (11): TargetRangeDialog(), AlarmCard(), AlarmConfigSection(), AlarmCreationDialog(), AlarmSubsection(), ClinicalRangeVisualCard(), copyCustomAudioToInternalStorage(), getFileNameFromUri() (+3 more)

### Community 88 - "MetricPeriod"
Cohesion: 0.40
Nodes (5): MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

### Community 89 - "Reglas de Proyecto: OpenGluco Ecosystem"
Cohesion: 0.22
Nodes (8): 1. Directrices de Interfaz y Tokens Clinicos, 2. App Movil (`app-mobile`), 4. Persistencia y Datos (`core:data`), 5. Invariantes de Telemetria y Formato, 6. Mencion a Abbott Laboratories y Blindaje Legal, 7. Arquitectura y Grafo de Conocimiento (Graphify), 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda), Reglas de Proyecto: OpenGluco Ecosystem

### Community 90 - "DualFloatingOrbs"
Cohesion: 0.12
Nodes (14): DualFloatingOrbs(), 1. Filosofia y Estilo Visual, 2. Paleta de Colores Oficial, 3. Jerarquia y Distribucion Espacial en Wear OS, 4. Interactividad y Feedback Haptico, 5. Mapeo de Codigo Jetpack Compose, 6. Mencion a Abbott Laboratories y Marcas Registradas, A. Esferas Flotantes Superiores (`DualFloatingOrbs`) (+6 more)

### Community 93 - "file"
Cohesion: 0.28
Nodes (4): AutoClinicalSafetyTest, 4.1 Análisis bajo la Guía MDCG 2019-11 (Regla 11 del Anexo VIII MDR), 4.2 Invariantes de Seguridad Implementadas en OpenGluco:, 4. Clasificación Regulatoria de Dispositivos Médicos (MDR UE 2017/745 y FDA MDDS)

### Community 94 - "OpenGlucoRepository"
Cohesion: 0.13
Nodes (10): AuthExpiredException, NetworkException, OpenGlucoRegion, AP, DE, EU, FR, JP (+2 more)

### Community 96 - "MobileGlucoseChart"
Cohesion: 0.15
Nodes (12): clinicalStatusLabel(), DashboardChartCard(), DashboardHeroSection(), DashboardTimeframe, H1, H12, H2, H24 (+4 more)

### Community 97 - ".updateAllWidgets"
Cohesion: 0.06
Nodes (16): GlucoseChartWidgetProvider, GlucoseCompactWidgetProvider, GlucoseWidgetUpdater, WidgetChartRenderer, CgmCurveSmoother, CubicBezierSegment, CgmCurveSmootherTest, 1. Contexto y Declaracion del Problema (+8 more)

### Community 100 - "UserPreferencesRepository.kt"
Cohesion: 0.06
Nodes (9): BootReceiver, MobileWearableMessageListenerService, MobilePairingHelper, Error, Idle, Loading, Success, WearLoginUiState (+1 more)

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 116 - ".generateCsv"
Cohesion: 0.19
Nodes (4): HealthDataExporter, E2ETier4RealWorldScenariosTest, HealthDataExporterTest, Architecture

### Community 117 - "QrScannerScreen"
Cohesion: 0.13
Nodes (9): MobileAppNavigation(), MobileLoginScreen(), CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90() (+1 more)

### Community 118 - "WearLegalNoticeType"
Cohesion: 0.33
Nodes (6): WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS

### Community 119 - "SensorDurationDialog"
Cohesion: 0.83
Nodes (3): DurationOption, DurationOptionRow(), SensorDurationDialog()

### Community 120 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 122 - "WindowHeightClass"
Cohesion: 0.50
Nodes (4): WindowHeightClass, COMPACT, EXPANDED, MEDIUM

### Community 123 - "WindowWidthClass"
Cohesion: 0.50
Nodes (4): WindowWidthClass, COMPACT, EXPANDED, MEDIUM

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
- **254 isolated node(s):** `H24`, `H12`, `H6`, `H2`, `H1` (+249 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 520 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **62 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `ClinicalSparklineWithSensor`, `UserPreferencesRepository`, `ModelSanityTest.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `ClinicalReportsCalculatorTest`, `GlucoseMonitorForegroundService.kt`, `WearDashboardScreen.kt`, `EmpiricalStressChallengeTest`, `E2ETier2BoundaryCornerCasesTest.kt`, `ClinicalReportsCalculator`, `Dp`, `OpenGlucoRepository.kt`, `ConnectionItem`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `AlarmConfigSection.kt`, `LocalGlucoseDatabase`, `mobile/ui/theme/Color.kt`, `getClinicalStatusColor`, `ReportsHubScreen`, `E2ETier1FeatureCoverageTest`, `.calculateAvailableDays`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `DualFloatingOrbs`, `OpenGlucoRepository`, `MobileGlucoseChart`, `.updateAllWidgets`, `WearBluetoothSecurityTest`, `UserPreferencesRepository.kt`, `HealthDataExporter.kt`, `.testCombination_qrSync_encryption_csvExport`, `EmpiricalStressChallengeTest.kt`, `LocalGlucoseDatabaseTest`, `json`, `UnifiedSensorQualitySection`, `.generateCsv`, `WearDashboardScreen`?**
  _High betweenness centrality (0.174) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `QrScannerScreen.kt`, `wear/MainActivity.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `MobileLoginScreen.kt`, `GlucoseMonitorForegroundService.kt`, `WearDashboardScreen.kt`, `GlucoseEventMarker`, `WearAuthMessageListenerService.kt`, `QrAuthHelper`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `UserSettings`, `GlucoseTileService.kt`, `ReportsHubScreen`, `.calculateAvailableDays`, `WearSettingsScreen`, `KeystoreCryptoHelper`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `GlucoseUnit`, `GlucoseAlarmWorker.kt`, `Reglas de Proyecto: OpenGluco Ecosystem`, `.decrypt`, `.updateAllWidgets`, `WearQrLoginScreen.kt`, `UserPreferencesRepository.kt`, `QrScannerScreen`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Why does `GlucoseAlarm` connect `GlucoseAlarm` to `MobileGlucoseChart`, `AlarmConfigSection.kt`, `MobileAlarmNotificationHelper`, `mobile/ui/theme/Color.kt`, `UserPreferencesRepository.kt`, `MobileDashboardScreen`, `WearApkInstaller.kt`, `AlarmRepository`, `WearDashboardScreen.kt`, `MobileDashboardScreen.kt`, `json`, `WearAuthMessageListenerService.kt`, `GlucoseUnit`, `AlarmSeverity`, `AlarmSerializationSyncTest`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Are the 23 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testSubsampleOneOfThree_eliminatesMicroOscillationSpikes()` and `.testSubsampleOneOfThree_preservesExactLiveMeasurementAtTheTip()`) actually correct?**
  _`GlucoseMeasurement` has 23 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia y Telemetria Historica (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 14 inferred relationships involving `SensorInfo` (e.g. with `.testSensorExpirationDate_includesWarmupHour()` and `.testSensorLifecycleState_active_calculatesRemainingDays()`) actually correct?**
  _`SensorInfo` has 14 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H6` to the rest of the system?**
  _254 weakly-connected nodes found - possible documentation gaps or missing edges._