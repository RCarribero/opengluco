# Graph Report - opengluco  (2026-12-29)

## Corpus Check
- 161 files · ~144,706 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 37 file(s) not represented in the graph (top: .xml 26, .bat 4, (none) 3)

## Summary
- 2063 nodes · 5741 edges · 164 communities (66 shown, 98 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.89)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e6eaf351`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppUpdateInstaller.kt
- MobileAppNavigation
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- ClinicalReportsCalculatorTest
- wear/MainActivity.kt
- AlarmSeverity
- WearBluetoothRfcommService.kt
- MobileDashboardScreen
- QrAuthHelper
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
- BaseResponse
- CgmCurveSmoother
- UserPreferencesRepository.kt
- WearQrLoginScreen
- QrPairingPayload
- Test
- OpenGlucoInterceptorTest
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- GlucoseDashboardCarScreen.kt
- SensorLifecycleState
- WearDashboardViewModel.kt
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
- WearAlarmNotificationHelper
- EmpiricalStressChallengeTest.kt
- DataCoherenceAndThemeTest
- ClinicalReportsCalculator
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- MobileGlucoseChart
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
- WearLoginViewModel.kt
- GlucoseAlarm
- WearUpdateDialog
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
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- DashboardTimeframe
- log
- WearLegalNoticeType
- first
- .testCombination_qrSync_encryption_csvExport
- file
- MobileLoginScreen.kt
- AppUpdateRepository
- KeystoreCryptoHelper
- WearUpdatePromptActivity
- AutoTtsAlertManager
- AlarmSoundType
- LocalGlucoseDatabaseTest
- app.js
- json
- UnifiedSensorQualitySection
- WearClinicalDesignAndSafetyTest
- HealthDataExporter.kt
- .generateCsv
- OpenGlucoRepository
- WearApkInstaller.kt
- WearDashboardScreen
- WearApkUpdateSender.kt
- WearAuthMessageListenerService.kt
- ConnectionItem
- GlucoseWidgetUpdater.kt
- .onEnabled
- PatientListCarScreen.kt
- build
- .parseEpoch
- WearApkInstallResultReceiver.kt
- SensorDurationDialog
- .onEnabled
- dispatchers
- AlarmDismissReceiver.kt
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- MobileAlarmSyncHelper.kt
- ClinicalSparklineWithSensor
- WearGlucoseSyncWorker.kt
- E2ETier4RealWorldScenariosTest.kt
- Test
- OpenGlucoInterceptor
- LibreWearTheme
- .commitPackageInstallerSession
- [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- ModelSanityTest.kt
- Interface Contracts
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
- `3. Decision Elegida` --references--> `WearBluetoothRfcommService`  [INFERRED]
  docs/adr/0003-sincronizacion-dual-bluetooth-datalayer.md → app-wear/src/main/java/com/example/opengluco/wear/service/WearBluetoothRfcommService.kt
- `2. Empaquetado y Verificacion Criptografica` --references--> `AppUpdateRepository`  [INFERRED]
  .agents/skills/opengluco-release-ota/SKILL.md → core/data/src/main/java/com/example/opengluco/core/data/AppUpdateRepository.kt
- `Data Portability CSV Contract (`HealthDataExporter`)` --references--> `HealthDataExporter`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/HealthDataExporter.kt
- `Cryptographic Contract (`KeystoreCryptoHelper`)` --references--> `KeystoreCryptoHelper`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/KeystoreCryptoHelper.kt
- `4. Decision Elegida` --references--> `CgmCurveSmoother`  [INFERRED]
  docs/adr/0001-arquitectura-modular-compartida.md → core/model/src/main/java/com/example/opengluco/core/model/CgmCurveSmoother.kt

## Import Cycles
- None detected.

## Communities (164 total, 98 thin omitted)

### Community 0 - "AppUpdateInstaller.kt"
Cohesion: 0.12
Nodes (9): UpdateAvailableDialog(), AppUpdateInstaller, ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, LaunchError, NeedsInstallPermission (+1 more)

### Community 1 - "MobileAppNavigation"
Cohesion: 0.13
Nodes (9): MainActivity, MobileAppNavigation(), CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90() (+1 more)

### Community 5 - "wear/MainActivity.kt"
Cohesion: 0.18
Nodes (3): MainActivity, WearAppNavigation(), WearLoginScreen()

### Community 6 - "AlarmSeverity"
Cohesion: 0.12
Nodes (7): AlarmSeverity, ALERT, INFORMATIVE, URGENT, AlarmType, HIGH, LOW

### Community 8 - "MobileDashboardScreen"
Cohesion: 0.19
Nodes (16): AmbientClinicalWash(), DailyStatItem(), DashboardClinicalErrorBanner(), DashboardSensorCard(), DashboardStatsCard(), MinimalStatColumn(), MobileDashboardScreen(), MobileSettingsScreen() (+8 more)

### Community 14 - "ResponsiveLayout.kt"
Cohesion: 0.17
Nodes (10): rememberResponsiveDimensions(), ResponsiveDimensions, WindowHeightClass, COMPACT, EXPANDED, MEDIUM, WindowWidthClass, COMPACT (+2 more)

### Community 15 - "OpenGluco Ecosystem"
Cohesion: 0.05
Nodes (35): MobileDualFloatingOrbs(), 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854) (+27 more)

### Community 25 - "QrPairingPayload"
Cohesion: 0.18
Nodes (5): MobilePairingHelper, QrEncryptedPayload, QrPairingPayload, QrSessionExchange, QrAuthModelsTest

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 29 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.19
Nodes (4): GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop()

### Community 30 - "SensorLifecycleState"
Cohesion: 0.16
Nodes (14): Active, AuthExpired, ClinicalErrorType, Expired, Generic, lifecycleState(), NetworkError, None (+6 more)

### Community 31 - "WearDashboardViewModel.kt"
Cohesion: 0.19
Nodes (8): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel, UserSettings, withCustomDuration()

### Community 33 - "MobileStatDetailModal"
Cohesion: 0.24
Nodes (8): DetailListContainer(), DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "getGlucoseValueColor"
Cohesion: 0.15
Nodes (9): PatientHeaderChip(), PatientSelectorModal(), clinicalStatusLabel(), DashboardHeroSection(), formatChartTime(), ClinicalColorScheme, getClinicalStatusColor(), getGlucoseStatusColor() (+1 more)

### Community 37 - "QrLoginCarScreen.kt"
Cohesion: 0.24
Nodes (4): onDestroy(), onStart(), onStop(), QrLoginCarScreen

### Community 38 - "GlucoseTileService.kt"
Cohesion: 0.05
Nodes (13): 1. Directrices de Interfaz y Tokens Clinicos, 2. App Movil (`app-mobile`), 3. App Reloj (`app-wear`), 4. Persistencia y Datos (`core:data`), 5. Invariantes de Telemetria y Formato, 6. Mencion a Abbott Laboratories y Blindaje Legal, 7. Arquitectura y Grafo de Conocimiento (Graphify), 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda) (+5 more)

### Community 44 - "getClinicalStatusColor"
Cohesion: 0.27
Nodes (4): WearGlucoseGauge(), getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 45 - "LegalNoticeType"
Cohesion: 0.25
Nodes (8): LegalNoticeDialog(), LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS, LegalSectionBox()

### Community 46 - "WearApkInstaller"
Cohesion: 0.28
Nodes (3): Ready, WearApkInstaller, WearReceiveResult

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
Cohesion: 0.16
Nodes (7): Architecture, Code Layout, Feature Inventory, Milestones, 1. Arquitectura de Seguridad y Privacidad, 2. Reporte Responsable de Vulnerabilidades, Politica de Seguridad: OpenGluco Ecosystem

### Community 54 - "2. Test Tiers & Methodology"
Cohesion: 0.17
Nodes (11): 1. Test Architecture Overview, 2. Test Tiers & Methodology, 3. Detailed Feature-to-Test Mapping Matrix, 4. Test Execution & Verification, Global Test Command, Module-Specific Unit Test Tasks, Tier 1: Feature Coverage (>=5 Test Cases per Feature across all 18 Features), Tier 2: Boundary & Corner Cases (>=5 Test Cases per Feature) (+3 more)

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 59 - "EmpiricalStressChallengeTest.kt"
Cohesion: 0.10
Nodes (3): QrDeviceType, ANDROID_AUTO, WEAR_OS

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

### Community 66 - "MobileGlucoseChart"
Cohesion: 0.16
Nodes (21): EmptyNotesState(), EventCategoryTile(), eventColor(), eventIcon(), EventNoteTimelineRow(), formatDayGroupHeader(), GlucoseEventDeleteDialog(), GlucoseEventEditorDialog() (+13 more)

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

### Community 77 - "WearLoginViewModel.kt"
Cohesion: 0.21
Nodes (6): Error, Idle, Loading, Success, WearLoginUiState, WearLoginViewModel

### Community 78 - "GlucoseAlarm"
Cohesion: 0.26
Nodes (4): AlarmEvaluator, AlarmEvaluatorTest, AlarmEvaluationResult, GlucoseAlarm

### Community 79 - "WearUpdateDialog"
Cohesion: 0.21
Nodes (4): WatchOtaStatus, WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.10
Nodes (24): AverageGlucoseReport, BlockMetric, DailyGraphDaySummary, DailyGraphReport, DailyPatternsReport, DataQualityReport, EstimatedA1cReport, HourlyPercentile (+16 more)

### Community 86 - "GlucoseUnit"
Cohesion: 0.20
Nodes (12): AlarmConfigSection(), AlarmCreationDialog(), AlarmGroupSection(), AlarmSoundPickerSheet(), AlarmUnifiedRow(), ClinicalRangeSummaryStrip(), copyCustomAudioToInternalStorage(), getFileNameFromUri() (+4 more)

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

### Community 96 - "DashboardTimeframe"
Cohesion: 0.16
Nodes (8): DashboardTimeframe, H1, H12, H2, H24, H6, H8, object@L2474

### Community 98 - "WearLegalNoticeType"
Cohesion: 0.33
Nodes (6): WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS

### Community 104 - "AppUpdateRepository"
Cohesion: 0.29
Nodes (3): Guardrails Obligatorios, Protocolo de Publicacion y Actualizaciones OTA (Bajo Demanda), AppUpdateRepository

### Community 106 - "WearUpdatePromptActivity"
Cohesion: 0.15
Nodes (7): 0. Gate Previo, 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1), 2. Empaquetado y Verificacion Criptografica, 3. Git y Publicacion en GitHub Releases, 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS, OpenGluco Release Local y Wear OS OTA Runbook, WearUpdatePromptActivity

### Community 109 - "AlarmSoundType"
Cohesion: 0.11
Nodes (19): AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30, MIN_4 (+11 more)

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "UnifiedSensorQualitySection"
Cohesion: 0.80
Nodes (3): DataQualityStatusCard(), QualityMetric(), UnifiedSensorQualitySection()

### Community 117 - "OpenGlucoRepository"
Cohesion: 0.13
Nodes (10): AuthExpiredException, NetworkException, OpenGlucoRegion, AP, DE, EU, FR, JP (+2 more)

### Community 120 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 124 - "ConnectionItem"
Cohesion: 0.53
Nodes (8): ActiveSensorEntry, AuthTicket, ConnectionItem, DeviceInfo, GraphData, LoginData, ResponseError, UserProfile

### Community 140 - "SensorDurationDialog"
Cohesion: 0.83
Nodes (3): DurationOption, DurationOptionRow(), SensorDurationDialog()

### Community 148 - "OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema"
Cohesion: 0.40
Nodes (4): Archivos, Novedades Principales, OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema, Visualización

### Community 156 - ".commitPackageInstallerSession"
Cohesion: 0.40
Nodes (4): Error, NeedsInstallPermission, SessionCommitted, WearInstallOutcome

### Community 157 - "[ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer"
Cohesion: 0.40
Nodes (4): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 159 - "[ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion"
Cohesion: 0.29
Nodes (6): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion

### Community 161 - "Interface Contracts"
Cohesion: 0.50
Nodes (4): Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Interface Contracts, Legal & Regulatory String Constants

### Community 168 - "[ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis"
Cohesion: 0.50
Nodes (3): 1. Contexto y Declaracion del Problema, 2. Reglas Deterministas Forzadas, [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis

### Community 174 - "write_adrs.js"
Cohesion: 0.33
Nodes (3): docsDir, fs, path

## Knowledge Gaps
- **248 isolated node(s):** `H24`, `H12`, `H8`, `H6`, `H2` (+243 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 530 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **98 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `UserPreferencesRepository`, `ClinicalReportsCalculatorTest`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `OpenGlucoRepository.kt`, `GlucoseMonitorForegroundService.kt`, `OpenGluco Ecosystem`, `AlarmConfigSection.kt`, `EmpiricalStressChallengeTest`, `.getHistoricalReadingsList`, `WearDashboardScreen.kt`, `E2ETier2BoundaryCornerCasesTest.kt`, `BaseResponse`, `ClinicalSparklineWithSensor`, `UserPreferencesRepository.kt`, `E2ETier4RealWorldScenariosTest.kt`, `CgmCurveSmoother`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `ModelSanityTest.kt`, `LocalGlucoseDatabase`, `getGlucoseValueColor`, `getClinicalStatusColor`, `DualFloatingOrbs`, `.purgeAllLocalData`, `E2ETier1FeatureCoverageTest`, `EmpiricalStressChallengeTest.kt`, `DataCoherenceAndThemeTest`, `ClinicalReportsCalculator`, `MobileGlucoseChart`, `WearBluetoothSecurityTest`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `fillmaxwidth`, `DashboardTimeframe`, `first`, `.testCombination_qrSync_encryption_csvExport`, `LocalGlucoseDatabaseTest`, `json`, `UnifiedSensorQualitySection`, `HealthDataExporter.kt`, `.generateCsv`, `OpenGlucoRepository`, `WearDashboardScreen`, `ConnectionItem`, `GlucoseWidgetUpdater.kt`?**
  _High betweenness centrality (0.200) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `MobileAppNavigation`, `wear/MainActivity.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `GlucoseMonitorForegroundService.kt`, `AlarmConfigSection.kt`, `dispatchers`, `.getHistoricalReadingsList`, `WearDashboardScreen.kt`, `WearGlucoseSyncWorker.kt`, `WearQrLoginScreen`, `UserPreferencesRepository.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `LocalGlucoseDatabase`, `QrLoginCarScreen.kt`, `GlucoseTileService.kt`, `Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem`, `.purgeAllLocalData`, `DataCoherenceAndThemeTest`, `ClinicalReportsCalculator`, `MobileGlucoseChart`, `WearSettingsScreen`, `WearLoginViewModel.kt`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `GlucoseAlarmWorker.kt`, `WearQrLoginScreen.kt`, `.decrypt`, `.instantPrefs`, `log`, `QrScannerScreen.kt`, `first`, `MobileLoginScreen.kt`, `KeystoreCryptoHelper`, `WearAuthMessageListenerService.kt`, `GlucoseWidgetUpdater.kt`?**
  _High betweenness centrality (0.155) - this node is a cross-community bridge._
- **Why does `GlucoseUnit` connect `GlucoseUnit` to `UserPreferencesRepository`, `MobileDashboardScreen`, `OpenGluco Ecosystem`, `AlarmConfigSection.kt`, `E2ETier2BoundaryCornerCasesTest.kt`, `WearDashboardScreen.kt`, `ClinicalSparklineWithSensor`, `UserPreferencesRepository.kt`, `E2ETier4RealWorldScenariosTest.kt`, `GlucoseDashboardCarScreen.kt`, `WearDashboardViewModel.kt`, `MobileStatDetailModal`, `getGlucoseValueColor`, `GlucoseTileService.kt`, `getClinicalStatusColor`, `DualFloatingOrbs`, `ConfigurationDiagnosticsDialog.kt`, `E2ETier1FeatureCoverageTest`, `EmpiricalStressChallengeTest.kt`, `ClinicalReportsCalculator`, `MobileGlucoseChart`, `WearStatDetailModal`, `MobileDashboardScreen.kt`, `first`, `.testCombination_qrSync_encryption_csvExport`, `.generateCsv`, `WearDashboardScreen`, `GlucoseWidgetUpdater.kt`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Are the 27 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testAggregateByTimeWindow_averagesCustomThreeMinuteClockBuckets()` and `.testAggregateByTimeWindow_deduplicatesAndHandlesTwoPointsInSameSlot()`) actually correct?**
  _`GlucoseMeasurement` has 27 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `UserPreferencesRepository` (e.g. with `4. Persistencia y Datos (`core:data`)` and `4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`)`) actually correct?**
  _`UserPreferencesRepository` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 16 inferred relationships involving `SensorInfo` (e.g. with `4. Persistencia y Datos (`core:data`)` and `2. Directrices de Interfaz Movil (`app-mobile`)`) actually correct?**
  _`SensorInfo` has 16 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H8` to the rest of the system?**
  _248 weakly-connected nodes found - possible documentation gaps or missing edges._