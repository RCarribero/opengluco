# Graph Report - opengluco  (2026-12-27)

## Corpus Check
- 155 files · ~132,703 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 37 file(s) not represented in the graph (top: .xml 26, .bat 4, (none) 3)

## Summary
- 1941 nodes · 5233 edges · 140 communities (64 shown, 76 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 97 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3d36810f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppUpdateInstaller.kt
- intent
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- QrScannerScreen.kt
- wear/MainActivity.kt
- ConfigurationDiagnosticsDialog.kt
- WearBluetoothRfcommService.kt
- MobileSettingsScreen
- ClinicalReportsCalculatorTest
- SensorInfo
- MobileLoginScreen.kt
- AlarmRepository
- GlucoseMonitorForegroundService.kt
- Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem
- OpenGluco Ecosystem
- WearDashboardScreen.kt
- .generateCsv
- E2ETier2BoundaryCornerCasesTest.kt
- GlucoseEventMarker
- MobileLegalComplianceTest
- WearAuthMessageListenerService.kt
- ClinicalReportsCalculator
- WearSparklineChart
- QrAuthHelper
- OpenGlucoRepository.kt
- Test
- BaseResponse
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- .parseEpoch
- WearDashboardViewModel.kt
- AlarmConfigSection.kt
- DetailModalType
- LocalGlucoseDatabase
- mobile/ui/theme/Color.kt
- QrLoginCarScreen.kt
- dispatchers
- getClinicalStatusColor
- LegalNoticeType
- OpenGlucoProvider.kt
- GlucoseCarSession.kt
- GlucoseTileService.kt
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- .decryptAesGcm
- .purgeAllLocalData
- 2. Test Tiers & Methodology
- BRIEFING.md
- ReportsHubScreen
- E2ETier1FeatureCoverageTest
- AlarmSoundType
- Procedimiento Paso a Paso:
- .calculateAvailableDays
- CgmCurveSmoother
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- QrPairingPayload
- PULL_REQUEST_TEMPLATE.md
- TEST_READY.md
- WearStatDetailModal
- no_emojis.md
- PROMPT PARA RETOMAR EL PROYECTO CON AGENTES (ANTIGRAVITY / TEAMWORK)
- rules/graphify.md
- workflows/graphify.md
- LocalGlucoseDatabase.kt
- SensorLifecycleState
- ConnectionItem
- GlucoseAlarm
- MobileDashboardScreen
- .subsampleOneOfThree
- ClinicalReportsCalculator.kt
- GlucoseUnit
- GlucoseAlarmWorker.kt
- DashboardStatsCard
- Reglas de Proyecto: OpenGluco Ecosystem
- DualFloatingOrbs
- AlarmSerializationSyncTest
- .decrypt
- file
- OpenGlucoRepository
- MobileWearableMessageListenerService.kt
- MobileGlucoseChart
- .updateAllWidgets
- WearBluetoothSecurityTest
- UserPreferencesRepository.kt
- HealthDataExporter
- AutoManifestAndSecurityTest.kt
- .testCombination_qrSync_encryption_csvExport
- EmpiricalStressChallengeTest.kt
- QrAuthHelper.kt
- AutoTtsAlertManager
- AlarmSeverity
- launch
- LocalGlucoseDatabaseTest
- app.js
- AlarmSerializationSyncTest.kt
- UnifiedSensorQualitySection
- WearClinicalDesignAndSafetyTest
- Test
- GlucoseMeasurement
- MobileAppNavigation
- ReportTimeBlock
- PatientListCarScreen.kt
- WearDashboardScreen
- .onEnabled
- WearQrLoginScreen
- OpenGlucoRegion
- clinical_design.md
- AlarmCreationDialog
- FastDateParser.kt
- ClinicalSparklineWithSensor
- ModelSanityTest.kt
- AppUpdateRepositoryTest.kt
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- ResponsiveLayout.kt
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
10. `MobileDashboardScreen()` - 38 edges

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

## Communities (140 total, 76 thin omitted)

### Community 0 - "AppUpdateInstaller.kt"
Cohesion: 0.05
Nodes (13): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+5 more)

### Community 4 - "QrScannerScreen.kt"
Cohesion: 0.08
Nodes (7): CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90(), transferSessionToDevice()

