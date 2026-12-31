---
trigger: glob
globs: "**/core/**/*.kt"
description: "API Abbott/LibreLinkUp, persistencia SQLite 90d vs DataStore, calculo clinico ATTD, suavizado CGM y parseo de fechas en core:*."
---

# Reglas Core: Red, Persistencia y Calculo Clinico

## API Abbott / LibreLinkUp (`core:network` y `core:data`)
- Conservar en `@core/network/src/main/java/com/example/opengluco/core/network/OpenGlucoInterceptor.kt` las cabeceras obligatorias: `product: llu.android`, `version: 4.16.0`, `Authorization: Bearer` y `account-id` (SHA-256 hexadecimal).
- Mantener `HttpLoggingInterceptor.Level.NONE` en `@core/data/src/main/java/com/example/opengluco/core/data/OpenGlucoRepository.kt` para no exponer tokens ni datos sanitarios en logs.
- Preservar la auto-redireccion regional (`redirect == true` -> `OpenGlucoRegion`) en `OpenGlucoRepository.kt`.
- Mantener el mapeo `status == 2` y HTTP `401`/`403` -> `AuthExpiredException` en `OpenGlucoRepository.kt`.
- Parsear siempre los timestamps de Abbott con `@core/model/src/main/java/com/example/opengluco/core/model/FastDateParser.kt` (ISO UTC, ISO sin `Z`, US 12h AM/PM y formatos europeos); nunca usar `substring(0, 10)` ni `SimpleDateFormat` ad-hoc.

## Persistencia Local: SQLite vs DataStore (`core:data`)
- Almacenar las lecturas historicas de glucosa (retencion de 90 dias, clave primaria `(patient_id, epoch_ms)`) y los eventos cifrados en SQLite WAL (`@core/data/src/main/java/com/example/opengluco/core/data/LocalGlucoseDatabase.kt`), nunca en DataStore.
- Conservar el 100% de las lecturas reales minuto a minuto en SQLite para metricas, TIR, informes y alarmas (la API de Abbott solo entrega 24h por peticion).
- Usar `UserPreferencesRepository` (`@core/data/src/main/java/com/example/opengluco/core/data/UserPreferencesRepository.kt`) solo para ajustes DataStore (`opengluco_cgm_prefs`, por defecto `isDarkMode = true` y `sensorDurationDays = 15`).
- Mantener el cache sincrono `opengluco_instant_cache` (SharedPreferences) en `UserPreferencesRepository.kt` para hidratacion 0 ms de hero, sensor y paciente activo.

## Calculo Clinico, Sensor, Suavizado y OTA (`core:model` y `core:data`)
- Redondear siempre valores enteros con `.roundToInt()`, nunca truncar con `.toInt()`.
- Soportar conversion `mmol/L` (`value / 18.0182`, `Locale.US`, 1 decimal) en modelos y estadisticas.
- Mantener el estandar ATTD `70-180 mg/dL` en `@core/data/src/main/java/com/example/opengluco/core/data/ClinicalReportsCalculator.kt`; reservar el rango personalizado (`targetLow..targetHigh`) para el TIR del Dashboard.
- Preservar en `@core/model/src/main/java/com/example/opengluco/core/model/OpenGlucoModels.kt` la formula de `SensorInfo.getRemainingDays()` verificada en `@core/model/src/test/java/com/example/opengluco/core/model/ClinicalModelsTest.kt` (el `warmup` solo se suma en `getFormattedExpirationDate()`).
- Usar `CgmCurveSmoother.aggregateByTimeWindow` con `DEFAULT_CHART_WINDOW_MS` (ventanas fijas de 10 min alineadas al reloj, preservando exacta la ultima lectura en vivo) en `@core/model/src/main/java/com/example/opengluco/core/model/CgmCurveSmoother.kt`.
- Validar siempre los hosts HTTPS permitidos (`isAllowedGitHubUrl`), el filtrado de assets por modulo (`Mobile`, `Wear`, `Auto`) y el digest SHA-256 en `@core/data/src/main/java/com/example/opengluco/core/data/AppUpdateRepository.kt`.
