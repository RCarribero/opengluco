---
trigger: model_decision
description: Directrices visuales Lienzo Unificado, Compose BOM 2024.06.00, navegacion BackHandler, hidratacion 0 ms e invariantes de calculo clinico para app-mobile, app-wear y core:data.
---

# Reglas de Interfaz y Estandares Clinicos: OpenGluco Ecosystem

Este documento establece las pautas maestras y restricciones obligatorias para el desarrollo en todos los modulos (`app-mobile`, `app-wear`, `app-auto`, `core`).

---

## 1. Paleta de Colores y Tokens Clinicos Oficiales

| Estado Clinico | Rango de Glucosa | Codigo HEX | Nombre del Token |
| :--- | :--- | :--- | :--- |
| **En Rango (Normal)** | `70 - 180 mg/dL` | `#4ADE80` | `PrimaryMint` |
| **Bajo (Hipoglucemia)** | `56 - 69 mg/dL` | `#F87171` | `LowCoral` |
| **Urgente Bajo** | `<= 55 mg/dL` | `#EF4444` | `UrgentCrimson` |
| **Alto (Hiperglucemia)** | `181 - 249 mg/dL` | `#FBBF24` | `HighAmber` |
| **Muy Alto** | `>= 250 mg/dL` | `#FB923C` | `TangerineWarning` |
| **Acento Secundario** | Info / Enlaces / Sync | `#38BDF8` | `ArcticCyan` |

### Superficies OLED y Lienzo Unificado
- **Fondo Wear OS y Modo Oscuro Movil:** Negro puro `#000000` (ahorro de bateria AMOLED).
- **Superficies Sutiles y Divisores:** `surfaceSubtle` (`#0D1017` oscuro / `#F6F8F4` claro), `surfaceElevated` (`#161B24` / `#ECF1E8`) y `hairlineDivider` (`#1A202B` / `#E5EBE0`).
- **Tokens Legacy Compatibles:** Esferas/Orbs `#1E232D` y tarjetas `#161A22` con borde `#2D3748` (preservados para tests de contrato).

---

## 2. Directrices de Interfaz Movil (`app-mobile`)

1. **TopAppBar Limpia:**
   - La barra superior solo debe contener la informacion del paciente, el boton de refresco y el boton de engranaje (Ajustes).
   - Los botones de **"Vincular"** y **"Cerrar Sesion"** deben ubicarse exclusivamente dentro de Ajustes (`MobileSettingsScreen` / `SettingsDialog`), nunca sueltos en la vista principal ni en botones flotantes inferiores.
2. **Grafica Continua con Scrubber:**
   - La vista inicial por defecto es `8h` (`DashboardTimeframe.H8`), dentro del selector `1h / 2h / 6h / 8h / 12h / 24h`.
   - Debe incluir numeros de nivel de glucosa en el eje Y y una bolita indicadora en la curva (por defecto en el punto mas reciente con halo verde menta `#4ADE80`).
   - Al tocar o arrastrar el dedo horizontalmente (`pointerInput`), debe trazar una linea vertical discontinua y desplegar un **pop-up flotante** con la hora exacta (`HH:mm`), el valor de glucosa y su etiqueta clinica.
3. **Formato de Horas:**
   - Siempre formatear horas en **formato 24h (`HH:mm`)** evitando desfases con la hora real de la medicion.
4. **Flechas de Tendencia:**
   - Usar caracteres ASCII o simbolos vectoriales estandar (`->`, `^`, `v` o `→`, `↑`, `↓`, `↗`, `↘`).
5. **Prohibicion de Emojis:**
   - Queda estrictamente prohibido el uso de emojis en interfaces, textos, botones, avisos y documentacion.
6. **Autenticacion (Login):**
   - El campo de contrasena debe contar siempre con boton de alternancia para ver/ocultar contrasena (icono de ojo interactivo).
7. **Edge-to-Edge 100% y Compose BOM `2024.06.00` (Material3 `1.2.1`):**
   - El fondo `#000000` (oscuro) / `#FFFFFF` (claro) y el halo radial superior deben renderizarse edge-to-edge detras de la barra de estado/notch (`shortEdges` en `themes.xml` + `enableEdgeToEdge()`, aplicando `statusBarsPadding()` unicamente al contenido interactivo).
   - No usar `DropdownMenu` por defecto de Material3 `1.2.1` para menus desplegables clinicos (ignora `shape`/`containerColor`/`border` y renderiza cajas grises de `4dp`). Usar `Popup(properties = PopupProperties(focusable = true))` con `Surface(shape = RoundedCornerShape(22.dp))`, y para hojas o pantallas de notas y modales usar `Dialog(properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false))` con `imePadding()`, `statusBarsPadding()` y `navigationBarsPadding()`.
