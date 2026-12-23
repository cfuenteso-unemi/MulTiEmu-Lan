# ref-RetroStation (solo lectura)

**Base local:** `C:\dev\ref-RetroStation`
**Total de archivos indexados:** 26

## Red LAN y GBA Link (10)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lib\multiplayer\game_transfer.dart` \vert{} Puerto ocupado: se podrÃ¡ enviar, pero no recibir. | funcs: clearFinished \vert{}
| `lib\multiplayer\lan_service.dart` \vert{} - \vert{}
| `lib\multiplayer\multiplayer_games.dart` \vert{} PPSSPP pide la IP cifra a cifra: 12 opciones, 3 por nÃºmero (192.168.001.020). | funcs: common, sameAs \vert{}
| `native\cores\gbalink.cmake` \vert{} - \vert{}
| `native\frontend\net_socket.h` \vert{} Sockets iguales en Android (POSIX) y Windows (Winsock) para netplay.cpp. | funcs: init, last_error, close_socket, set_nonblocking, poll_fds \vert{}
| `native\frontend\netplay.cpp` \vert{} Multijugador por red local. Ver netplay.h. | funcs: bytes, need \vert{}
| `native\frontend\netplay.h` \vert{} Multijugador por red local (Wi-Fi) entre dos telÃ©fonos con RetroStation. | funcs: stop, lockstep_active, set_local_paused, end_frame, set_packet_interface \vert{}
| `native\gbalink\gbalink_core.cpp` \vert{} multijugador por red, con cualquier juego que use el cable. | funcs: quiet_log, read_file, setup_lockstep, load_player \vert{}
| `native\tools\gba_link_test.cpp` \vert{} Prueba del cable link de GBA: dos GBA (mGBA) conectadas por el cable dentro | funcs: setup_lockstep, load_player, run_frame \vert{}
| `native\tools\netplay_test.cpp` \vert{} Prueba del multijugador sin la app: ejecuta el frontend en un proceso de \vert{}

## Audio (2)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `native\frontend\audio_output.cpp` \vert{} DRC: objetivo = buffer medio lleno. DesviaciÃ³n mÃ¡xima Â±0,5 %. \vert{}
| `native\frontend\audio_output.h` \vert{} Salida de audio del frontend: buffer circular + remuestreo con control | funcs: clear, configure, process, open, close \vert{}

## Cores y Video (8)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `native\cores\desmume.cmake` \vert{} - \vert{}
| `native\cores\genesis_plus_gx.cmake` \vert{} - \vert{}
| `native\cores\gpsp.cmake` \vert{} - \vert{}
| `native\cores\melonds.cmake` \vert{} - \vert{}
| `native\cores\mupen64plus.cmake` \vert{} - \vert{}
| `native\cores\mupen64plus_sources.cmake` \vert{} - \vert{}
| `native\cores\pcsx_rearmed.cmake` \vert{} - \vert{}
| `native\tools\core_smoke.cpp` \vert{} Prueba rÃ¡pida de un nÃºcleo con el motor de RetroStation (sin la interfaz): \vert{}

## Otros (6)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `native\CMakeLists.txt` \vert{} - \vert{}
| `native\frontend\hw_render.cpp` \vert{} Cambio de superficie pedido desde JNI y aplicado por el hilo de emulaciÃ³n. | funcs: choose_config, create_context, create_framebuffer, make_current_offscreen, destroy_window_surface \vert{}
| `native\frontend\hw_render.h` \vert{} Renderizado por hardware (OpenGL ES) para nÃºcleos libretro que lo piden con | funcs: request, active, reset, start, stop \vert{}
| `native\frontend\platform.h` \vert{} Diferencias entre sistemas que necesita el frontend: cargar el nÃºcleo | funcs: lib_close \vert{}
| `native\frontend\rs_frontend.cpp` \vert{} Frontend libretro de RetroStation. \vert{}
| `native\frontend\rs_frontend.h` \vert{} API C del frontend libretro de RetroStation. Es la Ãºnica superficie que | funcs: rs_set_paused, rs_set_buttons, rs_reset, rs_set_pointer, rs_set_core_option \vert{}

