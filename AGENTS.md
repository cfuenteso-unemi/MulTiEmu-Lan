# MulTiEmu-Lan

## Objetivo
Multiemulador multiplataforma (Kotlin Multiplatform) sobre cores libretro, enfocado en multijugador LAN.
Objetivo inicial: Android.

MulTiEmu-Lan es un proyecto personal y no comercial, con código fuente público. El código propio se publica bajo [GPLv3](LICENSE.md). RetroArch es una referencia para el modelo de frontend con cores libretro. Cada core y biblioteca conserva sus propios términos de licencia.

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

> Con un solo teléfono, se permite implementar el gestor de cores y SNES local mientras queda pendiente NES LAN en dos teléfonos reales. La prueba de 30 minutos entre teléfono y emulador es complementaria. Se permite implementar y probar SNES LAN mientras la validación final de 30 minutos continuos de NES LAN entre dos teléfonos reales sigue pendiente.

## Estado actual

- **Escritorio** (`:desktopApp`, Compose Desktop + libretro-kmp con JNA): misma identidad visual que Android (ondas, tema por consola, tarjetas con portadas y dock), carpeta propia con la misma estructura que Android (`emulators/<consola>/roms, saves, covers…`), menú rápido con pausa, teclado y mandos Xbox (XInput) y genéricos Bluetooth/USB (API de joystick de Windows, botones configurables; Start+Select abre el menú), audio a 48 kHz y partidas locales. Los cores de Windows x64 se descargan del Buildbot a `%APPDATA%\MulTiEmu-Lan\cores` con pantalla Cores (instalar, actualizar, borrar y ver licencia; Snes9x y mGBA solo se descargan a petición del usuario) y con verificación de la firma RACSIG01 del Buildbot al descargar y en cada arranque (`verifyCores=false` en settings.properties la desactiva). LAN de NES y SNES por IP, con botón "2ª ventana" para probar en un solo PC por 127.0.0.1 (proceso aparte) (crear sala o unirse, puerto 35420, anfitrión P1); descubrimiento de salas por mDNS (JmDNS, mismos servicios y atributos que el NSD de Android) y, a la vez, por baliza UDP de broadcast en el puerto 35421 (`RoomBeacon` en `:engine`, usada también por Android) para redes que bloquean multicast; sincronización por rollback en NES y SNES (los botones propios actúan al instante, los del otro jugador se predicen y se corrigen con estados guardados; LAN_PROTOCOL 2, el mismo en PC y Android); audio GBA en LAN con cola adaptable (±0,5 %, objetivo 80 ms) en PC y Android, registro de cada sesión en `emulators/<consola>/logs`, frecuencia de audio GBA medida en vivo (32768 o 65536 Hz), GBA por cable virtual de mGBA (`GbaLink` y `GbaMultiPak`; `desktop-native/build-gba-bridge.ps1` compila `multiemu_mgba_sio.dll` en Windows con MinGW y mGBA de `C:\dev\mgba`); Unión inalámbrica con gpSP (adaptador inalámbrico de GBA; `desktop-native/build-gpsp-bridge.ps1` compila `multiemu_gpsp_rfu.dll`, solo intérprete en Windows). La interfaz compartida (tema, fondo de ondas, botones) vive en el módulo `:ui` (Compose Multiplatform) y las dos apps la usan. Ejecutar: `.\gradlew.bat :desktopApp:run`.

- **Módulos**: `:engine` (JVM puro, mismos paquetes `com.multiemulan.shared`) contiene el protocolo LAN de NES/SNES y de GBA (cable `GbaLink`/`GbaMultiPak`, inalámbrico `GbaWireless`/`GpspRfu`), la interfaz `SioLog`, el catálogo de cores y las interfaces de sesión. `:shared` conserva lo que depende de Android. Es la base de la versión de PC. En `:engine` no se usa `internal`, porque `:shared` lo consume.

- **Protocolo LAN**: `LAN_PROTOCOL` (`NesLockstep.kt`, commonMain) sustituye al `versionCode` en el intercambio de identidad para poder jugar entre plataformas. Súbelo cuando cambie el formato de red o la simulación. El hash del core solo se exige igual si ambos lados tienen la misma ABI; la versión del core siempre.

