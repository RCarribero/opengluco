---
trigger: glob
globs: "**/app-wear/**/*.kt, **/app-wear/build.gradle.kts, **/app-wear/**/AndroidManifest.xml"
description: "Reglas de Wear OS: Lienzo OLED, tamano de APK, Complications, Tiles, DataLayer y OTA en app-wear."
---

# Reglas de Wear OS (`app-wear`)

## Tamano de APK y Dependencias (`app-wear/build.gradle.kts`)
- Prohibido añadir `androidx.compose.material:material-icons-extended` en `app-wear` (infla ~35 MB de DEX y degrada la OTA Bluetooth; verificado en `@app-wear/src/test/java/com/example/opengluco/wear/ui/settings/WearSettingsAndDashboardContractTest.kt`).
- Usar `material-icons-core` o drawables vectoriales propios en `res/drawable/`.
- Mantener `packaging { dex { useLegacyPackaging = true } }` y `androidx.fragment:fragment-ktx` en `app-wear/build.gradle.kts`.
- Usar las APIs de Compose for Wear OS Material3 (`androidx.wear.compose:compose-material3`), no el BOM de movil.

## Interfaz OLED Circular e Interactividad
- Usar los tokens de `@app-wear/src/main/java/com/example/opengluco/wear/ui/theme/Color.kt` sobre `ClinicalBackground` (`ClinicalMint`, `ClinicalLowCoral`, `ClinicalUrgentCrimson`, `ClinicalHighAmber`, `ClinicalVeryHighOrange`, `ClinicalArcticCyan`; referencia visual en `@DESIGN_SYSTEM.md`).
- Preservar los tokens `ClinicalBackground`, `ClinicalSurfaceOrb` y `ClinicalSurfaceBorder` requeridos por los tests de contrato.
- Mantener la jerarquia Lienzo Unificado: halo ambiental dinamico, hero de glucosa + tendencia, sparkline multicolor con cotas Y y pildora `Sensor: Xd`.
- Hidratar hero, sensor y paciente sincronamente en 0 ms desde `opengluco_instant_cache`.
- Preservar los toques hapticos en glucosa (modal de estadisticas del dia en `mg/dL` y `mmol/L`), tendencia y `Sensor: Xd`.
- Mantener el boton `"Buscar actualización"` (`MODE_CHECK_AND_UPDATE`) en Ajustes del reloj.

## Manifest, Complications, Tiles y OTA Wear OS
- Declarar `android.support.wearable.complications.ACTION_COMPLICATION_UPDATE_REQUEST` en `GlucoseComplicationService` (`@app-wear/src/main/java/com/example/opengluco/wear/complication/GlucoseComplicationService.kt`), nunca `BIND_COMPLICATION_DATA_SOURCE`.
- Conservar tipos `SHORT_TEXT,RANGED_VALUE,LONG_TEXT`, icono `@drawable/ic_complication_glucose` y titulo `"OpenGluco"` en `GlucoseComplicationService`.
- Declarar `androidx.wear.tiles.action.BIND_TILE_PROVIDER` para `GlucoseTileService` en `AndroidManifest.xml`.
- Declarar `MESSAGE_RECEIVED` y `CHANNEL_EVENT` para `WearableListenerService` y mantener el emparejamiento `/opengluco_auth_sync`, sin declarar nunca `BIND_LISTENER_INTENT`.
- Anunciar `DIRECT_HTTPS` y manejar `PATH_OTA_DIRECT_URL` (`downloadAndVerifyDirectApk`) en `@app-wear/src/main/java/com/example/opengluco/wear/service/WearAuthMessageListenerService.kt` y `@app-wear/src/main/java/com/example/opengluco/wear/updater/WearApkInstaller.kt`.
- Delegar transferencias Bluetooth a `channelClient.receiveFile(...)` con verificacion en `onInputClosed`.
- Delegar `STATUS_PENDING_USER_ACTION` a `@app-wear/src/main/java/com/example/opengluco/wear/updater/WearUpdatePromptActivity.kt` (`singleTop`, inmune a BAL).
