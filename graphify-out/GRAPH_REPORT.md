# Graph Report - opengluco  (2026-12-31)

## Corpus Check
- 160 files · ~146,236 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 28, .bat 4, (none) 3)

## Summary
- 2102 nodes · 5818 edges · 156 communities (71 shown, 85 thin omitted)
- Extraction: 98% EXTRACTED · 2% INFERRED · 0% AMBIGUOUS · INFERRED: 110 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b7fc4f7a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- UpdateAvailableDialog
- OpenGlucoRegion
- MobileAlarmNotificationHelper
- UserPreferencesRepository
- .decrypt
- GlucoseComplicationService.kt
- WearBluetoothRfcommService.kt
- MobileDashboardScreen
- ConfigurationDiagnosticsDialog.kt
- SensorInfo
- KeystoreCryptoHelper
- AlarmRepository
- GlucoseDashboardCarScreen.kt
- ResponsiveLayout.kt
- QrScannerScreen.kt
- WearDashboardScreen.kt
- EmpiricalStressChallengeTest
- E2ETier2BoundaryCornerCasesTest.kt
- MobileLoginScreen.kt
- WearSettingsAndDashboardContractTest.kt
- ConnectionItem
- wear/MainActivity.kt
- 2. Test Tiers & Methodology
- OpenGlucoRepository.kt
- WearStatDetailModal
- Test
- OpenGlucoInterceptor
- 2.3. Perfil, Consentimientos y Reglas Regulatorias
- .generateCsv
- SensorLifecycleState
- WearDashboardViewModel
- MobileStatDetailModal
- LocalGlucoseDatabase
- getGlucoseValueColor
- UserPreferencesRepository.kt
- DashboardTimeframe
- GlucoseMonitorForegroundService.kt
- WearApkInstaller
- GlucoseTileService.kt
- .getReadingsBetween
- Acceptance Criteria
- 1. Reglas Innegociables del Proyecto
- Acceptance Criteria
- GlucoseMeasurement
- .purgeAllLocalData
- OpenGlucoProvider.kt
- BRIEFING.md
- QrAuthHelper
- E2ETier1FeatureCoverageTest
- OpenGluco Ecosystem
- WearSurfaceUpdater
- WearDashboardScreen
- GlucoseUnit
- bug_report.md
- feature_request.md
- Codigo de Conducta del Contribuyente
- ConfigurationDiagnosticsDialog
- GlucoseEventMarker
- OpenGluco Ecosystem
- PULL_REQUEST_TEMPLATE.md
- TEST_READY.md
- Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem
- MobileLegalComplianceTest
- PROMPT PARA RETOMAR EL PROYECTO CON AGENTES (ANTIGRAVITY / TEAMWORK)
- WearSettingsScreen
- workflows/graphify.md
- OpenGlucoRepository
- CgmCurveSmoother
- GlucoseAlarm
- WearUpdateDialog
- WearBluetoothSecurityTest
- ClinicalReportsCalculator.kt
- AlarmCreationDialog
- WearSurfaceUpdater.kt
- MetricPeriod
- WearDashboardViewModel.kt
- [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion
- InstallOutcome
- AlarmCooldown
- AlarmSeverity
- Sistema de Diseno: OpenGluco (Minimalista Clinico)
- [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido
- 4.2 Invariantes de Seguridad Implementadas en OpenGluco:
- WatchUpdateUiStage
- LegalNoticeType
- MobileGlucoseChart
- WidgetChartRenderer.kt
- WearLegalNoticeType
- E2ETier4RealWorldScenariosTest.kt
- Test
- .dismissAlarm
- FastDateParser.kt
- ClinicalSparklineWithSensor
- WearPassiveLegalFooter
- LocalGlucoseDatabaseTest
- app.js
- asserttrue
- WearUpdatePromptActivity
- AutoManifestAndSecurityTest.kt
- UnifiedSensorQualitySection
- Descargos Legales y Regulatorios
- BaseResponse
- mobile/ui/theme/Theme.kt
- AppUpdateRepositoryTest.kt
- Calculo Clinico, Sensor, Suavizado y OTA (`core:model` y `core:data`)
- AppReleaseInfo
- ModelSanityTest.kt
- WearClinicalDesignAndSafetyTest
- .parseEpoch
- ChannelCallback
- AppUpdateRepository
- Seguridad y Cumplimiento Normativo
- android-auto.md
- OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema
- [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis
- write_adrs.js

## God Nodes (most connected - your core abstractions)
1. `GlucoseMeasurement` - 144 edges
2. `UserPreferencesRepository` - 101 edges
3. `SensorInfo` - 58 edges
4. `GlucoseAlarm` - 56 edges
5. `GlucoseUnit` - 54 edges
6. `OpenGlucoRepository` - 42 edges
7. `MobileDashboardScreen()` - 41 edges
8. `AlarmRepository` - 41 edges
9. `ConnectionItem` - 40 edges
10. `ClinicalModelsTest` - 40 edges

## Surprising Connections (you probably didn't know these)
- `2. Empaquetado y Verificacion Criptografica` --references--> `AppUpdateRepository`  [INFERRED]
  .agents/skills/opengluco-release-ota/SKILL.md → core/data/src/main/java/com/example/opengluco/core/data/AppUpdateRepository.kt
- `Data Portability CSV Contract (`HealthDataExporter`)` --references--> `HealthDataExporter`  [INFERRED]
  PROJECT.md → core/data/src/main/java/com/example/opengluco/core/data/HealthDataExporter.kt
- `Persistencia Local: SQLite vs DataStore (`core:data`)` --references--> `UserPreferencesRepository`  [INFERRED]
  .agents/rules/core-clinical.md → core/data/src/main/java/com/example/opengluco/core/data/UserPreferencesRepository.kt
- `Navegacion, Grafica, Dashboard y Contratos` --references--> `MobileSettingsScreen()`  [INFERRED]
  .agents/rules/mobile-ui.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt
- `4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS` --references--> `WearUpdateDialog()`  [INFERRED]
  .agents/skills/opengluco-release-ota/SKILL.md → app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/components/WearUpdateDialog.kt

## Import Cycles
- None detected.

## Communities (156 total, 85 thin omitted)

### Community 0 - "UpdateAvailableDialog"
Cohesion: 0.24
Nodes (3): UpdateAvailableDialog(), AppUpdateInstaller, LaunchError

### Community 1 - "OpenGlucoRegion"
Cohesion: 0.17
Nodes (10): API Abbott / LibreLinkUp (`core:network` y `core:data`), Persistencia Local: SQLite vs DataStore (`core:data`), Reglas Core: Red, Persistencia y Calculo Clinico, OpenGlucoRegion, AP, DE, EU, FR (+2 more)

### Community 2 - "MobileAlarmNotificationHelper"
Cohesion: 0.09
Nodes (11): MainActivity, MobileAlarmNotificationHelper, SensorExpirationAlert, AlarmSoundType, ALERT_STANDARD, CUSTOM, DEFAULT, DISCRETE_CHIME (+3 more)

### Community 7 - "WearBluetoothRfcommService.kt"
Cohesion: 0.12
Nodes (5): WearBluetoothRfcommService, 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Decision Elegida, [ADR-0003] Sincronizacion Dual Bluetooth RFCOMM y Google Play Services DataLayer

### Community 8 - "MobileDashboardScreen"
Cohesion: 0.23
Nodes (16): AmbientClinicalWash(), DashboardChartCard(), DashboardClinicalErrorBanner(), DashboardSensorCard(), DashboardStatsCard(), MinimalStatColumn(), MobileDashboardScreen(), MobileSettingsScreen() (+8 more)

### Community 9 - "ConfigurationDiagnosticsDialog.kt"
Cohesion: 0.11
Nodes (7): LegalNoticeDialog(), LegalSectionBox(), DurationOption, DurationOptionRow(), SensorDurationDialog(), TargetRangeDialog(), ClinicalTheme

### Community 11 - "KeystoreCryptoHelper"
Cohesion: 0.21
Nodes (5): KeystoreCryptoHelper, Cryptographic Contract (`KeystoreCryptoHelper`), Data Portability CSV Contract (`HealthDataExporter`), Interface Contracts, Legal & Regulatory String Constants

### Community 13 - "GlucoseDashboardCarScreen.kt"
Cohesion: 0.05
Nodes (13): AutoMobileSyncHelper, AutoTtsAlertManager, GlucoseCarAppService, GlucoseCarSession, GlucoseDashboardCarScreen, onDestroy(), onStart(), onStop() (+5 more)

### Community 14 - "ResponsiveLayout.kt"
Cohesion: 0.14
Nodes (12): computeResponsiveDimensions(), rememberResponsiveDimensions(), ResponsiveDimensions, WindowHeightClass, COMPACT, EXPANDED, MEDIUM, WindowWidthClass (+4 more)

### Community 15 - "QrScannerScreen.kt"
Cohesion: 0.07
Nodes (7): MobileAppNavigation(), CameraPreview(), decodeQrFromImage(), QrScannerScreen(), rotateYUV420Degree180(), rotateYUV420Degree270(), rotateYUV420Degree90()

### Community 19 - "MobileLoginScreen.kt"
Cohesion: 0.13
Nodes (5): MobileLoginScreen(), ClinicalActionButtonRow(), ClinicalKeyValueRow(), ClinicalPrimaryButton(), ClinicalSecondaryButton()

### Community 20 - "WearSettingsAndDashboardContractTest.kt"
Cohesion: 0.29
Nodes (3): getClinicalStatusColor(), getGlucoseStatusColor(), WearSettingsAndDashboardContractTest

### Community 21 - "ConnectionItem"
Cohesion: 0.53
Nodes (8): ActiveSensorEntry, AuthTicket, ConnectionItem, DeviceInfo, GraphData, LoginData, ResponseError, UserProfile

### Community 22 - "wear/MainActivity.kt"
Cohesion: 0.18
Nodes (3): MainActivity, WearAppNavigation(), WearLoginScreen()

### Community 23 - "2. Test Tiers & Methodology"
Cohesion: 0.17
Nodes (11): 1. Test Architecture Overview, 2. Test Tiers & Methodology, 3. Detailed Feature-to-Test Mapping Matrix, 4. Test Execution & Verification, Global Test Command, Module-Specific Unit Test Tasks, Tier 1: Feature Coverage (>=5 Test Cases per Feature across all 18 Features), Tier 2: Boundary & Corner Cases (>=5 Test Cases per Feature) (+3 more)

### Community 25 - "WearStatDetailModal"
Cohesion: 0.22
Nodes (7): DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, StatRow(), WearStatDetailModal()

### Community 28 - "2.3. Perfil, Consentimientos y Reglas Regulatorias"
Cohesion: 0.09
Nodes (21): 1. Topología de Servidores y Puertas de Enlace (Gateways), 2.1. Autenticación y Gestión de Sesión, 2.2. Subida de Datos de Glucosa y Telemetría del Sensor (`POST api/measurements`), 2.3. Perfil, Consentimientos y Reglas Regulatorias, 2. Endpoints del Gateway Clínico Principal (`NumeraWebApi` en `/lsl/`), 3. Endpoints del CDN de Distribución (`fsll.freestyleserver.com`), 4. Endpoints de Consulta y Lectura (Ecosistema LibreLinkUp `/llu/`), 5. Cuadro Resumen de Cabeceras Requeridas (+13 more)

### Community 30 - "SensorLifecycleState"
Cohesion: 0.16
Nodes (14): Active, AuthExpired, ClinicalErrorType, Expired, Generic, lifecycleState(), NetworkError, None (+6 more)

### Community 31 - "WearDashboardViewModel"
Cohesion: 0.22
Nodes (6): Error, Loading, NeedsLogin, Success, WearDashboardUiState, WearDashboardViewModel

### Community 33 - "MobileStatDetailModal"
Cohesion: 0.24
Nodes (8): DetailListContainer(), DetailModalType, GLUCOSE_STATS, NONE, SENSOR_INFO, TREND_INFO, MobileStatDetailModal(), StatRow()

### Community 35 - "getGlucoseValueColor"
Cohesion: 0.16
Nodes (6): Compose BOM `2024.06.00` (Material3 `1.2.1`) y Diseno Responsive, Navegacion, Grafica, Dashboard y Contratos, Reglas de Interfaz Movil (`app-mobile`), Tokens Clinicos y Lienzo Unificado, ClinicalColorScheme, getGlucoseValueColor()

### Community 37 - "UserPreferencesRepository.kt"
Cohesion: 0.07
Nodes (3): BootReceiver, MobileWearableMessageListenerService, MobilePairingHelper

### Community 44 - "DashboardTimeframe"
Cohesion: 0.25
Nodes (7): DashboardTimeframe, H1, H12, H2, H24, H6, H8

### Community 46 - "WearApkInstaller"
Cohesion: 0.07
Nodes (15): Interfaz OLED Circular e Interactividad, Manifest, Complications, Tiles y OTA Wear OS, Reglas de Wear OS (`app-wear`), Tamano de APK y Dependencias (`app-wear/build.gradle.kts`), WearAuthMessageListenerService, Error, NeedsInstallPermission, Ready (+7 more)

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
Cohesion: 0.18
Nodes (7): Architecture, Code Layout, Feature Inventory, Milestones, 1. Arquitectura de Seguridad y Privacidad, 2. Reporte Responsable de Vulnerabilidades, Politica de Seguridad: OpenGluco Ecosystem

### Community 55 - "BRIEFING.md"
Cohesion: 0.25
Nodes (7): Artifact Index, Key Constraints, Mission, My Identity, Project Status, User Context, Victory Audit Status

### Community 56 - "QrAuthHelper"
Cohesion: 0.06
Nodes (12): ClinicalProgressSpinner(), WearQrLoginScreen(), QrAuthHelper, E2ETier3CrossFeatureCombinationsTest, QrAuthHelperTest, QrDeviceType, ANDROID_AUTO, WEAR_OS (+4 more)

### Community 58 - "OpenGluco Ecosystem"
Cohesion: 0.33
Nodes (5): Acciones Prohibidas y Trampas, Arquitectura e Invariantes Universales, Comandos de Referencia, Lectura Progresiva, OpenGluco Ecosystem

### Community 60 - "WearDashboardScreen"
Cohesion: 0.43
Nodes (4): WearDashboardScreen(), WearQuickSummaryStrip(), WearSummaryItem(), WearUnifiedGlucoseHero()

### Community 61 - "GlucoseUnit"
Cohesion: 0.20
Nodes (7): PatientHeaderChip(), PatientSelectorModal(), getClinicalStatusColor(), HealthDataExporter, GlucoseUnit, MGDL, MMOL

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
Nodes (19): EmptyNotesState(), EventCategoryTile(), eventColor(), eventIcon(), EventNoteTimelineRow(), formatDayGroupHeader(), GlucoseEventDeleteDialog(), GlucoseEventEditorDialog() (+11 more)

### Community 67 - "OpenGluco Ecosystem"
Cohesion: 0.15
Nodes (13): 1. App Movil (`app-mobile`), 2. App Reloj (`app-wear`), 3. App Coche (`app-auto`), Caracteristicas Principales, Comandos Principales, Licencia, Modulos del Ecosistema, OpenGluco Ecosystem (+5 more)

### Community 68 - "PULL_REQUEST_TEMPLATE.md"
Cohesion: 0.40
Nodes (4): Descripcion del Cambio, Lista de Verificacion de Calidad y Cumplimiento, Modulos Modificados, Tipo de Cambio

### Community 69 - "TEST_READY.md"
Cohesion: 0.40
Nodes (4): 1. Executive Summary, 2. Test Suite Breakdown by Module, 3. Tier Coverage Matrix, 4. How to Run the Tests

### Community 70 - "Dossier de Cumplimiento Normativo y Respaldo Legal: OpenGluco Ecosystem"
Cohesion: 0.13
Nodes (13): 1. Resumen Ejecutivo del Dictamen Legal, 2.1 Permisos del Sistema Declarados en Manifiesto, 2.2 Auditoría de Almacenamiento y Cero Telemetría de Terceros, 2. Auditoría Técnica de Permisos, Accesos y Datos Registrados, 3.1 Derecho de Interoperabilidad e Ingeniería Inversa, 3.2 Titularidad del Paciente sobre sus Datos Biológicos y de Salud, 3.3 Reglamento Europeo de Datos (Data Act - Reglamento UE 2023/2854), 3.4 Derecho a la Portabilidad y Exención Doméstica (RGPD) (+5 more)

### Community 73 - "WearSettingsScreen"
Cohesion: 0.62
Nodes (4): CompactActionRow(), CompactLegalChip(), CompactSettingsRow(), WearSettingsScreen()

### Community 75 - "OpenGlucoRepository"
Cohesion: 0.22
Nodes (3): AuthExpiredException, NetworkException, OpenGlucoRepository

### Community 77 - "CgmCurveSmoother"
Cohesion: 0.33
Nodes (3): CgmCurveSmoother, CubicBezierSegment, 4. Decision Elegida

### Community 78 - "GlucoseAlarm"
Cohesion: 0.14
Nodes (9): AlarmEvaluator, AlarmEvaluatorTest, AlarmSerializationSyncTest, AlarmEvaluationResult, AlarmTriggerPayload, AlarmType, HIGH, LOW (+1 more)

### Community 79 - "WearUpdateDialog"
Cohesion: 0.21
Nodes (4): WatchOtaStatus, WearUpdateDialog(), ConnectedWatchNode, WearApkUpdateSender

### Community 85 - "ClinicalReportsCalculator.kt"
Cohesion: 0.05
Nodes (32): MetricColumn(), ReportsHubScreen(), ReportUnifiedSection(), TirCategoryRow(), DataCoherenceAndThemeTest, ClinicalReportsCalculator, UserSettings, ClinicalReportsCalculatorTest (+24 more)

### Community 86 - "AlarmCreationDialog"
Cohesion: 0.23
Nodes (9): AlarmConfigSection(), AlarmCreationDialog(), AlarmGroupSection(), AlarmSoundPickerSheet(), AlarmUnifiedRow(), ClinicalRangeSummaryStrip(), copyCustomAudioToInternalStorage(), getFileNameFromUri() (+1 more)

### Community 88 - "MetricPeriod"
Cohesion: 0.40
Nodes (5): MetricPeriod, DAY, MONTH, THREE_MONTHS, WEEK

### Community 89 - "WearDashboardViewModel.kt"
Cohesion: 0.15
Nodes (7): Error, Idle, Loading, Success, WearLoginUiState, WearLoginViewModel, withCustomDuration()

### Community 90 - "[ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion"
Cohesion: 0.29
Nodes (6): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 4. Decision Elegida, 5. Consecuencias y Compromisos (Trade-offs), [ADR-0002] Persistencia Local Acumulativa de 90 Dias con DataStore y Deduplicacion

### Community 91 - "InstallOutcome"
Cohesion: 0.33
Nodes (6): ChecksumMismatch, InstallOutcome, InvalidPackage, Launched, NeedsInstallPermission, SignatureMismatch

### Community 92 - "AlarmCooldown"
Cohesion: 0.20
Nodes (10): AlarmCooldown, MIN_1, MIN_10, MIN_15, MIN_2, MIN_3, MIN_30, MIN_4 (+2 more)

### Community 93 - "AlarmSeverity"
Cohesion: 0.14
Nodes (6): WearAlarmDismissReceiver, WearAlarmNotificationHelper, AlarmSeverity, ALERT, INFORMATIVE, URGENT

### Community 94 - "Sistema de Diseno: OpenGluco (Minimalista Clinico)"
Cohesion: 0.14
Nodes (13): 1. Filosofia y Estilo Visual, 2. Paleta de Colores Oficial, 3. Jerarquia y Distribucion Espacial en Wear OS, 4. Interactividad y Feedback Haptico, 5. Mapeo de Codigo Jetpack Compose, 6. Mencion a Abbott Laboratories y Marcas Registradas, A. Esferas Flotantes Superiores (`DualFloatingOrbs`), B. Grafica Sparkline + Badge de Sensor (+5 more)

### Community 95 - "[ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido"
Cohesion: 0.22
Nodes (8): 1. Contexto y Declaracion del Problema, 2. Factores Decisivos (Decision Drivers), 3. Opciones Consideradas, 5. Consecuencias y Compromisos (Trade-offs), 6. Reglas de Validacion y Cumplimiento (Enforcement), [ADR-0001] Adopcion de Arquitectura Multi-Modulo con Nucleo Limpio Compartido, Consecuencias Negativas / Riesgos Asumidos:, Consecuencias Positivas:

### Community 96 - "4.2 Invariantes de Seguridad Implementadas en OpenGluco:"
Cohesion: 0.32
Nodes (4): AutoClinicalSafetyTest, 4.1 Análisis bajo la Guía MDCG 2019-11 (Regla 11 del Anexo VIII MDR), 4.2 Invariantes de Seguridad Implementadas en OpenGluco:, 4. Clasificación Regulatoria de Dispositivos Médicos (MDR UE 2017/745 y FDA MDDS)

### Community 97 - "WatchUpdateUiStage"
Cohesion: 0.25
Nodes (8): WatchUpdateUiStage, AVAILABLE, CHECKING, DOWNLOADING, ERROR, INSTALLING, READY_TO_INSTALL, UP_TO_DATE

### Community 98 - "LegalNoticeType"
Cohesion: 0.33
Nodes (6): LegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS

### Community 99 - "MobileGlucoseChart"
Cohesion: 0.32
Nodes (5): clinicalStatusLabel(), DashboardHeroSection(), formatChartTime(), MobileGlucoseChart(), object@L2481

### Community 100 - "WidgetChartRenderer.kt"
Cohesion: 0.10
Nodes (4): GlucoseChartWidgetProvider, GlucoseCompactWidgetProvider, GlucoseWidgetUpdater, WidgetChartRenderer

### Community 101 - "WearLegalNoticeType"
Cohesion: 0.33
Nodes (6): WearLegalNoticeType, DELETE_CONFIRMATION, MEDICAL_DISCLAIMER, NONE, PRIVACY_GDPR, TRADEMARKS

### Community 109 - "WearPassiveLegalFooter"
Cohesion: 0.60
Nodes (3): WearLegalNoticeDialog(), WearLegalSectionBox(), WearPassiveLegalFooter()

### Community 111 - "app.js"
Cohesion: 0.17
Nodes (35): bindAutoEvents(), bindDashboardEvents(), bindLoginEvents(), bindQrEvents(), bindReportsEvents(), bindSettingsEvents(), bindWearEvents(), closeModal() (+27 more)

### Community 113 - "WearUpdatePromptActivity"
Cohesion: 0.18
Nodes (7): 0. Gate Previo, 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1), 2. Empaquetado y Verificacion Criptografica, 3. Git y Publicacion en GitHub Releases, 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS, OpenGluco Release Local y Wear OS OTA Runbook, WearUpdatePromptActivity

### Community 116 - "Descargos Legales y Regulatorios"
Cohesion: 0.50
Nodes (4): 1. Exencion de Dispositivo Medico (MDR UE 2017/745 y FDA MDDS 21 CFR 880.6310), 2. Aviso de Marcas y No Afiliacion, 3. Dossier de Conformidad Legal y Respaldo Normativo, Descargos Legales y Regulatorios

### Community 145 - "Seguridad y Cumplimiento Normativo"
Cohesion: 0.50
Nodes (4): Criptografia Hardware-Backed (AES-256-GCM), Privacidad y RGPD (Art. 9, 17 y 20), Red y Manifiesto, Seguridad y Cumplimiento Normativo

### Community 148 - "OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema"
Cohesion: 0.40
Nodes (4): Archivos, Novedades Principales, OpenGluco | Landing Page Interactiva 3D con Conmutador de Tema, Visualización

### Community 168 - "[ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis"
Cohesion: 0.50
Nodes (3): 1. Contexto y Declaracion del Problema, 2. Reglas Deterministas Forzadas, [ADR-0004] Blindaje Legal, Conformidad MDR/MDDS y Prohibicion Estricta de Emojis

### Community 174 - "write_adrs.js"
Cohesion: 0.33
Nodes (3): docsDir, fs, path

## Knowledge Gaps
- **256 isolated node(s):** `H24`, `H12`, `H8`, `H6`, `H2` (+251 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 558 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **85 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GlucoseMeasurement` connect `GlucoseMeasurement` to `UserPreferencesRepository`, `AlarmConfigSection.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `SensorInfo`, `GlucoseDashboardCarScreen.kt`, `WearDashboardScreen.kt`, `EmpiricalStressChallengeTest`, `E2ETier2BoundaryCornerCasesTest.kt`, `ConnectionItem`, `WearApkUpdateSender.kt`, `OpenGlucoRepository.kt`, `.generateCsv`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `UserPreferencesRepository.kt`, `LocalGlucoseDatabase.kt`, `GlucoseMonitorForegroundService.kt`, `.getReadingsBetween`, `.purgeAllLocalData`, `QrAuthHelper`, `E2ETier1FeatureCoverageTest`, `WearSurfaceUpdater`, `WearDashboardScreen`, `GlucoseUnit`, `OpenGlucoRepository`, `.getHistoricalReadingsList`, `CgmCurveSmoother`, `WearBluetoothSecurityTest`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `WearSurfaceUpdater.kt`, `WearDashboardViewModel.kt`, `MobileGlucoseChart`, `WidgetChartRenderer.kt`, `E2ETier4RealWorldScenariosTest.kt`, `EmpiricalStressChallengeTest.kt`, `ClinicalSparklineWithSensor`, `LocalGlucoseDatabaseTest`, `asserttrue`, `UnifiedSensorQualitySection`, `BaseResponse`, `ModelSanityTest.kt`?**
  _High betweenness centrality (0.175) - this node is a cross-community bridge._
- **Why does `UserPreferencesRepository` connect `UserPreferencesRepository` to `OpenGlucoRegion`, `.decrypt`, `AlarmConfigSection.kt`, `WearBluetoothRfcommService.kt`, `MobileDashboardScreen`, `KeystoreCryptoHelper`, `AlarmRepository`, `GlucoseDashboardCarScreen.kt`, `QrScannerScreen.kt`, `WearDashboardScreen.kt`, `MobileLoginScreen.kt`, `wear/MainActivity.kt`, `WearDashboardViewModel`, `LocalGlucoseDatabase`, `UserPreferencesRepository.kt`, `LocalGlucoseDatabase.kt`, `GlucoseMonitorForegroundService.kt`, `WearApkInstaller`, `.purgeAllLocalData`, `OpenGlucoProvider.kt`, `QrAuthHelper`, `WearSurfaceUpdater`, `GlucoseUnit`, `GlucoseEventMarker`, `WearSettingsScreen`, `.getHistoricalReadingsList`, `MobileDashboardScreen.kt`, `ClinicalReportsCalculator.kt`, `WearSurfaceUpdater.kt`, `WearDashboardViewModel.kt`, `WidgetChartRenderer.kt`?**
  _High betweenness centrality (0.133) - this node is a cross-community bridge._
- **Why does `QrAuthHelper` connect `QrAuthHelper` to `UserPreferencesRepository.kt`, `EmpiricalStressChallengeTest.kt`, `GlucoseDashboardCarScreen.kt`, `QrScannerScreen.kt`, `MobileDashboardScreen.kt`, `E2ETier2BoundaryCornerCasesTest.kt`, `GlucoseUnit`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Are the 27 inferred relationships involving `GlucoseMeasurement` (e.g. with `.testAggregateByTimeWindow_averagesCustomThreeMinuteClockBuckets()` and `.testAggregateByTimeWindow_deduplicatesAndHandlesTwoPointsInSameSlot()`) actually correct?**
  _`GlucoseMeasurement` has 27 INFERRED edges - model-reasoned connections that need verification._
- **Are the 16 inferred relationships involving `SensorInfo` (e.g. with `OpenGluco Ecosystem` and `Navegacion, Grafica, Dashboard y Contratos`) actually correct?**
  _`SensorInfo` has 16 INFERRED edges - model-reasoned connections that need verification._
- **What connects `H24`, `H12`, `H8` to the rest of the system?**
  _256 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MobileAlarmNotificationHelper` be split into smaller, more focused modules?**
  _Cohesion score 0.09246088193456614 - nodes in this community are weakly interconnected._