- **GBA inalámbrico (gpSP, experimental, sin probar)**. Puente nativo `gpsp_rfu_jni.c` que compila gpSP (`-PgpspSource`) como `libmultiemu_gpsp_rfu.so` y atiende la interfaz netpacket de libretro, que libretro-kmp no ofrece. Emula el Conector inalámbrico de GBA para la sala Unión; el cable sigue en mGBA. Sesión `GpspSession` + `GbaWireless`, botón «Unión» en el dock (solo con ROM GBA) y servicio `_multiemu-gba-rfu._tcp`; probado en dos teléfonos; admite «Reconectar · Unión»; sin pausa ni estados guardados (romperían el enlace). gpSP es GPLv2 o posterior en la mayoría de archivos, pero `libretro.c` y otros no traen cabecera: compatibilidad con GPLv3 sin confirmar, solo uso personal y sin release. `gpsp_rfu_jni.c` es GPL-2.0-or-later porque se compila junto con gpSP en una sola biblioteca.

- **GBA LAN, desincronización (sin probar en dos equipos)**. Cada 300 fotogramas ambos teléfonos guardan el estado de las dos GBA emuladas en orden P1, P2 desde mgba_sio_jni.c (`GbaSio.state`, ABI 7) y se envían un resumen por GBA dentro del paquete de fotograma. Si difiere, la sesión se detiene e indica P1 o P2. Falta descartar falsos positivos entre el núcleo principal y el par.

- **GBA LAN, ROM idéntica (sin probar en dos equipos)**. Tras negociar SIO, cada extremo envía el SHA-256 de su .gba y rechaza la sala si difiere. El saludo GBA pasa a la versión 9.

- **v0.10.1 (código 11)**. `CoreProfile` guarda preferencias con prefijos `nes_`, `snes_` y `gba_`. Ajustes y el menú rápido controlan proporción de vídeo, orientación, filtro píxel/suave, tamaño y opacidad del mando, distribución J/K, modo PCM/silencio y frecuencia por consola. La frecuencia se aplica al abrir la sesión. La salida valida el mínimo de AudioTrack, prueba 48000/44100 Hz si hace falta y redondea al fotograma PCM16 estéreo de cuatro bytes. A 32768 Hz, 100 ms requieren 13108 bytes alineados. La cola y la precarga del audio siguen en 250 y 60 ms.
- **Biblioteca**. El inicio combina copias privadas en `emulators/<consola>/roms/` con archivos del directorio SAF correspondiente. Al abrir una ROM externa se registra una copia privada. La píldora Todas/GBA/SNES/NES filtra el conteo y las tarjetas. La migración recupera los archivos activos y la última ROM LAN que aún existan. El botón de portadas procesa el filtro visible, limpia etiquetas y busca títulos y alias en `Named_Boxarts` de Libretro Thumbnails. Guarda las imágenes en `covers/` por consola con respaldo en caché privada.