8. **Navegacion del Sistema (`BackHandler`) e Hidratacion Instantanea (0 ms):**
   - Toda subpantalla o vista superpuesta (`Informes -> Ajustes -> Dashboard`) debe registrar `BackHandler` para retroceder escalonadamente y salir de la app unicamente desde el Dashboard.
   - Hero de glucosa, `SensorInfo` (dias restantes) y paciente activo deben hidratarse sincronamente (0 ms) desde `opengluco_instant_cache` en Movil y Wear OS; nunca bloquear con un spinner cuando existan datos cacheados.

---

## 3. Directrices Wear OS (`app-wear`)

1. **Jerarquia Visual (Lienzo Unificado Circular OLED):**
   - Halo ambiental radial superior sobre `#000000` teñido dinamicamente segun el nivel de glucosa actual.
   - Zona Hero superior: cifra protagonista de glucosa junto a la flecha de tendencia y etiqueta de estado clinico.
   - Zona media: **Sparkline continua multicolor** con cotas numericas objetivo en el eje Y y pildora compacta de **dias restantes del sensor** (`Sensor: Xd`).
2. **Interactividad Haptica:**
   - Toque en la cifra de glucosa: Abre dialogo modal con estadisticas del dia (Promedio, Minimo, Maximo) con soporte `mg/dL` y `mmol/L`.
   - Toque en la flecha o etiqueta de tendencia: Muestra el detalle de tendencia actual.
   - Toque en `Sensor: Xd`: Abre el detalle del sensor (dias restantes, S/N, modelo y estado).
3. **Integracion con el Sistema:**
   - Mantener soporte para Complicaciones (`GlucoseComplicationService`), Mosaicos/Tiles (`GlucoseTileService`), sincronizacion por Bluetooth / Wearable DataLayer (`/opengluco_auth_sync`) y acceso directo a actualizacion OTA pendiente cuando exista un APK verificado en cache.

---

## 4. Persistencia, Telemetria Historica e Invariantes de Calculo (`core:data` & `core:model`)

1. **Ventana de Retencion de 90 Dias:**
   - Dado que la API de Abbott solo devuelve las ultimas 24h por peticion, `UserPreferencesRepository` debe persistir y acumular todas las lecturas recibidas durante los ultimos **90 dias**.
2. **Calculo de Metricas (`Dia`, `Semana`, `Mes`, `3 Meses`):**
   - El Maximo, Minimo, Media y Porcentaje en Rango (TIR %) deben calcularse sobre el conjunto total de datos acumulados localmente, garantizando el registro fidedigno de picos pasados.
   - El TIR del Dashboard utiliza el rango personalizado del usuario (`targetLow..targetHigh`), mientras que los Informes Clinicos ATTD mantienen el estandar `70-180 mg/dL`.
   - En periodos parciales (`7d`, `30d`, `90d`), mantener visibles las estadisticas calculadas acompanadas del aviso discreto `"Basado en X de Y dias disponibles"`.
   - La tarjeta de Calidad de Datos en Ajustes debe alimentarse con la ventana completa de 14 dias (`qualityReadings14d`), no solo con las 48h de la grafica.
3. **Sincronizacion en Tiempo Real y Precision Numerica:**
   - La ultima medicion en vivo debe unificarse automaticamente al final de los bloques historicos de la grafica.
   - Aplicar consistentemente los 5 niveles cromaticos clinicos (`<=55`, `56..low-1`, `low..high`, `high+1..249`, `>=250`) en Movil y Wear OS (respetando la prioridad de alarmas configuradas).
   - Redondear siempre con `.roundToInt()` (nunca truncar con `.toInt()`) y soportar `mmol/L` en todos los modales de estadisticas.
   - Preservar la formula testeada de `SensorInfo.getRemainingDays()` (`ClinicalModelsTest`); el calentamiento (`warmup`) solo se suma en `getFormattedExpirationDate()`.

---

## 5. Invariantes de Telemetria y Formateo

1. **Deduplicacion Estricta y Promedio Visual de 10 Minutos:**
   - Toda nueva lectura recibida por polling o refresco manual debe insertarse con deduplicacion por timestamp (`epochMs`), manteniendo el 100% de las lecturas reales minuto a minuto en SQLite para metricas, TIR, informes y alarmas.
   - Para evitar dientes de sierra por micro-oscilaciones minuto a minuto, las graficas de movil, widget y reloj agrupan las lecturas en ventanas fijas alineadas al reloj de 10 minutos mediante `CgmCurveSmoother.aggregateByTimeWindow` (`DEFAULT_CHART_WINDOW_MS`, media aritmetica por ventana, preservando exacta la ultima lectura en vivo para coincidir con el hero) junto con interpolacion visual Catmull-Rom.
2. **Coincidencia Exacta de Horas:**
   - La hora mostrada en la bolita (scrubber), en el pop-up flotante y en el badge de ultima actualizacion debe coincidir exactamente con el timestamp emitido por el sensor en formato 24h (`HH:mm`).
