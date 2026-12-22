# MulTiEmu-Lan

## Objetivo
Multiemulador multiplataforma (Kotlin Multiplatform) sobre cores libretro, enfocado en multijugador LAN.
Objetivo inicial: Android.

## Arquitectura
- `:shared`: módulo KMP (`com.android.kotlin.multiplatform.library`).
  - `commonMain`: lógica compartida e interfaces puras (sin exponer tipos de `libretro-kmp`).
  - `androidMain`: integración con `dev.kotlinds:libretro-kmp` e implementación de cores (FCEUmm, etc.).
- `:app`: aplicación Android (`com.android.application`), UI, entrada táctil, audio, vídeo y almacenamiento.

## Etapas
1. **NES** (FCEUmm local: carga de ROM, vídeo, audio, controles táctiles).
2. **NES en LAN (lockstep)** (sincronización determinista; probar 30 minutos seguidos sin cortes).
3. **SNES**
4. **GB / GBC**
5. **GBA**
6. **DS**

> No avanzar de etapa sin haber probado la anterior en dispositivo real. En etapas LAN, validar al menos 30 minutos continuos sin cortes.

## Comandos de compilación y prueba
- Compilar debug: `./gradlew assembleDebug` (en Windows: `.\gradlew.bat assembleDebug`)
- Ejecutar tests unitarios: `./gradlew test` (en Windows: `.\gradlew.bat test`)
- Limpiar build: `./gradlew clean`

## Reglas
- **No inventar APIs**: inspeccionar siempre las APIs reales de las librerías instaladas antes de usarlas.
- **Cambios pequeños**: iterar en pasos concretos y verificables.
- **Etapa local**: importar una ROM desde `.nes`, `.zip` o `.rar` desde el selector de Android. Probar vídeo, audio y dos botones simultáneos en un dispositivo ARM64. La ROM se copia al almacenamiento privado.
- **Hilo único para el core**: crear, usar y cerrar el core libretro en el mismo hilo dedicado.
- **Contenido prohibido en el repositorio**: no subir ROMs, BIOS ni claves (`keystore.properties`, `local.properties`).
- **Licencias**: registrar la licencia de cada core y librería utilizada.

Flujo por tarea:
1. Partir de main actualizado y crear una rama (feat/... o fix/...).
2. Aplicar la sección «Compilación rápida». Si falla la compilación o alguna prueba, no subir y avisarme.
3. Revisar git status y git diff, y hacer commit solo de la tarea.
4. Push de la rama y gh pr create hacia main, indicando qué cambió,
   qué se probó y qué falta probar en el teléfono.
5. No aprobar ni fusionar el PR: lo hago yo en la web.
Nunca hacer push directo a main, usar --force, subir ROMs, BIOS, claves
o local.properties, ni crear releases sin que yo lo pida.

## Compilación rápida
- Cambios solo de documentación (.md): no compilar ni probar.
- Cambios de código: compilar y probar una vez, al final de la tarea.
- No repetir si el código y la configuración no cambiaron desde la
  última compilación y pruebas correctas; indicarlo en el PR.
- En releases, reutilizar el APK solo si corresponde al commit y a la
  versión que se publica; si no, compilar.

## Licencias de cores y librerías
- `me.zhanghai.android.libarchive:library:1.1.6`: [Apache-2.0 para el enlace Java/JNI](https://central.sonatype.com/artifact/me.zhanghai.android.libarchive/library). El motor nativo usa principalmente [BSD-2-Clause, con excepciones por archivo](https://github.com/libarchive/libarchive/blob/master/COPYING).
- `dev.kotlinds:libretro-kmp:0.1.2`: Apache-2.0, según el POM del artefacto y el [repositorio](https://github.com/kotlinds/libretro-kmp).
- `FCEUmm` (`libfceumm_libretro_android.so`): GPLv2 (libretro / FCEUX).