- **SNES LAN v0.9.0**. Medición reportada en ambos jugadores: `droppedSamples=0/0`, `partialWrites=0/0`, 1,00–1,01 s por ventana de 60 fotogramas.
- **v0.10.0 (código 10)**. El dock ocupa su propia fila dentro del área segura. El inicio anima las ondas y solicita portadas de Libretro Thumbnails fuera del hilo de interfaz. El teclado y el táctil comparten la máscara local, con retención de pulsaciones breves hasta el siguiente muestreo. El jugador anfitrión conserva P1 y el invitado P2.
- **Organización LAN**. `lan/core` contiene el canal TCP, NSD, tiempos RTT/jitter y métricas. `lan/snes` contiene el protocolo lockstep, su adelanto de entradas y el mapeo libretro compartido con NES. SNES anuncia `_multiemu-snes._tcp`. NES conserva `_multiemu._tcp`.
- **GBA**. mGBA es una descarga opcional firmada del Buildbot. Acepta ROMs .gba sueltas, ZIP y RAR, con A/B y L/R. `lan/gba` anuncia `_multiemu-gba._tcp`, comprueba la conexión de dos extremos y define colas de transferencias por jugador. Cada extremo envía y verifica una palabra de diagnóstico a través de las colas tras el saludo. La conexión se cierra al terminar la comprobación. Para intercambiar o combatir en Pokémon falta exponer mediante JNI los eventos de inicio y fin de transferencia de mGBA, modo SIO, reloj y ciclos, y aplicar al registro serie las palabras del otro jugador con sincronización de tiempo emulado. La API Android de libretro-kmp 0.1.2 expone RAM y estados, pero carece de esos callbacks.
- **Almacenamiento**. Ajustes permite elegir una carpeta SAF persistente. Se crean `emulators/{nes,snes,gba}/{roms,saves,savestates,backups,bios,cache,covers,shaders}`. Las ROMs importadas siguen teniendo una copia privada. En juego local se carga la RAM de batería desde el .sav o .srm del mismo nombre, se guarda al pausar o salir y se conservan cinco respaldos por archivo modificado. El menú permite guardar y cargar un savestate. Las BIOS del árbol se preparan en un directorio privado legible por el core. Sin árbol se usa almacenamiento privado y las portadas quedan en cacheDir/covers. Las sesiones lockstep conservan sus directorios temporales aislados.

- **SNES LAN v0.8.0, medición final reportada**. P1/P2 registraron `droppedSamples=0/0` y un ritmo aproximado de 1,005 s por 60 fotogramas.
- **v0.9.0 (código 9)**. Inicio con mosaicos, ondas y accesos a salas, ROMs, IP y ajustes. Juego inmersivo con controles superpuestos en horizontal, menú rápido, opacidad ajustable y teclado físico para el jugador local. El menú pausa el juego local. En LAN la sesión continúa con los botones liberados.

- **Paso 1, v0.6.0 (código 6)**. NES y SNES comparten el hilo del core, intercambio TCP por fotograma y retardo fijo de dos fotogramas. AudioTrack usa PCM estéreo con escritura no bloqueante y descarta las muestras que no caben. El estado se serializa y compara mediante SHA-256 al inicio y cada 300 fotogramas. En ese punto cada jugador mide un eco TCP de aplicación en el mismo socket (incluye la atención del otro hilo). Jitter es la diferencia absoluta entre dos RTT consecutivos. «Ver métricas» activa la línea RTT | Jitter | D | Underruns. D es la espera media de lectura de entradas de los últimos 60 fotogramas, en ms. `adb logcat -s LanMetrics:I` muestra además consola, jugador, fotograma, espera máxima de la ventana, duración de saveState y SHA-256 del último control, escrituras parciales (incluidas las de cero muestras) y muestras descartadas acumuladas. Los underruns son el contador de AudioTrack de la sesión.
- **Verificación de v0.6.0**. `assembleDebug test :shared:testAndroidHostTest` pasó en una sola ejecución (40 s). El overlay y los contadores quedan pendientes de validación en una partida real.
- **Paso 1 medido en SNES LAN**. Hotspot de 2–3 ms, 7080 fotogramas. P1/P2 acumularon 496/387 underruns. Con D de 0,5–1,5 ms casi no crecían; con D de 6–12 ms y máximos de 15–63 ms se disparaban. Las escrituras parciales y muestras perdidas se concentraron antes del fotograma 60 (10/10500 y 2/1970). Desde 3000→3060 se observaron ventanas de 1,28 s y RTT P2 de 224–241 ms frente a 3–13 ms en P1. Guardar tardó 1–8 ms y SHA-256 0,6–8,9 ms. TCP_NODELAY ya estaba activo. La barrera de hash y dos ecos en serie detenían al core. Falta medir cuánto del parón eliminan los cambios.
- **Paso 2, v0.7.0 (código 7)**. Lectura y escritura TCP dedicadas con mensajes de entrada numerada, ping/pong y hash por fotograma de control. Cada emisor programa entradas de 2 a 8 fotogramas por adelantado según RTT y jitter, sin predecir entradas remotas. El core espera solo entradas pendientes durante el juego. Guarda y copia el estado cada 300 fotogramas desde el inicial; un trabajador de baja prioridad calcula SHA-256. La comparación asíncrona detiene la sesión si diverge. Audio PCM estéreo usa una cola de 250 ms, arranque con 60 ms y consumidor AudioTrack con escritura bloqueante. D conserva su unidad y ventana originales; delayFrames registra el adelanto de entradas. Repetir la prueba SNES en el mismo hotspot y comparar ventanas de 60 fotogramas, ambos RTT, esperas y contadores desde el arranque.

