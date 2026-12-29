---
trigger: model_decision
description: Guardrails obligatorios para compilar, firmar, etiquetar y publicar releases locales de OpenGluco bajo demanda.
---

# Protocolo de Publicacion y Actualizaciones OTA (Bajo Demanda)

Esta regla aplica unicamente cuando el usuario solicita compilar, publicar una release o desplegar actualizaciones en dispositivos.

## Guardrails Obligatorios
- **Ejecucion Bajo Demanda Exclusiva:** Nunca disparar compilaciones ni publicaciones en segundo plano ni utilizar GitHub Actions. Toda la compilacion es local y a coste cero.
- **Gate de Revision Previa:** Si el usuario solicita primero revisar, auditar o modificar algo antes de subir la version, completar y verificar esos cambios ANTES de incrementar `versionCode`/`versionName`, compilar APKs o hacer push.
- **Firma Oficial Obligatoria (`v1.3.0+`):** Compilar siempre con `.\gradlew assembleRelease --no-daemon` firmado con el certificado oficial `CN=OpenGluco` y verificar los 3 APKs con `apksigner verify --print-certs`. Nunca publicar APKs `debug`.
- **Higiene de Secretos y Git:** Nunca imprimir ni commitear `keystore.properties` ni contraseñas/tokens. Nunca ejecutar `git add .` (evitar incluir `graphify-out/YYYY-MM-DD/`); usar `git add -u` mas rutas nuevas explicitas.
- **Nombres de Artefactos Contractuales (`AppUpdateRepository`):**
  - `OpenGluco-Mobile-vX.Y.Z.apk`
  - `OpenGluco-Wear-vX.Y.Z.apk`
  - `OpenGluco-Auto-vX.Y.Z.apk`
- **Invariantes del Proyecto:** Conservar formato 24h, tokens clinicos, cero emojis, atribucion nominativa a Abbott Laboratories y descargo MDR/MDDS.
- **Procedimiento Operativo:** Consultar la skill `.agents/skills/opengluco-release-ota/SKILL.md` para la carga segura del keystore, verificacion SHA-256, publicacion en GitHub con `gh.cmd --notes-file` y despliegue/OTA en Wear OS por ADB inalambrico.
