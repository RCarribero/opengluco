---
trigger: glob
globs: "**/app-auto/**/*.kt, **/app-auto/build.gradle.kts, **/app-auto/**/AndroidManifest.xml, **/app-auto/**/res/**/*.xml"
description: "Reglas de Android Auto (Car App Library): limite de 4 filas en PaneTemplate, descargo legal en conduccion y seguridad de red en app-auto."
---

# Reglas de Android Auto (`app-auto`)

- Limitar el `Pane` de `@app-auto/src/main/java/com/example/opengluco/auto/screen/GlucoseDashboardCarScreen.kt` a un maximo de 4 filas.
- Conservar exactas las constantes legales verificadas en tests: `LEGAL_DISCLAIMER_TITLE = "Visualizador pasivo no médico"` y `LEGAL_DISCLAIMER_SUBTEXT = "Uso informativo. Prohibido dosificar insulina en conducción."`.
- Mantener las etiquetas de lectura rapida sin emojis (`[Urgente]`, `[Alerta]`, `[Normal]`, `[Info]`) con umbrales dinamicos y hora 24h (`HH:mm`), verificadas en `@app-auto/src/test/java/com/example/opengluco/auto/AutoClinicalSafetyTest.kt`.
- Conservar `android:allowBackup="false"` y `android:networkSecurityConfig="@xml/network_security_config"` (`cleartextTrafficPermitted="false"` global, excepcion exclusiva para `127.0.0.1`/`localhost` y `<certificates src="system" />`) verificados en `@app-auto/src/test/java/com/example/opengluco/auto/AutoManifestAndSecurityTest.kt`.
- Mantener `app-auto` basado exclusivamente en `androidx.car.app:app` (sin Compose ni dependencias de movil/reloj) y con `applicationId = "com.example.opengluco.auto"`.
