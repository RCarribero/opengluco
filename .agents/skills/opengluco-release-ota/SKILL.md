---
name: opengluco-release-ota
description: >-
  Runbook operativo para compilar y firmar localmente los APKs de OpenGluco (CN=OpenGluco),
  verificar firmas con apksigner, publicar GitHub Releases con gh.cmd y desplegar o auditar
  actualizaciones OTA en relojes Wear OS (Android 14-16 / SDK 36) mediante ADB inalambrico.
  Activar solo cuando el usuario solicite publicar una version, compilar release o actualizar/auditar un reloj.
---

# OpenGluco Release Local y Wear OS OTA Runbook

## 0. Gate Previo
Antes de tocar versiones o compilar:
1. Verificar si el usuario pidio alguna auditoria, comprobacion o modificacion previa y completarla primero.
2. Confirmar el numero de version (`versionName`) y el siguiente `versionCode` en:
   - `app-mobile/build.gradle.kts`
   - `app-wear/build.gradle.kts`
   - `app-auto/build.gradle.kts`

## 1. Tests Unitarios y Compilacion Firmada Local (Windows PowerShell 5.1)
- Propiedades locales del keystore (fuera del repositorio; nunca imprimir ni commitear):
  - `C:\Users\rcarr\.gemini\antigravity\scratch\opengluco\keystore.properties`
  - Fallback keystore: `C:\Users\rcarr\.android\opengluco-release.jks`
- Cargar silenciosamente en variables de entorno `OPENGLUCO_KEYSTORE_PATH`, `OPENGLUCO_KEYSTORE_PASSWORD`, `OPENGLUCO_KEY_ALIAS` y `OPENGLUCO_KEY_PASSWORD` (validar solo con `Test-Path` y `.Length`, nunca mostrar valores).
- Ejecutar en orden:
  1. `.\gradlew testDebugUnitTest --no-daemon` (100% en verde en los 6 modulos).
  2. `.\gradlew assembleRelease --no-daemon`.
- En Windows PowerShell 5.1: encadenar con `;` comprobando `$LASTEXITCODE` (no usar `&&`/`||`), y usar `Get-ChildItem -Recurse` en lugar de globs `**`.

## 2. Empaquetado y Verificacion Criptografica
1. Copiar los 3 APKs firmados a `releases/vX.Y.Z/` respetando los nombres exactos esperados por `AppUpdateRepository`:
   - `OpenGluco-Mobile-vX.Y.Z.apk`
   - `OpenGluco-Wear-vX.Y.Z.apk`
   - `OpenGluco-Auto-vX.Y.Z.apk`
2. Verificar los 3 APKs con:
   `C:\Users\rcarr\AppData\Local\Android\Sdk\build-tools\34.0.0\apksigner.bat verify --print-certs <apk>`
   Confirmar DN `CN=OpenGluco, OU=Mobile, O=OpenGluco, L=Madrid, ST=Madrid, C=ES` y certificado SHA-256 `088e972fbaec715fa6fc4e1236a24328b9ac8d31857c966deec2446010883ee0`.
3. Calcular el digest SHA-256 de cada APK con `Get-FileHash -Algorithm SHA256`.

## 3. Git y Publicacion en GitHub Releases
1. Ejecutar `graphify update .` tras los cambios finales.
2. Inspeccionar `git status -sb` y usar `git add -u` (mas rutas nuevas explicitas) para NO incluir la carpeta de backup `graphify-out/YYYY-MM-DD/`.
3. En un comando `git` independiente (nunca en la misma linea que `gh`):
   `git commit -m "Release vX.Y.Z - ..."; git tag -a vX.Y.Z -m "OpenGluco vX.Y.Z"; git push origin main --tags`
4. Escribir las notas de la release en UTF-8 en un archivo temporal (`scratch/release_notes_vX.Y.Z.md`) sin emojis, con tabla de SHA-256, atribucion nominativa a Abbott Laboratories y descargo MDR/MDDS.
5. Publicar con el launcher del plugin `github` usando `--notes-file` (evita errores de escape de backticks en PowerShell):
   `& "<path-to-github-skill>\scripts\gh.cmd" release create vX.Y.Z -R RCarribero/opengluco --title "OpenGluco vX.Y.Z" --notes-file <file> <3-apks>`

## 4. Despliegue por ADB Inalambrico y Auditoria OTA en Wear OS
1. **Descubrimiento mDNS en sesiones no-daemon:** En Windows, cada sesion de consola puede reiniciar el demonio `adb` y mDNS (`_adb-tls-connect._tcp`) tarda ~1-2 s en descubrir el reloj. Ejecutar SIEMPRE `& $adb start-server; & $adb wait-for-device` dentro de la **misma** invocacion antes de `install` o `shell`.
2. **Migracion desde firma debug antigua (`<= v1.2.9` -> `v1.3.0+`):**
   - Intentar primero `adb -s <serial> install -r OpenGluco-Wear-vX.Y.Z.apk`.
   - Si falla con `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, desinstalar (`adb -s <serial> uninstall com.example.opengluco`), instalar limpiamente e informar al usuario de que debera revincular el reloj una unica vez por QR.
3. **Permiso OTA unico en Wear OS:**
   - Ejecutar `adb -s <serial> shell appops set com.example.opengluco REQUEST_INSTALL_PACKAGES allow`.
   - Verificar con `appops get com.example.opengluco REQUEST_INSTALL_PACKAGES` (`allow`) y `dumpsys package com.example.opengluco` (`versionCode` y `versionName`).
4. **Checklist arquitectonico OTA Wear OS (Android 14-16 / SDK 36):**
   - `PATH_OTA_PING` -> `PONG:<versionName>:<versionCode>:<canInstall>` para diagnostico previo en `WearUpdateDialog`.
   - Metadatos `PATH_OTA_META` guardados con `.commit()` sincrono + reintento al abrir `PATH_OTA_APK` + `PARTIAL_WAKE_LOCK` acotado.
   - `PackageInstaller` ejecutado en `Dispatchers.IO` (`USER_ACTION_NOT_REQUIRED` en API 31+) con confirmacion `STATUS_PENDING_USER_ACTION` delegada a `WearUpdatePromptActivity` (`singleTop`, inmune a BAL), notificacion de respaldo y pildora directa en Dashboard y Ajustes del reloj.
