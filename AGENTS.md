# Reglas de Proyecto: OpenGluco Ecosystem

Guia maestra de desarrollo para el ecosistema OpenGluco (`app-mobile`, `app-wear`, `app-auto`, `core`).

## 1. Directrices de Interfaz y Tokens Clinicos
- **Fondo OLED:** `#000000` en Wear OS y modo oscuro de la app movil.
- **Tokens de Glucosa:**
  - En Rango (70 - 180 mg/dL): `#4ADE80` (PrimaryMint)
  - Hipoglucemia / Bajo (56 - 69 mg/dL): `#F87171` (LowCoral)
  - Urgente Bajo (<= 55 mg/dL): `#EF4444` (UrgentCrimson)
  - Hiperglucemia / Alto (181 - 249 mg/dL): `#FBBF24` (HighAmber)
  - Muy Alto (>= 250 mg/dL): `#FB923C` (TangerineWarning)
- **Horas:** Siempre en formato 24 horas (`HH:mm`).
- **Flechas:** Usar siempre simbolos de texto estandar (`->`, `^`, `v` o caracteres vectoriales limpios `→`, `↑`, `↓`, `↗`, `↘`).
- **Prohibicion de Emojis:** Esta estrictamente prohibido el uso de emojis en cualquier parte del codigo, interfaz, mensajes o documentacion.

## 2. App Movil (`app-mobile`)
- Sistema visual **Lienzo Unificado + Sombreado Clinico Dinamico** (halo radial superior reactivo al nivel de glucosa sobre `#000000` OLED o modo claro).
- Cobertura 100% edge-to-edge detras de la barra de estado/notch (`shortEdges` + `enableEdgeToEdge()`, pintando el halo radial antes de `statusBarsPadding()`).
- Bajo Compose BOM `2024.06.00` (Material3 `1.2.1`), no usar `DropdownMenu` por defecto para menus desplegables clinicos (impone fondo/esquinas grises de `4dp`): usar `Popup` personalizado o `Dialog(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)` con `Surface` redondeada (`22-28dp`) sobre paleta OLED/clara.
- Navegacion del sistema: toda subpantalla o vista superpuesta (`Informes -> Ajustes -> Dashboard`) debe registrar `BackHandler` para retroceder sin cerrar la app inesperadamente.
- La barra superior (`TopAppBar`) solo debe incluir paciente, refresco y engranaje de Ajustes.
- Los botones "Vincular" y "Cerrar Sesion" residen exclusivamente dentro de Ajustes (`MobileSettingsScreen` / `SettingsDialog`).
- La grafica abre por defecto en `8h` (`DashboardTimeframe.H8`, con selector directo `1h / 2h / 6h / 8h / 12h / 24h`), agrupa lecturas en ventanas alineadas de 10 minutos (`CgmCurveSmoother.aggregateByTimeWindow` / `DEFAULT_CHART_WINDOW_MS`, preservando exacta la ultima lectura en vivo) para evitar dientes de sierra y suaviza visualmente con Catmull-Rom, manteniendo en SQLite el 100% de las lecturas reales minuto a minuto deduplicadas para metricas, TIR, informes y alarmas; incluye eje Y numerico, bolita interactiva (scrubber), linea guia vertical y pop-up flotante clinico con hora (`HH:mm`) y valor.

## 3. App Reloj (`app-wear`)
- Sistema visual **Lienzo Unificado Circular OLED (`#000000`)** con sombreado ambiental radial dinamico segun nivel de glucosa, cifra hero y flecha interactivas con feedback tactil.
- Sparkline continua multicolor con numeros objetivo en el eje Y y pildora compacta de dias restantes de sensor (`Sensor: Xd`).
- Soporte para Tiles (`GlucoseTileService`), Complicaciones (`GlucoseComplicationService`) y sincronizacion Bluetooth por DataLayer.

