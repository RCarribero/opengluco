---
trigger: glob
globs: "**/app-mobile/**/*.kt, **/app-mobile/build.gradle.kts, **/app-mobile/**/AndroidManifest.xml, **/app-mobile/**/res/**/*.xml"
description: "Reglas de UI Lienzo Unificado, Compose BOM 2024.06.00, responsive, BackHandler, graficas y OTA movil en app-mobile."
---

# Reglas de Interfaz Movil (`app-mobile`)

## Tokens Clinicos y Lienzo Unificado
- Usar los tokens semanticos de `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/theme/Color.kt` via `ClinicalTheme.colors` (modo oscuro por defecto sobre `DarkBackground`; referencia visual en `@DESIGN_SYSTEM.md`).
- Preservar los tokens y alias verificados por contrato en `Color.kt`: `DarkBackground`, `DarkSurfaceOrb`, `DarkSurfaceCard`, `DarkSurfaceBorder`, `surfaceSubtle`, `surfaceElevated` y `hairlineDivider`.
- Aplicar los 5 niveles clinicos (`<=55` `DarkUrgentCrimson`, `56..low-1` `DarkLowCoral`, `low..high` `DarkMint`, `high+1..249` `DarkHighAmber`, `>=250` `DarkVeryHighOrange`, acento `DarkArcticCyan`) respetando la prioridad de alarmas en `getGlucoseValueColor`.

## Compose BOM `2024.06.00` (Material3 `1.2.1`) y Diseno Responsive
- No introducir APIs posteriores a Material3 `1.2.1` (Compose BOM `2024.06.00`).
- No usar `DropdownMenu` por defecto en menus clinicos (ignora `shape`, `containerColor` y `border` en Material3 `1.2.1`); usar `Popup(properties = PopupProperties(focusable = true))` con `Surface(shape = RoundedCornerShape(22.dp))`.
- Usar `Dialog(properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false))` con `imePadding()`, `statusBarsPadding()` y `navigationBarsPadding()` para hojas y modales.
- Mantener el techo de escala tipografica en `LocalDensity` (`coerceIn(MIN_APP_FONT_SCALE, MAX_APP_FONT_SCALE)`) en `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/theme/Theme.kt`.
- Reutilizar los componentes adaptativos de `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/components/ResponsiveClinicalComponents.kt`.
- Nunca fijar `.height(48.dp)` ni `.height(50.dp)` en botones de accion bajo `app-mobile/.../ui/` (validado por `@app-mobile/src/test/java/com/example/opengluco/mobile/DataCoherenceAndThemeTest.kt`).
- Mantener renderizado edge-to-edge (`shortEdges` en `@app-mobile/src/main/res/values/themes.xml` + `enableEdgeToEdge()`), aplicando `statusBarsPadding()` solo al contenido interactivo.

## Navegacion, Grafica, Dashboard y Contratos
- Limitar la `TopAppBar` a informacion del paciente, refresco y engranaje de Ajustes; mantener "Vincular" y "Cerrar Sesion" exclusivamente en `MobileSettingsScreen` (`@app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/MobileDashboardScreen.kt`).
- Registrar `BackHandler` en toda subpantalla (`Informes -> Ajustes -> Dashboard`).
- Hidratar hero, `SensorInfo` y paciente sincronamente en 0 ms desde `opengluco_instant_cache` sin bloquear con spinner cuando exista cache.
- Mantener `DashboardTimeframe.H8` (`8h`) como timeframe inicial dentro de `1h/2h/6h/8h/12h/24h` y suavizado mediante `CgmCurveSmoother.aggregateByTimeWindow(..., DEFAULT_CHART_WINDOW_MS)`.
- Mostrar en el scrubber tactil la hora `HH:mm` exacta emitida por el sensor y el aviso `"Basado en X de Y dias disponibles"` en periodos parciales.
- Alimentar la tarjeta de Calidad de Datos con `qualityReadings14d` (ventana de 14 dias, no 48h).
- Mantener alternancia ver/ocultar contrasena en `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/auth/MobileLoginScreen.kt`.
- Conservar el pie pasivo y textos legales verificados en `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/components/LegalComplianceComponents.kt` (`"Descargo de Responsabilidad Médica"`, boton `"Cerrar"`, `"Autorizar"` en QR).
- Nunca declarar el permiso inexistente `BIND_LISTENER_INTENT` en `AndroidManifest.xml`.
- Mantener `DIRECT_HTTPS` (`PATH_OTA_DIRECT_URL`) y la espera de `PATH_OTA_STATUS` sin `delay(500L)` con cierre forzado en `@app-mobile/src/main/java/com/example/opengluco/mobile/updater/WearApkUpdateSender.kt` y `@app-mobile/src/main/java/com/example/opengluco/mobile/ui/dashboard/components/WearUpdateDialog.kt`.