### Community 5 - "wear/MainActivity.kt"
Cohesion: 0.06
Nodes (23): MainActivity, WearAppNavigation(), WearLoginScreen(), Error, Idle, Loading, Success, WearLoginUiState (+15 more)

### Community 6 - "ConfigurationDiagnosticsDialog.kt"
Cohesion: 0.12
Nodes (4): DurationOption, DurationOptionRow(), SensorDurationDialog(), ClinicalTheme

### Community 7 - "WearBluetoothRfcommService.kt"
Cohesion: 0.12
Nodes (5): WearBluetoothRfcommService, 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 8 - "MobileSettingsScreen"
Cohesion: 0.30
Nodes (11): AmbientClinicalWash(), DailyStatItem(), MinimalStatColumn(), MobileSettingsScreen(), SettingsDivider(), SettingsGroupCard(), SettingsLegalChip(), SettingsNavigationRow() (+3 more)

### Community 14 - "Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem"
Cohesion: 0.13
Nodes (13): 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854), 3.4 Derecho a la Portabilidad y Exención Doméstica (RGPD) (+5 more)

### Community 15 - "OpenGluco Ecosystem"
Cohesion: 0.10
Nodes (21): 1. App Movil (`app-mobile`), 1. Exencion de Dispositivo Medico (MDR UE 2017/745 y FDA MDDS 21 CFR 880.6310), 2. App Reloj (`app-wear`), 2. Aviso de Marcas y No Afiliacion, 3. App Coche (`app-auto`), 3. Dossier de Conformidad Legal y Respaldo Normativo, Caracteristicas Principales, Comandos Principales (+13 more)

### Community 19 - "GlucoseEventMarker"
Cohesion: 0.18
Nodes (13): DialogHeader(), EmptyNotesState(), eventColor(), eventIcon(), EventNoteCard(), GlucoseEventEditorDialog(), GlucoseEventListDialog(), GlucoseEventMarker (+5 more)

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.25
Nodes (4): GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 31 - "WearDashboardViewModel.kt"
Cohesion: 0.19
Nodes (7): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel, UserSettings