## 4. Persistencia y Datos (`core:data`)
- Almacenamiento local persistente acumulativo de 90 dias en `UserPreferencesRepository`.
- Hidratacion instantanea (0 ms) al arrancar en movil y reloj mediante cache sincrono (`opengluco_instant_cache`) para glucosa hero, `SensorInfo` y paciente activo; nunca bloquear con spinner si hay cache valido.
- Las metricas de periodos (`1d`, `7d`, `30d`, `90d`) se calculan sobre todo el historico guardado: TIR del Dashboard con rango objetivo personalizado (`targetLow..targetHigh`), Informes ATTD con estandar `70-180 mg/dL`, redondeo `.roundToInt()` y aviso discreto en periodos parciales.
- Sincronizacion continua de la ultima medicion en vivo con la grafica historica.

## 5. Invariantes de Telemetria y Formato
- Deduplicacion obligatoria por timestamp (`epochMs`) en cada insercion local.
- Sincronizacion exacta en 24h (`HH:mm`) entre la hora del sensor, la bolita (scrubber) y el badge de ultima actualizacion.

## 6. Mencion a Abbott Laboratories y Blindaje Legal
- **Uso Legítimo Nominativo:** Todas las referencias a marcas (*FreeStyle, Libre, LibreLink, LibreLinkUp, LibreView*) deben atribuirse formalmente como marcas registradas de **Abbott Laboratories / Abbott Diabetes Care Inc.**
- **No Afiliacion:** Debe declararse explícitamente la ausencia de afiliación, patrocinio o respaldo oficial de Abbott Laboratories.
- **Exención Médica (MDR/MDDS):** Prohibición absoluta de funciones de cálculo de bolos o dosificación de insulina.
- **Respaldo Legal:** Las comunicaciones con el backend de LibreView están respaldadas por el Art. 100.3 TRLPI (interoperabilidad) y el Reglamento UE 2023/2854 (Data Act).

## 7. Arquitectura y Grafo de Conocimiento (Graphify)
- **Consulta Obligatoria al Añadir Módulos o Funcionalidades:** Antes de incorporar nuevos módulos, pantallas, servicios o flujos en el ecosistema, se debe consultar primero el grafo de conocimiento (`graphify query "<feature/modulo>"`, `graphify explain "<concepto>"` o `graphify path "<origen>" "<destino>"`).
- **Objetivo:** Identificar dependencias existentes, modelos y repositorios compartidos (`core:model`, `core:data`, `core:network`), y asegurar la consistencia entre `app-mobile`, `app-wear` y `app-auto` sin introducir duplicidades ni código acoplado.
- **Actualización Continua:** Tras finalizar modificaciones de código, ejecutar `graphify update .` para mantener el grafo sincronizado.

## 8. Protocolo de Publicación y Actualizaciones OTA (Bajo Demanda)
- **Ejecución Únicamente Bajo Petición Explícita:** El asistente de IA NUNCA debe ejecutar procesos automáticos de compilación o publicación en segundo plano ni utilizar GitHub Actions para evitar costes o consumos no deseados.
- **Gate de Revisión Previa:** Si el usuario solicita primero una auditoría, comprobación o modificación antes de publicar, se debe completar y verificar dicha revisión ANTES de incrementar versiones, compilar APKs o subir tags/releases.
- **Flujo Guiado Bajo Demanda:** Cuando el usuario pida publicar una versión:
  1. Confirmar número de versión (`versionName`) y notas de la versión.
  2. Actualizar versiones en `build.gradle.kts` de `app-mobile`, `app-wear` y `app-auto`.
  3. Ejecutar tests locales (`.\gradlew testDebugUnitTest`).
  4. Compilar APKs locales firmados (`.\gradlew assembleRelease`).
  5. Empaquetar, verificar firma con `apksigner` y organizar los APKs en `releases/vX.Y.Z/`.
  6. Crear commit y tag de Git en local y sincronizar.
  7. Publicar la release con los APKs adjuntos.