- **Verificación de v0.7.0**. La ejecución única de assembleDebug, test y :shared:testAndroidHostTest pasó en 19 s. La prueba TCP local de dos pares cubre entradas numeradas y controles de estado; queda pendiente medir audio y RTT en ambos dispositivos.

- **SNES LAN v0.7.0, hotspot**. En ambos equipos, 3000→3060 volvieron a durar aproximadamente 1,00 s. A 7080 fotogramas, los underruns P1/P2 pasaron de 496/387 a 39/66. A 10140 llegaron a 126/136. partialWrites fue 0/0 y P2 tuvo cero droppedSamples. P1 registró 11702 muestras descartadas al arrancar en la primera sesión y 16052→16830 en la segunda, luego estables. El adelanto oscilaba entre 2 y 3–4. Tras el pico en 6360 (RTT 228 ms, waitMaxMs 183–236 ms) bajó enseguida. Hubo incrementos simultáneos de underruns en 7680–7740, 8160–8220 y 9420–9480, incluso con D de 0,03–0,07 ms en P2.
- **Paso 3, v0.8.0 (código 8)**. Cada eco actualiza medias exponenciales de RTT y jitter (peso 1/4). El adelanto sube con los picos y baja un fotograma tras cinco ecos consecutivos con margen. El mínimo es tres cuando el jitter suavizado alcanza un cuarto de fotograma. Al llenarse la cola PCM el productor espera espacio. El consumidor precarga AudioTrack antes de iniciar la reproducción. Pendiente medir el efecto sobre el arranque, el ritmo de emulación y los underruns en ambos dispositivos.

- **Funciona**: NES local con FCEUmm, probado en un Android real. La app incluye vídeo, audio, controles multitáctiles e importación privada desde `.nes`, `.zip` y `.rar`.
- **Implementado en LAN**: salas con descubrimiento NSD e IP manual, compatibilidad de app, core y ROM, lockstep TCP para dos jugadores, detección de desincronización y reconexión a la última sala con la ROM local.
- **Validación parcial**: NES en LAN funcionó entre un teléfono Android y un emulador, según la prueba reportada. La validación de 30 minutos continuos sin cortes ni desincronización entre dos teléfonos Android reales sigue pendiente, al igual que los casos instrumentados de RAR4 y RAR5 en teléfono.
- **Problemas conocidos**: FCEUmm incluido solo funciona en ARM64. La variante x86_64 permite SNES local mediante descarga de Snes9x; usa traducción ARM con el APK ARM64 para probar NES en el AVD.
- **Etapa 3**: Gestor de cores y SNES local implementados con Snes9x opcional, descarga manual y firma del Buildbot. Verificados en un AVD x86_64 la descarga firmada y el arranque local sin red con una ROM sintética. Pendiente validar audio y controles con una ROM de prueba en un teléfono ARM64. NES y SNES ofrecen un menú al elegir ROM y comparten las salas LAN y el lockstep. La validación de SNES LAN entre dispositivos queda pendiente.
- **Siguiente paso**: ejecutar la prueba mixta de 30 minutos y validar SNES local. La sesión de NES LAN entre dos teléfonos ARM64 sigue pendiente.

## Prueba complementaria de NES LAN — teléfono y emulador