### Community 33 - "DetailModalType"
Cohesion: 0.25
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "mobile/ui/theme/Color.kt"
Cohesion: 0.19
Nodes (5): MobileDualFloatingOrbs(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor(), getGlucoseValueColor()

### Community 37 - "QrLoginCarScreen.kt"
Cohesion: 0.18
Nodes (4): onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.23
Nodes (4): WearGlucoseGauge(), getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 45 - "LegalNoticeType"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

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
Cohesion: 0.39
Nodes (4): ClinicalExplanationBox(), MetricColumn(), ReportsHubScreen(), TirCategoryRow()

### Community 58 - "AlarmSoundType"
Cohesion: 0.11
Nodes (19): AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30, MIN_4 (+11 more)

### Community 59 - "Procedimiento Paso a Paso:"
Cohesion: 0.18
Nodes (10): 1. Confirmación de Versión y Changelog, 2. Sincronización de Versiones en Gradle, 3. Validación y Pruebas Unitarias, 4. Compilación Local de APKs, 5. Empaquetado y Organización de Artefactos, 6. Versionado en Git, 7. Publicación de la Release, Principios Obligatorios: (+2 more)

### Community 61 - "CgmCurveSmoother"
Cohesion: 0.21
Nodes (3): WidgetChartRenderer, CgmCurveSmoother, CubicBezierSegment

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

### Community 66 - "[ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido"
Cohesion: 0.20
Nodes (9): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), 6. Reglas de Validacion y Cumplimiento (Enforcement), [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido, Consecuencias Negativas / Riesgos Asumidos: (+1 more)

### Community 67 - "QrPairingPayload"
Cohesion: 0.20
Nodes (5): MobilePairingHelper, QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

### Community 68 - "PULL_REQUEST_TEMPLATE.md"
Cohesion: 0.40
Nodes (4): Descripcion del Cambio, Lista de Verificacion de Calidad y Cumplimiento, Modulos Modificados, Tipo de Cambio

### Community 69 - "TEST_READY.md"
Cohesion: 0.40
Nodes (4): 1. Executive Summary, 2. Test Suite Breakdown by Module, 3. Tier Coverage Matrix, 4. How to Run the Tests

### Community 70 - "WearStatDetailModal"
Cohesion: 0.22
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, StatRow(), WearStatDetailModal()

### Community 76 - "SensorLifecycleState"
Cohesion: 0.15
Nodes (14): Active, AuthExpired, ClinicalErrorType, Expired, Generic, lifecycleState(), NetworkError, None (+6 more)

### Community 77 - "ConnectionItem"
Cohesion: 0.53
Nodes (8): ActiveSensorEntry, AuthTicket, ConnectionItem, DeviceInfo, GraphData, LoginData, ResponseError, UserProfile

### Community 78 - "GlucoseAlarm"
Cohesion: 0.21
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 79 - "MobileDashboardScreen"
Cohesion: 0.22
Nodes (6): PatientHeaderChip(), PatientSelectorModal(), TargetRangeDialog(), DashboardClinicalErrorBanner(), DashboardSensorCard(), MobileDashboardScreen()

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.12
Nodes (16): AverageGlucoseReport, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile, SensorUsageReport (+8 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.26
Nodes (7): AlarmCard(), AlarmConfigSection(), AlarmSubsection(), ClinicalRangeVisualCard(), GlucoseUnit, MGDL, MMOL

### Community 87 - "GlucoseAlarmWorker.kt"
Cohesion: 0.13
Nodes (3): GlucoseAlarmWorker, WearGlucoseSyncWorker, withCustomDuration()

### Community 88 - "DashboardStatsCard"
Cohesion: 0.33
Nodes (6): DashboardStatsCard(), MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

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
Cohesion: 0.20
Nodes (3): AuthExpiredException, NetworkException, OpenGlucoRepository

### Community 95 - "MobileWearableMessageListenerService.kt"
Cohesion: 0.15
Nodes (3): MobileAlarmSyncHelper, MobileWearableMessageListenerService, WearAlarmDismissReceiver

### Community 96 - "MobileGlucoseChart"
Cohesion: 0.15
Nodes (12): clinicalStatusLabel(), DashboardChartCard(), DashboardHeroSection(), DashboardTimeframe, H1, H12, H2, H24 (+4 more)

### Community 106 - "QrAuthHelper.kt"
Cohesion: 0.17
Nodes (3): QrDeviceType, ANDROID_AUTO, WEAR_OS

### Community 108 - "AlarmSeverity"
Cohesion: 0.10
Nodes (8): AlarmDismissReceiver, AlarmSeverity, ALERT, INFORMATIVE, URGENT, AlarmType, HIGH, LOW

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 118 - "ReportTimeBlock"
Cohesion: 0.31
Nodes (7): LowGlucoseEvent, LowGlucoseEventsReport, ReportTimeBlock, AFTERNOON, EVENING, MORNING, NIGHT

### Community 120 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 125 - "OpenGlucoRegion"
Cohesion: 0.25
Nodes (7): OpenGlucoRegion, AP, DE, EU, FR, JP, US

### Community 126 - "clinical_design.md"
Cohesion: 0.29
Nodes (6): 1. Paleta de Colores y Tokens Clinicos Oficiales, 2. Directrices de Interfaz Movil (`app-mobile`), 3. Directrices Wear OS (`app-wear`), 4. Persistencia y Telemetria Historica (`core:data` & `core:model`), 5. Invariantes de Telemetria y Formateo, Superficies OLED

### Community 128 - "AlarmCreationDialog"
Cohesion: 0.53
Nodes (3): AlarmCreationDialog(), copyCustomAudioToInternalStorage(), getFileNameFromUri()

### Community 148 - "OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema"
Cohesion: 0.40
Nodes (4): Archivos, Novedades Principales, OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema, Visualización

### Community 159 - "[ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion"
Cohesion: 0.29
Nodes (6): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion

### Community 168 - "[ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis"
Cohesion: 0.50
Nodes (3): 1. Contexto y Declaracion del Problema, 2. Reglas Deterministas Forzadas, [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis

### Community 169 - "ResponsiveLayout.kt"
Cohesion: 0.09
Nodes (12): MainActivity, rememberResponsiveDimensions(), ResponsiveDimensions, WindowHeightClass, COMPACT, EXPANDED, MEDIUM, WindowWidthClass (+4 more)

### Community 174 - "write_adrs.js"
Cohesion: 0.33
Nodes (3): docsDir, fs, path

## Knowledge Gaps
- **252 isolated node(s):** `H24`, `H12`, `H6`, `H2`, `H1` (+247 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 511 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **76 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `ClinicalSparklineWithSensor`, `UserPreferencesRepository`, `ModelSanityTest.kt`, `WearBluetoothRfcommService.kt`, `MobileSettingsScreen`, `ClinicalReportsCalculatorTest`, `SensorInfo`, `GlucoseMonitorForegroundService.kt`, `WearDashboardScreen.kt`, `.generateCsv`, `E2ETier2BoundaryCornerCasesTest.kt`, `ClinicalReportsCalculator`, `WearSparklineChart`, `OpenGlucoRepository.kt`, `BaseResponse`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `AlarmConfigSection.kt`, `LocalGlucoseDatabase`, `mobile/ui/theme/Color.kt`, `getClinicalStatusColor`, `GlucoseCarSession.kt`, `.purgeAllLocalData`, `ReportsHubScreen`, `E2ETier1FeatureCoverageTest`, `.calculateAvailableDays`, `CgmCurveSmoother`, `LocalGlucoseDatabase.kt`, `ConnectionItem`, `.subsampleOneOfThree`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `DualFloatingOrbs`, `OpenGlucoRepository`, `MobileGlucoseChart`, `.updateAllWidgets`, `WearBluetoothSecurityTest`, `UserPreferencesRepository.kt`, `HealthDataExporter`, `.testCombination_qrSync_encryption_csvExport`, `EmpiricalStressChallengeTest.kt`, `QrAuthHelper.kt`, `launch`, `LocalGlucoseDatabaseTest`, `AlarmSerializationSyncTest.kt`, `UnifiedSensorQualitySection`, `ReportTimeBlock`, `WearDashboardScreen`, `.getReadingsBetween`, `.getHistoricalReadingsList`?**
  _High betweenness centrality (0.186) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `QrScannerScreen.kt`, `wear/MainActivity.kt`, `WearBluetoothRfcommService.kt`, `MobileLoginScreen.kt`, `GlucoseMonitorForegroundService.kt`, `WearDashboardScreen.kt`, `GlucoseEventMarker`, `WearAuthMessageListenerService.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `dispatchers`, `OpenGlucoProvider.kt`, `GlucoseCarSession.kt`, `GlucoseTileService.kt`, `.purgeAllLocalData`, `ReportsHubScreen`, `.calculateAvailableDays`, `LocalGlucoseDatabase.kt`, `MobileDashboardScreen`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `GlucoseUnit`, `GlucoseAlarmWorker.kt`, `Reglas de Proyecto: OpenGluco Ecosystem`, `.decrypt`, `MobileWearableMessageListenerService.kt`, `.updateAllWidgets`, `WearQrLoginScreen.kt`, `UserPreferencesRepository.kt`, `launch`, `MobileAppNavigation`, `WearQrLoginScreen`, `clinical_design.md`, `.getHistoricalReadingsList`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Why does `GlucoseAlarm` connect `GlucoseAlarm` to `MobileGlucoseChart`, `AlarmConfigSection.kt`, `MobileAlarmNotificationHelper`, `mobile/ui/theme/Color.kt`, `AlarmCreationDialog`, `MobileSettingsScreen`, `AlarmSeverity`, `AlarmRepository`, `WearDashboardScreen.kt`, `MobileDashboardScreen.kt`, `AlarmSerializationSyncTest.kt`, `WearAuthMessageListenerService.kt`, `GlucoseUnit`, `AlarmSoundType`, `AlarmSerializationSyncTest`, `MobileWearableMessageListenerService.kt`?**
  _High betweenness centrality (0.047) - this node is a cross-community bridge._
- **Are the 23 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testSubsampleOneOfThree_eliminatesMicroOscillationSpikes()` and `.testSubsampleOneOfThree_preservesExactLiveMeasurementAtTheTip()`) actually correct?**
  _`GlucoseMeasurement` has 23 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia y Telemetria Historica (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 14 inferred relationships involving `SensorInfo` (e.g. with `.testSensorExpirationDate_includesWarmupHour()` and `.testSensorLifecycleState_active_calculatesRemainingDays()`) actually correct?**
  _`SensorInfo` has 14 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H6` to the rest of the system?**
  _252 weakly-connected nodes found - possible documentation gaps or missing edges._