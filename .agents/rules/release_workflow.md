---
trigger: model_decision
description: "Guardrails obligatorios para compilar APKs release, firmar, verificar con apksigner, etiquetar y publicar releases locales o desplegar OTA en dispositivos."
---

# Protocolo de Publicacion Local y OTA (Bajo Demanda)

Aplica unicamente cuando el usuario solicita compilar release, publicar una version o desplegar/auditar OTA en dispositivos.

- **Gate de revision previa:** Completar y verificar cualquier auditoria o cambio solicitado antes de subir `versionCode`/`versionName` en los 3 `build.gradle.kts` (`app-mobile`, `app-wear`, `app-auto`), compilar o hacer push.
- **Suite y compilacion local (`CN=OpenGluco`):** Ejecutar `.\gradlew testDebugUnitTest --no-daemon` (100% verde en los 6 modulos) antes de `.\gradlew assembleRelease --no-daemon`.
- **Trampa de firma silenciosa:** Si faltan `keystore.properties` o las variables `OPENGLUCO_KEYSTORE_*`, `assembleRelease` compila APKs sin firmar sin fallar; cargar el keystore silenciosamente y verificar siempre los 3 APKs con `apksigner verify --print-certs` (nunca publicar APKs `debug` ni sin firma).
- **Nombres contractuales (`AppUpdateRepository`):** Empaquetar en `releases/vX.Y.Z/` exactamente como `OpenGluco-Mobile-vX.Y.Z.apk`, `OpenGluco-Wear-vX.Y.Z.apk` y `OpenGluco-Auto-vX.Y.Z.apk`.
- **Workflows y scripts legacy prohibidos para releases:** No usar `@tools/publicar_actualizacion.ps1` (nombres de APK obsoletos, omite `versionCode` y ejecuta `git add .`) ni depender de `@.github/workflows/ci.yml` o `@.github/workflows/release.yml` (se dispara con tags `v*`).
- **Cierre Git y notas:** Ejecutar `graphify update .`, revisar `git status -sb` y usar `git add -u` mas rutas nuevas explicitas (nunca `git add .`). Redactar notas de release en UTF-8 sin emojis, con tabla SHA-256, atribucion a Abbott Laboratories y descargo MDR/MDDS.
- **Runbook operativo:** Seguir `@.agents/skills/opengluco-release-ota/SKILL.md` para rutas del keystore, publicacion con `gh.cmd --notes-file` y despliegue ADB inalambrico en Wear OS.
