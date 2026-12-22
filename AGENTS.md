# MulTiEmu-Lan

## Objetivo
Multiemulador multiplataforma (Kotlin Multiplatform) sobre cores libretro, enfocado en multijugador LAN.
Objetivo inicial: Android.

MulTiEmu-Lan es un proyecto personal y no comercial, con código fuente público y vocación de software libre. RetroArch es una referencia para el modelo de frontend con cores libretro. Cada core y biblioteca conserva sus propios términos de licencia.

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

## Estado actual

- **Funciona**: NES local con FCEUmm, probado en un Android real. La app incluye vídeo, audio, controles multitáctiles e importación privada desde `.nes`, `.zip` y `.rar`.
- **Implementado en LAN**: salas con descubrimiento NSD e IP manual, compatibilidad de app, core y ROM, lockstep TCP para dos jugadores, detección de desincronización y reconexión a la última sala con la ROM local.
- **Validación parcial**: NES en LAN funcionó entre un teléfono Android y un emulador, según la prueba reportada. La validación de 30 minutos continuos sin cortes ni desincronización entre dos teléfonos Android reales sigue pendiente, al igual que los casos instrumentados de RAR4 y RAR5 en teléfono.
- **Problemas conocidos**: el APK actual incluye FCEUmm solo para ARM64.
- **Siguiente paso**: probar el descubrimiento, la conexión por IP, la reconexión y una partida de 30 minutos entre dos teléfonos ARM64, incluyendo una desconexión provocada.

## Preparación de la etapa 3 — SNES local y LAN

- Mantener NSD, conexión por IP y lockstep TCP comunes a ambas consolas. Separar el protocolo y la sesión de los perfiles de consola, que definen core, extensiones y controles. Verificar consola, core y ROM al conectar y conservar el juego NES existente.
- Admitir `.sfc` y `.smc` sueltos y dentro de ZIP o RAR. Reutilizar los límites de extracción, el almacenamiento privado y el selector cuando haya varias ROMs.
- Añadir X, Y, L y R con multitáctil junto a los controles existentes. Adaptar el vídeo y los controles al espacio disponible en vertical, horizontal y ventanas redimensionables. Comprobar áreas táctiles, insets y que se pueda pulsar una dirección y varios botones a la vez.
- Validar el core elegido para `arm64-v8a` y `x86_64`, con versiones del core compatibles y una prueba de determinismo entre ABI antes de validar LAN. El protocolo actual compara el hash del binario del core. Para cruzar ABI, identificarlos por una revisión y configuración comunes verificables, sin quitar la comprobación periódica del estado.
- Elegir el core y revisar la distribución antes de integrarlo. El repositorio no declara una licencia general en un archivo `LICENSE`. [Snes9x](https://github.com/snes9xgit/snes9x/blob/master/LICENSE) restringe el uso comercial. [bsnes](https://docs.libretro.com/library/bsnes/) y [Mesen](https://github.com/libretro/MesenCE) son candidatos GPLv3. Verificar la revisión del port, las dos ABI y la compatibilidad de la distribución conjunta con FCEUmm antes de elegir.
- Tras completar la validación de NES LAN y acordar el core, verificar primero SNES local en Android real. Luego probar SNES LAN con controles de ambos jugadores, rechazo de versiones o ROMs incompatibles y 30 minutos continuos sin cortes ni desincronización.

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
3. Actualizar «Estado actual» y el prompt de la etapa en cada PR. Revisar git status y git diff, y hacer commit solo de la tarea.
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

## Releases

- Crear una release solo si el usuario la solicita.
- Reutilizar el APK únicamente si corresponde al commit y a la versión que se publican. Si no corresponde, compilarlo según «Compilación rápida».

## Prompts

### Retomar

> Lee `AGENTS.md`. Revisa `git status`, las ramas y los PR abiertos.
> Resume qué funciona, qué queda pendiente y qué bloqueos hay.
> Propón un plan breve antes de cambiar nada.

### Nueva función

> Lee AGENTS.md. Parte de main actualizado y crea una rama feat/... para esta función. Impleméntala, verifica el resultado según «Compilación rápida» y abre el PR hacia main siguiendo el flujo por tarea.

### Corregir error

> Lee AGENTS.md. Parte de main actualizado y crea una rama con prefijo fix/. Reproduce el error, explica la causa, corrígelo y verifica que el caso original funciona. Aplica «Compilación rápida» y sigue el flujo por tarea.

### Release

> Lee AGENTS.md y sigue la sección «Releases». Comprueba que el APK corresponde al commit y a la versión que se va a publicar. Si hace falta compilarlo, aplica «Compilación rápida».

### Etapa actual — NES en LAN

> Lee AGENTS.md y retoma NES en LAN. En dos Android ARM64 con la misma ROM, prueba descubrimiento NSD, conexión por IP, reconexión y ambos controles. Verifica el rechazo de ROMs distintas y una desconexión provocada. Juega al menos 30 minutos continuos sin cortes ni desincronización. Registra qué se validó y qué quedó pendiente en el PR. La prueba entre teléfono y emulador ya está registrada. Tras completar los 30 minutos entre dos teléfonos reales y acordar el core, sigue «Preparación de la etapa 3 — SNES local y LAN».

## Licencias de cores y librerías
- `me.zhanghai.android.libarchive:library:1.1.6`: [Apache-2.0 para el enlace Java/JNI](https://central.sonatype.com/artifact/me.zhanghai.android.libarchive/library). El motor nativo usa principalmente [BSD-2-Clause, con excepciones por archivo](https://github.com/libarchive/libarchive/blob/master/COPYING).
- `dev.kotlinds:libretro-kmp:0.1.2`: Apache-2.0, según el POM del artefacto y el [repositorio](https://github.com/kotlinds/libretro-kmp).
- `FCEUmm` (`libfceumm_libretro_android.so`): GPLv2 (libretro / FCEUX).
