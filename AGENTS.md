# OpenGluco Ecosystem

Visualizador CGM pasivo secundario (MDR UE 2017/745 / FDA MDDS) para LibreLinkUp de Abbott Laboratories en Kotlin/Android (requiere JDK 17 en entorno local).

| Módulo | Ruta | Rol | Test aislado |
| :--- | :--- | :--- | :--- |
| `:core:model` | `core/model` | Modelos CGM, `SensorInfo`, suavizado y fechas | `.\gradlew :core:model:testDebugUnitTest` |
| `:core:network` | `core/network` | Cliente Retrofit/OkHttp e interceptor Abbott | `.\gradlew :core:network:testDebugUnitTest` |
| `:core:data` | `core/data` | SQLite 90d, DataStore, informes, alarmas y OTA | `.\gradlew :core:data:testDebugUnitTest` |
| `:app-mobile` | `app-mobile` | App Compose móvil, QR, widget y emisor OTA | `.\gradlew :app-mobile:testDebugUnitTest` |
| `:app-wear` | `app-wear` | App Wear OS, Complication, Tile y receptor OTA | `.\gradlew :app-wear:testDebugUnitTest` |
| `:app-auto` | `app-auto` | App Android Auto (Car App Library) | `.\gradlew :app-auto:testDebugUnitTest` |

Las reglas por módulo viven en `.agents/rules/*.md` (`core-clinical.md`, `mobile-ui.md`, `wear-os.md`, `android-auto.md`, `release_workflow.md`).

## Comandos de Referencia

Usa siempre el wrapper `.\gradlew` (PowerShell) o `./gradlew` (Unix), nunca un `gradle` global. En Windows PowerShell 5.1 encadena comandos con `;` comprobando `$LASTEXITCODE` (no `&&`/`||`).

- Build debug: `.\gradlew assembleDebug --no-daemon`
- Suite unitaria completa (6 módulos): `.\gradlew testDebugUnitTest --no-daemon`
- Test aislado (clase o método): `.\gradlew :<modulo>:testDebugUnitTest --tests "com.example.opengluco.<paquete>.<Clase>.<metodo>" --no-daemon`
- Verificación estática: no hay `ktlint`/`detekt` configurados y `lint` tiene `abortOnError = false` y `checkReleaseBuilds = false`; los contratos de seguridad, tema, manifest y texto legal se validan mediante `testDebugUnitTest`.
- Grafo de conocimiento (AST local): `graphify query "<consulta>"`, `graphify explain "<concepto>"`, `graphify path "<A>" "<B>"`, y `graphify update .`.

## Arquitectura e Invariantes Universales

- **Consulta Graphify obligatoria:** Antes de añadir módulos, pantallas, servicios o flujos, consulta `graphify-out/graph.json` vía `graphify query`/`explain`/`path` para reutilizar `core:*` y mantener paridad entre apps.
- **Actualización de Graphify acotada:** Ejecuta `graphify update .` tras cambios estructurales (nuevos archivos, clases o flujos) o al cierre de una tarea/commit, no en cada micro-edición.
- **Cero emojis y tono clínico:** Prohibido usar emojis en código, UI, notificaciones, descargos, documentación, notas de release, tests o respuestas al usuario. Usa flechas estándar (`→`, `↑`, `↓`, `↗`, `↘` o `->`, `^`, `v`), Material Icons y etiquetas formales (`[Urgente]`, `[Alerta]`, `[Normal]`, `[Info]`). Evita frases genéricas como `"pulsa el tick"`, `"Aviso Médico Importante"` o `"Entendido"`.
- **Límite regulatorio MDR/MDDS:** Visualizador pasivo exclusivamente informativo. Prohibido introducir calculadoras de bolos, dosis de insulina, ratios de carbohidratos o factores de sensibilidad (los tests bloquean identificadores como `calculateBolus`, `bolusCalculator`, `insulinDose`, `carbRatio`, `sensitivityFactor`, `suggestedUnits`, `dosisInsulina`). Conservar atribución nominativa a Abbott Laboratories y descargo MDR/MDDS.
- **Seguridad y privacidad local-first:** Mantener `android:allowBackup="false"`, `android:networkSecurityConfig="@xml/network_security_config"` (sin tráfico en claro salvo `127.0.0.1`/`localhost`) y cero servidores intermediarios.
- **Identificadores y hora:** `app-mobile` y `app-wear` deben compartir `applicationId = "com.example.opengluco"` para Wearable DataLayer (`app-auto` usa `com.example.opengluco.auto`). Formatear horas siempre en 24h (`HH:mm`).

## Acciones Prohibidas y Trampas

- **Releases solo bajo demanda:** Nunca ejecutar `assembleRelease`, subir versiones, crear tags ni usar workflows/scripts legacy de release sin petición explícita; para publicar, seguir `@.agents/rules/release_workflow.md`.
- **Higiene de secretos:** Nunca imprimir ni commitear `keystore.properties`, archivos keystore ni contraseñas/tokens.
- **Backups de Graphify:** `graphify update .` crea carpetas `graphify-out/YYYY-MM-DD/` no trackeadas. Nunca ejecutar `git add .`; usa `git add -u` más rutas nuevas explícitas.

## Lectura Progresiva

Lee estos documentos únicamente cuando trabajes en el área indicada:

- `@docs/LIBRELINK_API_ENDPOINTS.md` — Endpoints, cabeceras y respuestas de LibreView / LibreLinkUp.
- `@DESIGN_SYSTEM.md` — Referencia visual y paleta oficial (Lienzo Unificado).
- `@LEGAL_COMPLIANCE_DOSSIER.md` — Requisitos legales MDR/FDA MDDS, RGPD Art. 9/17 y marcas de Abbott.
- `@TEST_INFRA.md` — Matriz de niveles de prueba y cobertura por funcionalidad.
- `@.agents/skills/opengluco-release-ota/SKILL.md` — Runbook paso a paso de firma local, publicación GitHub y ADB/OTA Wear OS.