1. Usa el mismo APK en ambos equipos y abre la misma ROM con soporte para dos jugadores. En un AVD x86_64 con traducción ARM, usa el APK ARM64 de NES o instala el APK combinado con `adb install --abi arm64-v8a -r app-debug.apk` para que FCEUmm quede disponible en el AVD.
2. Crea la sala en el teléfono. Únete desde el emulador por NSD si aparece o por la IP del teléfono, con el teléfono y el PC en la misma red. Confirma que el anfitrión es P1 y el invitado P2.
3. Cronometra 30 minutos desde que ambos muestran imagen. Usa ambos mandos, incluidos botones simultáneos. Anota la duración, interrupciones, tirones, cortes de audio, controles que dejen de responder y cualquier mensaje o número de fotograma de desincronización.
4. Después del tramo continuo, provoca una desconexión y prueba el aviso y la reconexión. Registra el resultado como «teléfono + emulador», junto con modelo, Android, versión de la app y configuración del AVD. La prueba entre dos teléfonos reales sigue pendiente.

## Preparación de la etapa 3 — SNES local y LAN

- Mantener NSD, conexión por IP y lockstep TCP comunes a ambas consolas. Separar el protocolo y la sesión de los perfiles de consola, que definen core, extensiones y controles. Verificar consola, core y ROM al conectar y conservar el juego NES existente.
- Admitir `.sfc` y `.smc` sueltos y dentro de ZIP o RAR. Reutilizar los límites de extracción, el almacenamiento privado y el selector cuando haya varias ROMs.
- Añadir X, Y, L y R con multitáctil junto a los controles existentes. Adaptar el vídeo y los controles al espacio disponible en vertical, horizontal y ventanas redimensionables. Comprobar áreas táctiles, insets y que se pueda pulsar una dirección y varios botones a la vez.
- Descargar Snes9x exclusivamente a petición del usuario y después de mostrar su licencia no comercial. Usar HTTPS y el Buildbot oficial de Libretro para [arm64-v8a](https://buildbot.libretro.com/nightly/android/latest/arm64-v8a/) o [x86_64](https://buildbot.libretro.com/nightly/android/latest/x86_64/), según la ABI del proceso. Guardar el core en almacenamiento privado, fuera del APK, las releases y el repositorio.
- Antes de cargar el core, verificar la descarga y el binario esperado. Verificar la firma RACSIG01 con las claves de producción publicadas por RetroArch. La instalación y las actualizaciones son manuales. Un core instalado funciona sin internet; se puede borrar o actualizar desde «Cores». Validar límites del ZIP, nombre del archivo, formato ELF y ABI. Registrar SHA-256 del binario y explicar fallos de red, verificación, almacenamiento o arquitectura. Un hash calculado tras descargar identifica el binario; la autenticidad requiere una firma o un hash de referencia confiable.
- En LAN con la misma ABI, comparar el SHA-256 de los cores y explicar cualquier diferencia. Entre ARM64 y x86_64, comparar la versión del core y verificar la revisión y configuración de compilación cuando estén disponibles. Comparar el estado inicial y los estados periódicos, y detener la partida con un aviso si divergen.
- Snes9x es el core elegido para priorizar la LAN local. Su [licencia no comercial](https://github.com/snes9xgit/snes9x/blob/master/LICENSE) implica que no es software libre. La compatibilidad con GPL no está confirmada. Revisar los términos aplicables de los componentes antes de distribuir una versión con esta integración.
- Verificar primero SNES local en Android real. Probar SNES LAN por separado de la validación pendiente de NES LAN con controles de ambos jugadores, rechazo de versiones o ROMs incompatibles y 30 minutos continuos sin cortes ni desincronización.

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

## Flujo de trabajo en main

1. Trabaja directamente en `main`, sin ramas de tarea ni PR. Al empezar, revisa `git status` y ejecuta `git pull --ff-only`.
2. Implementa el cambio sin compilar ni ejecutar pruebas durante la programación. Actualiza «Estado actual» y el prompt de la etapa cuando cambien.
3. Si cambió la app, toma como base la última release publicada. Sube `versionName` con un incremento minor para una función o patch para una corrección. Aumenta `versionCode` respecto de la última versión distribuida.
4. Configura `JAVA_HOME` con el JDK que usa Gradle en Android Studio. Antes del commit, compila y ejecuta las pruebas en una única invocación. En Windows, usa `.\gradlew.bat assembleDebug test :shared:testAndroidHostTest`. Si falla, corrige y repite. Si no se logra una ejecución correcta, avisa al usuario y deja la tarea sin subir ni publicar.
5. Si pasa, revisa `git status` y `git diff`, haz commit solo de la tarea y sube `main`. Después aplica «Releases» al mismo commit.
6. Si los cambios son solo de documentación, revisa el diff, haz commit solo de la tarea y sube `main`, sin compilar, ejecutar pruebas ni crear una release.

Nunca uses `--force`, sobrescribas releases ni subas ROMs, BIOS, claves o `local.properties`.

## Releases

- Comprueba que el SHA completo del commit subido, la versión del APK y la etiqueta coinciden. Si la etiqueta o la release ya existen, avisa al usuario y conserva la publicación existente.
- Usa el APK verificado antes del commit y nómbralo `MulTiEmu-Lan-vX.Y.Z.apk`.
- Ejecuta `gh release create vX.Y.Z MulTiEmu-Lan-vX.Y.Z.apk --target <SHA subido> --prerelease --notes-file <archivo>`.
- Las notas deben indicar qué cambió, qué queda por probar y las licencias y enlaces al código fuente de los cores y bibliotecas utilizados.

## Prompts

### Retomar

> Lee `AGENTS.md`. Revisa `git status` y el historial reciente de `main`. Ejecuta `git pull --ff-only` al empezar la tarea.
> Resume qué funciona, qué queda pendiente y qué bloqueos hay.
> Propón un plan breve antes de cambiar nada.

### Nueva función

> Lee AGENTS.md. Actualiza main con git pull --ff-only y trabaja en main. Implementa la función, sube la versión minor y sigue «Flujo de trabajo en main» y «Releases».

### Corregir error

> Lee AGENTS.md. Actualiza main con git pull --ff-only y trabaja en main. Reproduce el error, explica la causa y corrígelo. Sube la versión patch y verifica la corrección en la ejecución final de compilación y pruebas. Sigue «Flujo de trabajo en main» y «Releases».

### Release

> Lee AGENTS.md y sigue «Flujo de trabajo en main» y «Releases». Usa el APK verificado para el commit subido y publica la prerelease en ese SHA con las notas de cambios, pruebas pendientes, licencias y código fuente.

### Etapa actual — NES en LAN

> Lee AGENTS.md y retoma NES en LAN. En dos Android ARM64 con la misma ROM, prueba descubrimiento NSD, conexión por IP, reconexión y ambos controles. Verifica el rechazo de ROMs distintas y una desconexión provocada. Juega al menos 30 minutos continuos sin cortes ni desincronización. Registra qué se validó y qué quedó pendiente en «Estado actual» y, si corresponde, en las notas de la prerelease. La prueba entre teléfono y emulador ya está registrada. Mientras tanto, sigue «Preparación de la etapa 3 — SNES local y LAN» para el gestor y SNES local. Prueba también el menú local/LAN y la salida de sala en NES y SNES. En v0.9.0 verifica el teclado de P1/P2, dos dedos simultáneos, la liberación de entradas al abrir el menú o perder foco y el vídeo en ambas orientaciones. Captura `LanMetrics` en ambos jugadores durante la prueba y compara v0.8.0 con v0.7.0 (fotogramas 0–120, recuperación tras picos, ventanas con underruns simultáneos y múltiplos de 300), anotando el fotograma de cada corte. Registra SNES LAN por separado y conserva el pendiente de 30 minutos de NES LAN en dos teléfonos reales.

En v0.10.1 probar el arranque, tono y ritmo de mGBA en ARM64, la independencia de los perfiles, las ROMs SAF tras reiniciar y las portadas de Pokémon Esmeralda con y sin conexión. Repetir la medición de SNES LAN en ambos jugadores.

## Referencias para LAN, GB y GBA

- **arena-console (GPLv3).** Su diagnóstico comprueba el puerto local y presenta el resultado y la acción sugerida. Para MulTiEmu-Lan, una pantalla de diagnóstico podría mostrar por separado el estado del socket del anfitrión, el anuncio o descubrimiento NSD, la conexión por IP y el intercambio de compatibilidad de app, core y ROM. Distinguir puerto ocupado, sala invisible, conexión agotada e incompatibilidad evita presentar todos los fallos como un problema de Wi-Fi. Una comprobación local del puerto no demuestra que otro dispositivo pueda alcanzarlo. [Diagnóstico](https://github.com/RafaParise/arena-console/blob/main/servidor/diagnostico.py) · [Licencia](https://github.com/RafaParise/arena-console/blob/main/LICENSE)
- **vitadhoc (GPLv2) y GB/GBC.** Su coordinador del puerto serie separa los intercambios de bytes y el reloj del transporte. Reutilizar el descubrimiento y el ciclo de vida de las salas, y evaluar qué callbacks de enlace expone el core GB/GBC elegido. Probar quién aporta el reloj, la integridad de los intercambios y qué ocurre al desconectar durante una transferencia. [Coordinador de GB](https://github.com/CBOC-Vita-Lab/vitadhoc/blob/main/gpsp/netdrv/gb_link.h) · [Licencia de vitadhoc](https://github.com/CBOC-Vita-Lab/vitadhoc/blob/main/LICENSE)
- **vitadhoc y GBA.** Tratar el cable link y el Wireless Adapter (RFU) como modos distintos. El cable necesita preservar el orden y el tiempo emulado de los eventos serie entre instancias. Para RFU, evaluar primero los juegos compatibles y los callbacks de red del core. La documentación de gpSP para libretro anuncia RFU y lista el cable GBA como pendiente, así que comprobar la revisión concreta antes de asumir paridad con el fork de Vita. gpSP para libretro publica GPLv2. [Bus de enlace GBA en vitadhoc](https://github.com/CBOC-Vita-Lab/vitadhoc/blob/main/gpsp/gbalink.h) · [Funciones de gpSP](https://github.com/libretro/gpsp#feature-list) · [Licencia de gpSP](https://github.com/libretro/gpsp/blob/master/COPYING)

Usar estos proyectos como referencias de diseño. La elección de cores o una futura distribución requiere revisar los avisos de la revisión exacta y de sus componentes.

En v0.10.0 comprobar además dock y portadas en ambas orientaciones, teclado P2 combinado con multitáctil, permisos SAF después de reiniciar, importación de .sav/.srm y rotación de cinco respaldos. Probar mGBA local y el diagnóstico entre dos salas GBA por separado de SNES LAN.

## Licencias de cores y librerías
- mGBA opcional: [MPL-2.0 y avisos de componentes](https://github.com/libretro/mgba/blob/master/LICENSE). [Código fuente](https://github.com/libretro/mgba).
- Snes9x (previsto como descarga opcional): [licencia no comercial](https://github.com/snes9xgit/snes9x/blob/master/LICENSE). Compatibilidad con GPL sin confirmar.
- `me.zhanghai.android.libarchive:library:1.1.6`: [Apache-2.0 para el enlace Java/JNI](https://central.sonatype.com/artifact/me.zhanghai.android.libarchive/library). El motor nativo usa principalmente [BSD-2-Clause, con excepciones por archivo](https://github.com/libarchive/libarchive/blob/master/COPYING).
- `dev.kotlinds:libretro-kmp:0.1.2`: Apache-2.0, según el POM del artefacto y el [repositorio](https://github.com/kotlinds/libretro-kmp).
- `FCEUmm` (`libfceumm_libretro_android.so`): GPLv2 (libretro / FCEUX).

## Referencias externas (solo lectura)
Repos en `C:\dev\ref-*`. No modificar, compilar ni hacer git en ellos.
Para copiar/adaptar código puntual, añadir atribución GPLv3.
Mapas:
- `docs/referencias/ref-Arcadune.md` (UI, skins, audio)
- `docs/referencias/ref-Lemuroid.md` (controles, SAF, cores)
- `docs/referencias/ref-RetroStation.md` (red LAN, gpSP, GBA Link)
- `docs/referencias/ref-mgba-wifi-link.md` (mGBA Multi-Pak, RTC)