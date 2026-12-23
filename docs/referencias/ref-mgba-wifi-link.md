# ref-mgba-wifi-link (solo lectura)

**Base local:** `C:\dev\ref-mgba-wifi-link`
**Total de archivos indexados:** 1146

## Red LAN y GBA Link (67)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `docs\commercial-netplay-performance-baseline.md` \vert{} - \vert{}
| `docs\gba-link-protocol-v2.md` \vert{} - \vert{}
| `docs\gba-wifi-link.md` \vert{} - \vert{}
| `docs\gba-wifi-link-integration.md` \vert{} - \vert{}
| `docs\gba-wifi-link-validation-matrix.md` \vert{} - \vert{}
| `docs\netplay-determinism-latency-baseline.md` \vert{} - \vert{}
| `include\mgba\internal\gba\sio\netplay\identity.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkContentIdentityFromCore, GBALinkContentIdentityEqual, GBALinkV2DeterminismProfileBuild, GBALinkV2DeterminismProfileValidate, GBALinkV2DeterminismProfilesCompatible \vert{}
| `include\mgba\internal\gba\sio\netplay\input-sync.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkInputCalibrationDigest, GBALinkInputSyncInit, GBALinkInputSyncReady \vert{}
| `include\mgba\internal\gba\sio\netplay\protocol-v2.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\sio\netplay\rtc-sync.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkV2HasSigned64BitTimeT, GBALinkV2RTCApplyNormalized, GBALinkV2RTCRestoreOriginal \vert{}
| `include\mgba\internal\gba\sio\netplay\session-v2.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkV2DeadlinePolicyInit, GBALinkV2DeadlinePolicyValidate, GBALinkV2SessionInit, GBALinkV2SessionDeinit, GBALinkV2SessionConfigure \vert{}
| `include\mgba\internal\gba\sio\netplay\transport.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkCopiedPacketDeinit, GBALinkCopiedQueueInit, GBALinkCopiedQueueDeinit, GBALinkCopiedQueuePush, GBALinkCopiedQueuePop \vert{}
| `include\mgba\internal\gba\sio\netplay\types.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\script\socket.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\socket.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SocketSubsystemInit, SocketSubsystemDeinit, SocketError, SocketWouldBlock, SocketClose \vert{}
| `openspec\changes\archive\2026-07-31-add-wifi-link-cable-netplay\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-07-31-add-wifi-link-cable-netplay\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-07-31-add-wifi-link-cable-netplay\specs\gba-link-netplay-session\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-07-31-add-wifi-link-cable-netplay\specs\gba-multi-pak-link\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-07-31-add-wifi-link-cable-netplay\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\specs\gba-link-netplay-session\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\specs\gba-multi-pak-link\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\specs\gba-replicated-link-runtime\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-make-wifi-link-netplay-realtime\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-harden-protocol-v2-determinism-latency\specs\gba-link-determinism-profile\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-harden-protocol-v2-determinism-latency\specs\gba-link-fixed-delay\spec.md` \vert{} funcs: monotonicTimeUs \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\specs\gba-link-determinism-profile\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\specs\gba-link-fixed-delay\spec.md` \vert{} funcs: monotonicTimeUs \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\specs\gba-link-runtime-selection\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\specs\gba-multipak-cable-discovery\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\specs\gba-wifi-link-runtime\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-integrate-replicated-link-runtime\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-remove-protocol-v1-runtime\specs\gba-link-fixed-delay\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-remove-protocol-v1-runtime\specs\gba-link-runtime-selection\spec.md` \vert{} - \vert{}
| `openspec\specs\gba-link-determinism-profile\spec.md` \vert{} - \vert{}
| `openspec\specs\gba-link-fixed-delay\spec.md` \vert{} funcs: monotonicTimeUs \vert{}
| `openspec\specs\gba-wifi-link-runtime\spec.md` \vert{} - \vert{}
| `packaging\gba-wifi-link\v0.2.0\INSTALL-AND-USAGE.md` \vert{} - \vert{}
| `packaging\gba-wifi-link\v0.2.0\SOURCE-AND-PROVENANCE.md` \vert{} - \vert{}
| `src\gba\sio\netplay\identity.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkContentIdentityFromCore, GBALinkContentIdentityEqual, _sha256Update32, _sha256Update64, _v2DigestBegin \vert{}
| `src\gba\sio\netplay\input-sync.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _digest16, _digest32, _digest64, GBALinkInputCalibrationDigest, _sortSamples \vert{}
| `src\gba\sio\netplay\protocol-v2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _write8, _write16, _write32, _write64, _writeBytes \vert{}
| `src\gba\sio\netplay\rtc-sync.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkV2HasSigned64BitTimeT, _elapsedMs, _validFullFrameDomain, GBALinkV2RTCApplyNormalized \vert{}
| `src\gba\sio\netplay\session-v2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _allocateUnique, GBALinkV2DeadlinePolicyInit, GBALinkV2DeadlinePolicyValidate \vert{}
| `src\gba\sio\netplay\transport.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBALinkCopiedPacketDeinit, GBALinkCopiedQueueInit, GBALinkCopiedQueueDeinit, GBALinkCopiedQueuePush, GBALinkCopiedQueuePop \vert{}
| `src\gba\sio\netplay\types.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\test\netplay-identity.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _makeRom, _destroyCore, _assertIdentity \vert{}
| `src\gba\test\netplay-input-sync.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\test\netplay-legacy-wire-fixture.h` \vert{} A bounded retired-v1 header used only to prove protocol-v2 rejection. \vert{}
| `src\gba\test\netplay-protocol-v2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\test\netplay-rtc-sync.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sample \vert{}
| `src\gba\test\netplay-session-v2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sendReliable \vert{}
| `src\gba\test\netplay-transport.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sendReliable, _pollReceive, _monotonicTimeUs, _diagnostic, _stop \vert{}
| `src\platform\3ds\socket.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\libretro\gba-wifi-link.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\libretro\gba-wifi-link.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLibretroGBAWifiLinkRegister, mLibretroGBAWifiLinkRunBegin, mLibretroGBAWifiLinkRunFrame, mLibretroGBAWifiLinkExecutionBlocked, mLibretroGBAWifiLinkOwnsExecution \vert{}
| `src\platform\qt\MultiplayerController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MultiplayerController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: attachGame, detachGame, attached, playerId, saveId \vert{}
| `src\platform\test\libretro-gba-wifi-link.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _discardLog, _makeRom, _setup \vert{}
| `src\platform\test\libretro-gba-wifi-link-replay.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _discardLog, _environment, _setEndpointTime \vert{}
| `src\script\socket.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mScriptSocketSetError, _mScriptSocketSetSocket, _mScriptSocketClose \vert{}
| `tools\gba-link-test-rom\main.c` \vert{} A frontend-driven attachment can snapshot the two cartridges at | funcs: fillScreen, fail, continuousWaitForFrameBoundary, continuousTransfer \vert{}
| `tools\gba-link-test-rom\README.md` \vert{} - \vert{}

## UI y Temas (31)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `include\mgba-util\gui.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIInit, GUIPollInput, GUIInvalidateKeys, GUIKeyboardParamsInit \vert{}
| `include\mgba-util\gui\file-select.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUISelectFile \vert{}
| `include\mgba-util\gui\font.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIFontDestroy, GUIFontIconMetrics, GUIFontPrintf, GUIFontPrint, GUIFontDrawGlyph \vert{}
| `include\mgba-util\gui\font-metrics.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\gui\menu.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIMenuStateInit, GUIMenuStateDeinit, GUIDrawBattery, GUIDrawClock \vert{}
| `openspec\schemas\superpowers-bridge\templates\adopters\CLAUDE.md.fragment.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\adopters\CLAUDE.md.fragment.zh-TW.md` \vert{} - \vert{}
| `src\feature\gui\cheats.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _rebuildCheatView, mGUIShowCheatSet, mGUIShowCheats \vert{}
| `src\feature\gui\cheats.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGUIShowCheats \vert{}
| `src\feature\gui\gui-config.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _biosNamed, mGUIShowConfig \vert{}
| `src\feature\gui\gui-config.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGUIShowConfig \vert{}
| `src\feature\gui\gui-runner.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _log, _testExtensions, _drawBackground, _drawState \vert{}
| `src\feature\gui\gui-runner.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGUIInit, mGUIDeinit, mGUILoadInputMaps, mGUIRun, mGUIRunloop \vert{}
| `src\feature\gui\remap.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGUIRemapKeys \vert{}
| `src\feature\gui\remap.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGUIRemapKeys \vert{}
| `src\platform\3ds\gui-font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIFontDestroy, GUIFontIconMetrics, GUIFontDrawGlyph, GUIFontDrawIcon \vert{}
| `src\platform\psp2\gui-font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIFontDestroy, GUIFontIconMetrics, GUIFontDrawGlyph, GUIFontDrawIcon, GUIFontDrawIconSize \vert{}
| `src\platform\qt\AboutScreen.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AboutScreen.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ColorPicker.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ColorPicker.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: colorChanged, setColor, eventFilter \vert{}
| `src\platform\switch\gui-font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _loadTexture \vert{}
| `src\platform\wii\gui-font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIFontDestroy, GUIFontIconMetrics, GUIFontDrawGlyph, GUIFontDrawIcon \vert{}
| `src\third-party\libpng\contrib\tools\cvtcolor.c` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\util\gui.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIInit, GUIPollInput, GUIInvalidateKeys, GUIKeyboardParamsInit \vert{}
| `src\util\gui\file-select.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _cleanFiles, _upDirectory, _strpcmp, _refreshDirectory, GUISelectFile \vert{}
| `src\util\gui\font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GUIFontPrint, GUIFontPrintf, GUIFontDraw9Slice \vert{}
| `src\util\gui\font-metrics.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\gui\menu.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _itemNext, _itemPrev, GUIMenuStateInit, GUIMenuStateDeinit \vert{}
| `src\util\test\color.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\suite.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: NAME \vert{}

## Controles y Skins (59)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `include\mgba\core\input.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mInputMapInit, mInputMapDeinit, mInputMapKey, mInputMapKeyBits, mInputBindKey \vert{}
| `include\mgba\internal\gb\input.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\input.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\script\input.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\core\input.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _makeSectionName, _getIntValue, _loadKey, _loadAxis \vert{}
| `src\gb\input.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\input.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ConfigController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ConfigController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: connect, setValue \vert{}
| `src\platform\qt\CoreController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\CoreController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: interrupt, resume, held \vert{}
| `src\platform\qt\DebuggerConsoleController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\DebuggerConsoleController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: isPaused, lineAppend, enterLine, detach, historyLoad \vert{}
| `src\platform\qt\DebuggerController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\DebuggerController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: isAttached, setController, attach, detach, breakInto \vert{}
| `src\platform\qt\ForwarderController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ForwarderController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setGenerator, setBaseFilename, clearBaseFilename, inProgress, startBuild \vert{}
| `src\platform\qt\GBAKeyEditor.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GBAKeyEditor.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setAll, save, resizeEvent, paintEvent, event \vert{}
| `src\platform\qt\GDBController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GDBController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setPort, setBindAddress, setWatchpointsBehavior, listen, listening \vert{}
| `src\platform\qt\input\Gamepad.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\Gamepad.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: buttonCount, axisCount, hatCount \vert{}
| `src\platform\qt\input\GamepadAxisEvent.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\GamepadAxisEvent.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: axis, isNew, platformKey \vert{}
| `src\platform\qt\input\GamepadButtonEvent.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\GamepadButtonEvent.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: value, platformKey \vert{}
| `src\platform\qt\input\GamepadHatEvent.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\GamepadHatEvent.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: hatId, platformKeys \vert{}
| `src\platform\qt\input\InputDriver.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\InputDriver.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setPlayerId, playerId, supportsPolling, supportsGamepads, supportsSensors \vert{}
| `src\platform\qt\input\InputMapper.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\InputMapper.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mapKey, mapAxis, mapHat, mapKeys \vert{}
| `src\platform\qt\input\InputSource.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\InputSource.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\KeySource.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\KeySource.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\SDLInputDriver.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\input\SDLInputDriver.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: suspendScreensaver, resumeScreensaver, setScreensaverSuspendable, setPlayerId, supportsPolling \vert{}
| `src\platform\qt\InputController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\InputController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: addInputDriver, playerId, setConfiguration, saveConfiguration, loadConfiguration \vert{}
| `src\platform\qt\InputProfile.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\InputProfile.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: apply, lookupShortcutButton, lookupShortcutAxis \vert{}
| `src\platform\qt\KeyEditor.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\KeyEditor.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setInputController, value, axis, setValue, setValueKey \vert{}
| `src\platform\qt\library\LibraryController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\library\LibraryController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setViewStyle, setShowFilename, selectEntry, selectLastBootedGame, addDirectory \vert{}
| `src\platform\qt\LogController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: logMessageHandler \vert{}
| `src\platform\qt\LogController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: levels, categoryId, load, save \vert{}
| `src\platform\qt\MemoryAccessLogController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryAccessLogController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: count, canExport, active, isLoaded, updateRegion \vert{}
| `src\platform\qt\PlacementControl.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\PlacementControl.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: adjustLayer \vert{}
| `src\platform\qt\scripting\ScriptingController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\ScriptingController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, setInputController, setVideoBackend, loadFile, load \vert{}
| `src\platform\qt\ShortcutController.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ShortcutController.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: shortcut, button, axis, setShortcut, setButton \vert{}
| `src\script\input.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mScriptInputDeinit, _mScriptInputIsKeyActiveStr, _mScriptInputIsKeyActiveNum \vert{}
| `src\script\test\input.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}

## Audio (20)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `include\mgba\internal\gb\audio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\audio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\audio-buffer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mAudioBufferInit, mAudioBufferDeinit, mAudioBufferClear \vert{}
| `include\mgba-util\audio-resampler.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mAudioResamplerInit, mAudioResamplerDeinit, mAudioResamplerSetSource, mAudioResamplerSetDestination \vert{}
| `src\gb\audio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _writeSweep, _writeDuty, _writeEnvelope, _resetSweep, _resetEnvelope \vert{}
| `src\gba\audio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _applyBias, _sample, GBAAudioInit, GBAAudioReset, GBAAudioDeinit \vert{}
| `src\platform\qt\AudioDevice.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AudioDevice.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setInput, setFormat, setBufferSamples, atEnd, isSequential \vert{}
| `src\platform\qt\AudioProcessor.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AudioProcessor.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setDriver, getBufferSamples, configure, setInput, stop \vert{}
| `src\platform\qt\AudioProcessorDummy.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AudioProcessorDummy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: stop, start, pause, setBufferSamples, inputParametersChanged \vert{}
| `src\platform\qt\AudioProcessorQt.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AudioProcessorQt.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setInput, stop, start, pause, setBufferSamples \vert{}
| `src\platform\qt\AudioProcessorSDL.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AudioProcessorSDL.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setInput, stop, start, pause, setBufferSamples \vert{}
| `src\platform\sdl\sdl-audio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mSDLAudioCallback, mSDLInitAudio, mSDLDeinitAudio, mSDLPauseAudio \vert{}
| `src\platform\sdl\sdl-audio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLInitAudio, mSDLDeinitAudio, mSDLPauseAudio, mSDLResumeAudio \vert{}
| `src\util\audio-buffer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mAudioBufferInit, mAudioBufferDeinit, mAudioBufferClear \vert{}
| `src\util\audio-resampler.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mAudioResamplerInit, mAudioResamplerDeinit, mAudioResamplerSetSource, mAudioResamplerSetDestination \vert{}

## Cores y Video (209)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `docs\public-alpha-readiness.md` \vert{} - \vert{}
| `include\mgba\core\bitmap-cache.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mBitmapCacheInit, mBitmapCacheDeinit, mBitmapCacheConfigure, mBitmapCacheConfigureSystem, mBitmapCacheWriteVRAM \vert{}
| `include\mgba\core\cache-set.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCacheSetInit, mCacheSetDeinit, mCacheSetAssignVRAM, mCacheSetWriteVRAM, mCacheSetWritePalette \vert{}
| `include\mgba\core\cheats.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCheatDeviceCreate, mCheatDeviceDestroy, mCheatDeviceClear, mCheatSetInit, mCheatSetDeinit \vert{}
| `include\mgba\core\config.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreConfigInit, mCoreConfigDeinit, mCoreConfigLoad, mCoreConfigSave, mCoreConfigLoadPath \vert{}
| `include\mgba\core\core.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\core\cpu.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\core\directories.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mDirectorySetInit, mDirectorySetDeinit, mDirectorySetAttachBase, mDirectorySetDetachBase, mDirectorySetMapOptions \vert{}
| `include\mgba\core\interface.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mRTCGenericSourceInit, mRumbleIntegratorInit, mRumbleIntegratorReset \vert{}
| `include\mgba\core\lockstep.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLockstepInit, mLockstepDeinit, mLockstepLock, mLockstepUnlock, mLockstepThreadUserInit \vert{}
| `include\mgba\core\log.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLogSetDefaultLogger, mLogSetThreadLogger, mLogGenerateCategory, mLogCategoryById, mStandardLoggerInit \vert{}
| `include\mgba\core\map-cache.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mMapCacheInit, mMapCacheDeinit, mMapCacheConfigure, mMapCacheConfigureSystem, mMapCacheConfigureMap \vert{}
| `include\mgba\core\mem-search.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreMemorySearch, mCoreMemorySearchRepeat \vert{}
| `include\mgba\core\rewind.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreRewindContextInit, mCoreRewindContextDeinit, mCoreRewindAppend, mCoreRewindRestore \vert{}
| `include\mgba\core\scripting.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptBridgeDestroy, mScriptBridgeInstallEngine, mScriptBridgeSetDebugger, mScriptBridgeDebuggerEntered, mScriptBridgeRun \vert{}
| `include\mgba\core\serialize.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mStateExtdataInit, mStateExtdataDeinit, mStateExtdataPut, mStateExtdataGet, mStateExtdataSerialize \vert{}
| `include\mgba\core\sync.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreSyncLoadCoreOpts, mCoreSyncPostFrame, mCoreSyncForceFrame, mCoreSyncWaitFrameStart, mCoreSyncWaitFrameEnd \vert{}
| `include\mgba\core\thread.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreThreadStart, mCoreThreadHasStarted, mCoreThreadHasExited, mCoreThreadEnd, mCoreThreadReset \vert{}
| `include\mgba\core\tile-cache.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mTileCacheInit, mTileCacheDeinit, mTileCacheConfigure, mTileCacheConfigureSystem, mTileCacheWriteVRAM \vert{}
| `include\mgba\core\timing.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mTimingInit, mTimingDeinit, mTimingClear, mTimingInterrupt, mTimingSchedule \vert{}
| `include\mgba\core\version.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\debugger\debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\feature\commandline.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: usage, version, mArgumentsParse, mArgumentsApply, mArgumentsApplyDebugger \vert{}
| `include\mgba\feature\proxy-backend.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mVideoProxyBackendInit, mVideoProxyBackendDeinit, mVideoProxyBackendSubmit, mVideoProxyBackendRun, mVideoProxyBackendCommandIsBlocking \vert{}
| `include\mgba\feature\thread-proxy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mVideoThreadProxyCreate \vert{}
| `include\mgba\feature\updater.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mUpdaterInit, mUpdaterDeinit, mUpdaterGetPlatforms, mUpdaterGetUpdates, mUpdaterGetUpdateForChannel \vert{}
| `include\mgba\feature\video-backend.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: VideoBackendGetFrame, VideoBackendGetFrameSize, VideoBackendRecenter \vert{}
| `include\mgba\feature\video-logger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mVideoLoggerRendererCreate, mVideoLoggerRendererInit, mVideoLoggerRendererDeinit, mVideoLoggerRendererReset, mVideoLoggerRendererWriteVideoRegister \vert{}
| `include\mgba\gb\core.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\gb\interface.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBIsROM, GBIsBIOS, GBIsCompatibleBIOS, GBValidModels, GBOverrideFind \vert{}
| `include\mgba\gba\core.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\gba\interface.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAIsROM, GBAIsMB, GBAIsBIOS, GBAOverrideFind, GBAOverrideFindConfig \vert{}
| `include\mgba\internal\arm\arm.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\debugger\cli-debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ARMCLIDebuggerCreate \vert{}
| `include\mgba\internal\arm\debugger\debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\debugger\memory-debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ARMDebuggerInstallMemoryShim, ARMDebuggerRemoveMemoryShim \vert{}
| `include\mgba\internal\arm\decoder.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\decoder-inlines.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ARMInstructionIsBranch \vert{}
| `include\mgba\internal\arm\emitter-arm.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\emitter-inlines.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\emitter-thumb.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\isa-arm.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\isa-inlines.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _ARMModeHasSPSR, _ARMSetMode, _ARMReadCPSR, ARMTestCondition \vert{}
| `include\mgba\internal\arm\isa-thumb.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\arm\macros.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\debugger\access-logger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mDebuggerAccessLoggerInit, mDebuggerAccessLoggerDeinit, mDebuggerAccessLoggerOpen, mDebuggerAccessLoggerClose, mDebuggerAccessLoggerStart \vert{}
| `include\mgba\internal\debugger\cli-debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: CLIDebuggerCreate, CLIDebuggerAttachSystem, CLIDebuggerAttachBackend, CLIDebuggerTabComplete, CLIDebuggerRunCommand \vert{}
| `include\mgba\internal\debugger\cli-el-backend.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\debugger\gdb-stub.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GDBStubCreate, GDBStubListen, GDBStubHangup, GDBStubShutdown, GDBStubUpdate \vert{}
| `include\mgba\internal\debugger\parser.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: lexFree, parseFree, parseLexedExpression, mDebuggerEvaluateParseTree \vert{}
| `include\mgba\internal\debugger\stack-trace.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mStackTraceInit, mStackTraceDeinit, mStackTraceClear, mStackTraceFormatFrame, mStackTracePop \vert{}
| `include\mgba\internal\debugger\symbols.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mDebuggerSymbolTableDestroy, mDebuggerSymbolLookup, mDebuggerSymbolAdd, mDebuggerSymbolRemove, mDebuggerLoadARMIPSSymbols \vert{}
| `include\mgba\internal\defines.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSavedataClean \vert{}
| `include\mgba\internal\gb\cheats.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\debugger\cli.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\debugger\debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\debugger\symbols.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBLoadSymbols \vert{}
| `include\mgba\internal\gb\gb.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\io.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBIOInit, GBIOReset, GBIOWrite, GBIOSerialize, GBIODeserialize \vert{}
| `include\mgba\internal\gb\mbc.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBMBCInit, GBMBCReset, GBMBCSwitchBank, GBMBCSwitchBank0, GBMBCSwitchHalfBank \vert{}
| `include\mgba\internal\gb\memory.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\overrides.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBOverrideApply, GBOverrideApplyDefaults \vert{}
| `include\mgba\internal\gb\renderers\cache-set.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoCacheInit, GBVideoCacheAssociate, GBVideoCacheWriteVideoRegister \vert{}
| `include\mgba\internal\gb\renderers\proxy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoProxyRendererCreate, GBVideoProxyRendererShim, GBVideoProxyRendererUnshim \vert{}
| `include\mgba\internal\gb\renderers\software.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoSoftwareRendererCreate \vert{}
| `include\mgba\internal\gb\serialize.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gb\sio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBSIOInit, GBSIOReset, GBSIODeinit, GBSIOSetDriver, GBSIOWriteSC \vert{}
| `include\mgba\internal\gb\sio\lockstep.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBSIOLockstepInit, GBSIOLockstepNodeCreate, GBSIOLockstepAttachNode, GBSIOLockstepDetachNode \vert{}
| `include\mgba\internal\gb\sio\printer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBPrinterCreate, GBPrinterDonePrinting \vert{}
| `include\mgba\internal\gb\timer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBTimerReset, GBTimerDivReset, GBTimerSerialize, GBTimerDeserialize \vert{}
| `include\mgba\internal\gb\video.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\bios.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASwi16, GBASwi32 \vert{}
| `include\mgba\internal\gba\cart\ereader.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBACartEReaderInit, GBACartEReaderDeinit, GBACartEReaderWrite, GBACartEReaderWriteFlash, GBACartEReaderScan \vert{}
| `include\mgba\internal\gba\cart\gpio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAHardwareInit, GBAHardwareReset, GBAHardwareClear, GBAHardwareInitRTC, GBAHardwareInitGyro \vert{}
| `include\mgba\internal\gba\cart\matrix.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAMatrixReset, GBAMatrixWrite, GBAMatrixWrite16, GBAMatrixSerialize, GBAMatrixDeserialize \vert{}
| `include\mgba\internal\gba\cart\unlicensed.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAUnlCartInit, GBAUnlCartReset, GBAUnlCartUnload, GBAUnlCartDetect, GBAUnlCartWriteSRAM \vert{}
| `include\mgba\internal\gba\cheats.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\debugger\cli.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\dma.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBADMAInit, GBADMAReset, GBADMARunHblank, GBADMARunVblank, GBADMARunDisplayStart \vert{}
| `include\mgba\internal\gba\gba.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBACreate, GBADestroy, GBAReset, GBASkipBIOS, GBARaiseIRQ \vert{}
| `include\mgba\internal\gba\io.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\memory.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAMemoryInit, GBAMemoryDeinit, GBAMemoryReset, GBAMemoryClearAGBPrint, GBAStore32 \vert{}
| `include\mgba\internal\gba\overrides.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAOverrideApply, GBAOverrideApplyDefaults \vert{}
| `include\mgba\internal\gba\renderers\cache-set.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoCacheInit, GBAVideoCacheAssociate, GBAVideoCacheWriteVideoRegister \vert{}
| `include\mgba\internal\gba\renderers\common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoRendererCleanOAM \vert{}
| `include\mgba\internal\gba\renderers\gl.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\renderers\proxy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoProxyRendererCreate, GBAVideoProxyRendererShim, GBAVideoProxyRendererUnshim \vert{}
| `include\mgba\internal\gba\renderers\video-software.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoSoftwareRendererCreate \vert{}
| `include\mgba\internal\gba\replica.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAReplicaIsQuiescent, GBAReplicaBundleDeinit, GBAReplicaAssemblerDeinit, GBAReplicaPayloadDeinit \vert{}
| `include\mgba\internal\gba\replicated-pair.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAReplicatedPairInit, GBAReplicatedPairAssignFrontend, GBAReplicatedPairDrainShadowAudio, GBAReplicatedPairAssignSaveBacking, GBAReplicatedPairStateDigest \vert{}
| `include\mgba\internal\gba\replicated-runtime.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAReplicatedRuntimeInit, GBAReplicatedRuntimeFrameReady, GBAReplicatedRuntimeGetMetrics, GBAReplicatedRuntimeDeinit \vert{}
| `include\mgba\internal\gba\serialize.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\gba\sharkport.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASavedataSharkPortPayloadSize, GBASavedataImportSharkPort, GBASavedataExportSharkPort, GBASavedataGSVPayloadSize, GBASavedataImportGSV \vert{}
| `include\mgba\internal\gba\sio.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIOInit, GBASIODeinit, GBASIOReset, GBASIOSetDriver, GBASIODriverHandlesMode \vert{}
| `include\mgba\internal\gba\sio\dolphin.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIODolphinCreate, GBASIODolphinDestroy, GBASIODolphinConnect, GBASIODolphinIsConnected \vert{}
| `include\mgba\internal\gba\sio\gbp.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIOPlayerInit, GBASIOPlayerReset, GBASIOPlayerUpdate, GBASIOPlayerCheckScreen \vert{}
| `include\mgba\internal\gba\sio\lockstep.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIOLockstepCoordinatorInit, GBASIOLockstepCoordinatorDeinit, GBASIOLockstepCoordinatorAttach, GBASIOLockstepCoordinatorDetach, GBASIOLockstepCoordinatorSettleTopology \vert{}
| `include\mgba\internal\gba\timer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBATimerInit, GBATimerUpdateRegister, GBATimerWriteTMCNT_LO, GBATimerWriteTMCNT_HI \vert{}
| `include\mgba\internal\gba\video.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\script\lua.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\script\types.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextGetInputTypes, mScriptTypeAdd \vert{}
| `include\mgba\internal\sm83\debugger\cli-debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83CLIDebuggerCreate \vert{}
| `include\mgba\internal\sm83\debugger\debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\sm83\debugger\memory-debugger.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83DebuggerInstallMemoryShim, SM83DebuggerRemoveMemoryShim \vert{}
| `include\mgba\internal\sm83\decoder.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83Disassemble, SM83InstructionLength \vert{}
| `include\mgba\internal\sm83\emitter-sm83.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\sm83\isa-sm83.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\internal\sm83\sm83.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83Init \vert{}
| `include\mgba\script.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\script\base.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextAttachImage, mScriptContextAttachStdlib, mScriptContextAttachSocket \vert{}
| `include\mgba\script\canvas.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextAttachCanvas, mScriptCanvasUpdate, mScriptCanvasUpdateBackend, mScriptCanvasSetInternalScale \vert{}
| `include\mgba\script\console.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextAttachLogger, mScriptContextDetachLogger, mScriptContextSetTextBufferFactory \vert{}
| `include\mgba\script\context.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextInit, mScriptContextDeinit, mScriptContextFillPool, mScriptContextDrainPool, mScriptContextRegisterEngines \vert{}
| `include\mgba\script\macros.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba\script\storage.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptContextAttachStorage, mScriptStorageFlushAll, mScriptStorageSaveBucket, mScriptStorageSaveBucketVF, mScriptStorageLoadBucket \vert{}
| `include\mgba\script\types.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\circle-buffer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCircleBufferInit, mCircleBufferDeinit, mCircleBufferClear, mCircleBufferWrite8, mCircleBufferWrite16 \vert{}
| `include\mgba-util\common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\configuration.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ConfigurationInit, ConfigurationDeinit, ConfigurationSetValue, ConfigurationSetIntValue, ConfigurationSetUIntValue \vert{}
| `include\mgba-util\convolve.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ConvolutionKernelCreate, ConvolutionKernelDestroy, ConvolutionKernelFillRadial, ConvolutionKernelFillCircle, Convolve1DPad0PackedS32 \vert{}
| `include\mgba-util\crc32.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\dllexports.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\elf-read.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ELFClose, ELFGetProgramHeaders, ELFGetSectionHeaders \vert{}
| `include\mgba-util\formatting.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ftostr_l, ftostr_u \vert{}
| `include\mgba-util\geometry.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mRectangleUnion, mRectangleIntersection, mRectangleCenter \vert{}
| `include\mgba-util\hash.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\image.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mImageDestroy, mImageSave, mImageSaveVF, mImageSetPixel, mImageSetPixelRaw \vert{}
| `include\mgba-util\image\export.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPaletteExportRIFF, mPaletteExportACT \vert{}
| `include\mgba-util\image\png-io.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: PNGWritePixels, PNGWritePixelsPalette, PNGWriteCustomChunk, PNGWriteClose, isPNG \vert{}
| `include\mgba-util\interpolator.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mInterpolatorSincInit, mInterpolatorSincDeinit, mInterpolatorCosineInit, mInterpolatorCosineDeinit \vert{}
| `include\mgba-util\macros.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\math.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: reduceFraction \vert{}
| `include\mgba-util\md5.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: md5Init, md5Update, md5Finalize, md5Buffer, md5File \vert{}
| `include\mgba-util\memory.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mappedMemoryFree \vert{}
| `include\mgba-util\patch.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: loadPatch \vert{}
| `include\mgba-util\patch\fast.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: initPatchFast, deinitPatchFast, diffPatchFast \vert{}
| `include\mgba-util\patch\ips.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: loadPatchIPS \vert{}
| `include\mgba-util\patch\ups.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: loadPatchUPS \vert{}
| `include\mgba-util\platform\3ds\3ds-vfs.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\platform\3ds\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\platform\posix\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\platform\psp2\sce-vfs.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\platform\psp2\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\platform\switch\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\platform\windows\getopt.h` \vert{} will be useful but WITHOUT ANY WARRANTY.  ALL WARRANTIES, EXPRESSED OR | funcs: getopt_internal, parse_long_options, permute_args \vert{}
| `include\mgba-util\platform\windows\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\ring-fifo.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: RingFIFOInit, RingFIFODeinit, RingFIFOClear \vert{}
| `include\mgba-util\sfo.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SfoInit, SfoDeinit, SfoWrite, SfoAddU32Value, SfoAddStrValue \vert{}
| `include\mgba-util\sha1.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: sha1Init, sha1Update, sha1Finalize, sha1Buffer, sha1File \vert{}
| `include\mgba-util\sha256.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: sha256Init, sha256Update, sha256Finalize, sha256Buffer \vert{}
| `include\mgba-util\string.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: endswith, startswith, utfcmp, hexDigit, rtrim \vert{}
| `include\mgba-util\table.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: TableInit, TableDeinit, TableInsert, TableRemove, TableClear \vert{}
| `include\mgba-util\text-codec.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: TextCodecLoadTBL, TextCodecDeinit, TextCodecStartDecode, TextCodecStartEncode \vert{}
| `include\mgba-util\threading.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: MutexInit, MutexDeinit, MutexLock, MutexTryLock, MutexUnlock \vert{}
| `include\mgba-util\vector.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `include\mgba-util\vfs.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: VDirCreate, separatePath, isAbsolute, makeAbsolute, upDirectory \vert{}
| `opt\libgba\mgba.c` \vert{} REG_DEBUG_FLAGS = MGBA_LOG_INFO | 0x100; | funcs: mgba_printf, mgba_console_open, mgba_open, mgba_close \vert{}
| `opt\libgba\mgba.h` \vert{} funcs: mgba_open, mgba_close, mgba_printf, mgba_console_open \vert{}
| `src\core\bitmap-cache.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mBitmapCacheInit, _freeCache, _redoCacheSize, mBitmapCacheConfigure, mBitmapCacheConfigureSystem \vert{}
| `src\core\cache-set.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCacheSetInit, mCacheSetDeinit, mCacheSetAssignVRAM, mCacheSetWriteVRAM, mCacheSetWritePalette \vert{}
| `src\core\cheats.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _writeMem, _patchMem, _patchROM, _unpatchROM \vert{}
| `src\core\config.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _lookupCharValue, _lookupBoolValue, _lookupIntValue, _lookupUIntValue, _lookupFloatValue \vert{}
| `src\core\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mCoreLoadFile, mCorePreloadVF \vert{}
| `src\core\directories.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mDirectorySetInit, mDirectorySetDetachDir, mDirectorySetDeinit, mDirectorySetAttachBase, mDirectorySetDetachBase \vert{}
| `src\core\interface.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _rtcGenericSample, _rtcGenericSerialize, _rtcGenericDeserialize, mRTCGenericSourceInit, _mRumbleIntegratorReset \vert{}
| `src\core\lockstep.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLockstepInit, mLockstepDeinit, mLockstepThreadUserSleep, mLockstepThreadUserWake, mLockstepThreadUserInit \vert{}
| `src\core\log.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _createTLS, _setupTLS, mLogSetThreadLogger, mLogSetDefaultLogger, mLogGenerateCategory \vert{}
| `src\core\map-cache.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mMapCacheInit, _freeCache, _redoCacheSize, mMapCacheConfigure, mMapCacheConfigureSystem \vert{}
| `src\core\mem-search.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\core\rewind.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _rewindDiff, mCoreRewindContextInit, mCoreRewindContextDeinit, mCoreRewindAppend \vert{}
| `src\core\scripting.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _seDeinit, _seTryLoad, _seLookupSymbol, _seRun, _seDebuggerEnter \vert{}
| `src\core\serialize.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mStateExtdataInit, mStateExtdataDeinit, mStateExtdataPut, mStateExtdataGet, mStateExtdataSerialize \vert{}
| `src\core\sync.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _changeVideoSync, mCoreSyncLoadCoreOpts, mCoreSyncPostFrame, mCoreSyncForceFrame, mCoreSyncWaitFrameStart \vert{}
| `src\core\test\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\core\test\scripting.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mScriptTestLog, mScriptTestLoggerInit, mScriptTestLoggerDeinit \vert{}
| `src\core\thread.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _createTLS, _mCoreLog, _changeState, _waitOnInterrupt, _pokeRequest \vert{}
| `src\core\tile-cache.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mTileCacheInit, _freeCache, _redoCacheSize, mTileCacheConfigure, mTileCacheConfigureSystem \vert{}
| `src\core\timing.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mTimingInit, mTimingDeinit, mTimingClear, mTimingInterrupt, mTimingSchedule \vert{}
| `src\gb\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBCoreInit \vert{}
| `src\gb\test\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gb\test\rtc.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sampleRtc, _sampleRtcKeepLatch \vert{}
| `src\gba\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\test\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\libretro\libretro.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBARetroLog, _postAudioBuffer, _audioRateChanged, _setRumble, _updateLux \vert{}
| `src\platform\libretro\libretro.h` \vert{} libretro.h is a simple API that allows for the creation of games and emulators. \vert{}
| `src\platform\libretro\libretro_core_options.h` \vert{} fix for MSVC 2010-2013 \vert{}
| `src\platform\libretro\libretro_core_options_intl.h` \vert{} https://support.microsoft.com/en-us/kb/980263 \vert{}
| `src\platform\libretro\replicated-pair-frontend.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _requestedId, _sleep, _wake, _copyOptions, _cloneEffectiveRom \vert{}
| `src\platform\libretro\replicated-pair-frontend.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLibretroReplicatedPairFrontendStart, mLibretroReplicatedPairFrontendRunFrame, mLibretroReplicatedPairFrontendIsActive, mLibretroReplicatedPairFrontendStop \vert{}
| `src\platform\libretro\retro_inline.h` \vert{} Permission is hereby granted, free of charge, \vert{}
| `src\platform\python\core.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\python\core.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mCorePythonCallbacksVideoFrameStarted, _mCorePythonCallbacksVideoFrameEnded, _mCorePythonCallbacksCoreCrashed, _mCorePythonCallbacksSleep, _mCorePythonCallbacksKeysRead \vert{}
| `src\platform\qt\CoreManager.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\CoreManager.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setConfig, setMultiplayerController, setPreload, coreLoaded \vert{}
| `src\platform\qt\ShaderSelector.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ShaderSelector.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: saveSettings, refreshShaders, clear, revert, selectShader \vert{}
| `src\platform\qt\ShortcutModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ShortcutModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, columnCount, rowCount, addRowNamed, clearMenu \vert{}
| `src\platform\qt\ShortcutView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ShortcutView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, setInputController, event, closeEvent, showEvent \vert{}
| `src\platform\test\libretro-replicated-pair-frontend.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _discardLog, _setup, _teardown \vert{}
| `src\script\engines\lua.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _luaDestroy, _luaIsScript, _luaSetGlobal, _luaLoad, _luaRun \vert{}
| `src\third-party\libpng\arm\filter_neon_intrinsics.c` \vert{} filter_neon_intrinsics.c - NEON optimised filter functions \vert{}
| `src\third-party\libpng\intel\filter_sse2_intrinsics.c` \vert{} filter_sse2_intrinsics.c - SSE2 optimized filter functions | funcs: store4, store3, png_read_filter_row_sub3_sse2, png_read_filter_row_sub4_sse2, png_read_filter_row_avg3_sse2 \vert{}
| `src\third-party\libpng\loongarch\filter_lsx_intrinsics.c` \vert{} filter_lsx_intrinsics.c - LSX optimized filter functions | funcs: png_read_filter_row_up_lsx \vert{}
| `src\third-party\libpng\mips\filter_mmi_inline_assembly.c` \vert{} filter_mmi_intrinsics.c - MMI optimized filter functions | funcs: png_read_filter_row_up_mmi, png_read_filter_row_sub3_mmi, png_read_filter_row_sub4_mmi, png_read_filter_row_avg3_mmi \vert{}
| `src\third-party\libpng\mips\filter_msa_intrinsics.c` \vert{} filter_msa_intrinsics.c - MSA optimised filter functions \vert{}
| `src\third-party\libpng\powerpc\filter_vsx_intrinsics.c` \vert{} filter_vsx_intrinsics.c - PowerPC optimised filter functions | funcs: png_read_filter_row_up_vsx \vert{}
| `src\third-party\libpng\riscv\filter_rvv_intrinsics.c` \vert{} filter_rvv_intrinsics.c - RISC-V Vector optimized filter functions \vert{}

## Guardados y Backups (8)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `include\mgba\internal\gba\savedata.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASavedataInit, GBASavedataReset, GBASavedataDeinit, GBASavedataMask, GBASavedataUnmask \vert{}
| `src\gba\savedata.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _flashSwitchBank, _flashErase, _flashEraseSector, _ashesToAshes, GBASavedataInit \vert{}
| `src\platform\qt\LoadSaveState.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\LoadSaveState.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setInputController, setMode, setBackground, setDimensions, setLockIntegerScaling \vert{}
| `src\platform\qt\SaveConverter.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\SaveConverter.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: convert, refreshInputTypes, refreshOutputTypes, checkCanConvert, detectFromSavestate \vert{}
| `src\platform\qt\SavestateButton.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\SavestateButton.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: paintEvent \vert{}

## Biblioteca y Portadas (41)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `docs\four-swords-discovery-validation.md` \vert{} - \vert{}
| `include\mgba\core\library.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mLibraryDestroy, mLibraryLoadDirectory, mLibraryClear, mLibraryEntryFree, mLibraryAttachGameDB \vert{}
| `openspec\changes\archive\2026-08-01-fix-multipak-cable-discovery\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-fix-multipak-cable-discovery\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-fix-multipak-cable-discovery\specs\gba-multipak-cable-discovery\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-01-fix-multipak-cable-discovery\tasks.md` \vert{} - \vert{}
| `openspec\specs\gba-multipak-cable-discovery\spec.md` \vert{} - \vert{}
| `src\core\library.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mLibraryDeleteEntry, _mLibraryInsertEntry, _mLibraryAddEntry, _bindConstraints, _mLibraryTableVersion \vert{}
| `src\gba\cheats\gameshark.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBACheatEncryptGameShark, GBACheatDecryptGameShark, GBACheatReseedGameShark, GBACheatSetGameSharkVersion, GBACheatAddGameSharkRaw \vert{}
| `src\gba\cheats\gameshark.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBACheatEncryptGameShark, GBACheatDecryptGameShark, GBACheatReseedGameShark, GBACheatSetGameSharkVersion, GBACheatAddGameSharkRaw \vert{}
| `src\platform\qt\ApplicationUpdatePrompt.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ApplicationUpdatePrompt.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: startUpdate, promptRestart \vert{}
| `src\platform\qt\GameBoy.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GameBoy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\library\LibraryEntry.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\library\LibraryEntry.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: isNull \vert{}
| `src\platform\qt\library\LibraryGrid.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\library\LibraryGrid.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: selectEntry, setViewStyle, resetEntries, addEntries, updateEntries \vert{}
| `src\platform\qt\library\LibraryModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\library\LibraryModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: treeMode, setTreeMode, showFilename, setShowFilename, resetEntries \vert{}
| `src\platform\qt\ROMInfo.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: isZeroed \vert{}
| `src\platform\qt\ROMInfo.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\test\library.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: findGBARow, addTestGames1, addTestGames2, updateGame, removeGames1 \vert{}
| `src\third-party\libpng\contrib\examples\iccfrompng.c` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\third-party\zlib\contrib\minizip\crypt.h` \vert{} crypt.h -- base code for crypt/uncrypt ZIPfile | funcs: decrypt_byte, update_keys, init_keys \vert{}
| `src\third-party\zlib\contrib\minizip\ioapi.c` \vert{} ioapi.h -- IO base function header for compress/uncompress .zip | funcs: fill_zlib_filefunc64_32_def_from_filefunc32 \vert{}
| `src\third-party\zlib\contrib\minizip\ioapi.h` \vert{} ioapi.h -- IO base function header for compress/uncompress .zip \vert{}
| `src\third-party\zlib\contrib\minizip\iowin32.c` \vert{} iowin32.c -- IO base function header for compress/uncompress .zip | funcs: win32_translate_open_mode \vert{}
| `src\third-party\zlib\contrib\minizip\iowin32.h` \vert{} iowin32.h -- IO base function header for compress/uncompress .zip \vert{}
| `src\third-party\zlib\contrib\minizip\miniunz.c` \vert{} In darwin and perhaps other BSD variants off_t is a 64 bit value, hence no need for specifi | funcs: change_file_date, mymkdir, makedir \vert{}
| `src\third-party\zlib\contrib\minizip\minizip.c` \vert{} In darwin and perhaps other BSD variants off_t is a 64 bit value, hence no need for specifi | funcs: filetime, check_exist_file \vert{}
| `src\third-party\zlib\contrib\minizip\mztools.c` \vert{} File entry \vert{}
| `src\third-party\zlib\contrib\minizip\mztools.h` \vert{} Repair a ZIP file (missing central directory) \vert{}
| `src\third-party\zlib\contrib\minizip\unzip.c` \vert{} unzip.c -- IO for uncompress .zip files using zlib \vert{}
| `src\third-party\zlib\contrib\minizip\unzip.h` \vert{} unzip.h -- IO for uncompress .zip files using zlib \vert{}
| `src\third-party\zlib\contrib\minizip\zip.c` \vert{} zip.c -- IO on .zip files using zlib \vert{}
| `src\third-party\zlib\contrib\minizip\zip.h` \vert{} zip.h -- IO on .zip files using zlib \vert{}
| `src\third-party\zlib\test\infcover.c` \vert{} infcover.c -- test zlib's inflate routines with full code coverage | funcs: mem_free, mem_setup \vert{}
| `src\third-party\zlib\test\minigzip.c` \vert{} minigzip.c -- simulate gzip using the zlib compression library | funcs: pwinerror \vert{}
| `src\util\vfs\vfs-zip.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vfzClose, _vfzUnmap, _vfzTruncate, _vfzSync, _vdzClose \vert{}
| `tools\four-swords-discovery\README.md` \vert{} - \vert{}

## Otros (711)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `CODE_OF_CONDUCT.md` \vert{} - \vert{}
| `CONTRIBUTING.md` \vert{} - \vert{}
| `docs\gba-replica-bundle.md` \vert{} - \vert{}
| `docs\gba-sio-characterization.md` \vert{} - \vert{}
| `docs\protocol-v1-retirement.md` \vert{} - \vert{}
| `docs\replicated-pair-android-feasibility.md` \vert{} - \vert{}
| `docs\replicated-pair-scheduler-spike.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-harden-protocol-v2-determinism-latency\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-harden-protocol-v2-determinism-latency\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-harden-protocol-v2-determinism-latency\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-remove-protocol-v1-runtime\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-remove-protocol-v1-runtime\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-02-remove-protocol-v1-runtime\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\brainstorm.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\design.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\plan.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\proposal.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\retrospective.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\specs\public-alpha-distribution\spec.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\tasks.md` \vert{} - \vert{}
| `openspec\changes\archive\2026-08-07-prepare-public-alpha-sharing\verify.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\README.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\README.zh-TW.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\brainstorm.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\design.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\plan.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\proposal.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\retrospective.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\spec.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\tasks.md` \vert{} - \vert{}
| `openspec\schemas\superpowers-bridge\templates\verify.md` \vert{} - \vert{}
| `openspec\specs\public-alpha-distribution\spec.md` \vert{} - \vert{}
| `PORTING.md` \vert{} Thread support \vert{}
| `README.md` \vert{} - \vert{}
| `README_DE.md` \vert{} - \vert{}
| `README_ES.md` \vert{} - \vert{}
| `README_JP.md` \vert{} - \vert{}
| `README_ZH_CN.md` \vert{} - \vert{}
| `ROADMAP.md` \vert{} - \vert{}
| `SECURITY.md` \vert{} - \vert{}
| `src\arm\arm.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ARMSetPrivilegeMode, ARMInit, ARMDeinit, ARMSetComponents, ARMHotplugAttach \vert{}
| `src\arm\debugger\cli-debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _printStatus, _disassembleArm, _disassembleThumb, _setBreakpointARM, _setBreakpointThumb \vert{}
| `src\arm\debugger\debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ARMDecodeCombined, ARMDebuggerUpdateStackTraceInternal \vert{}
| `src\arm\debugger\memory-debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _checkWatchpoints, ARMDebuggerInstallMemoryShim, ARMDebuggerRemoveMemoryShim \vert{}
| `src\arm\decoder.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _decodeRegister, _decodeRegisterList, _decodePSR, _decodePCRelative, _decodeMemory \vert{}
| `src\arm\decoder-arm.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\arm\decoder-thumb.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\arm\isa-arm.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _shiftLSL, _shiftLSR, _shiftASR, _shiftROR, _immediate \vert{}
| `src\arm\isa-thumb.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\debugger\access-logger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mDebuggerAccessLoggerEntered \vert{}
| `src\debugger\cli-debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _doTrace, _breakInto, _continue, _disassemble, _next \vert{}
| `src\debugger\cli-debugger-scripting.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: CLIScriptEngineInit, CLIScriptEngineDeinit, CLIScriptEngineIsScript, CLIScriptEngineLoadScript, CLIScriptEngineRun \vert{}
| `src\debugger\cli-el-backend.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _breakIntoDefault, CLIDebuggerEditLinePrintf, CLIDebuggerEditLineInit, CLIDebuggerEditLineDeinit \vert{}
| `src\debugger\debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mDebuggerInit, _mDebuggerDeinit, mDebuggerInit, mDebuggerDeinit, mDebuggerAttach \vert{}
| `src\debugger\gdb-stub.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sendMessage, _gdbStubDeinit, _gdbStubEntered, _gdbStubPoll, _gdbStubWait \vert{}
| `src\debugger\parser.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _lexOperator, _lexValue \vert{}
| `src\debugger\stack-trace.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mStackTraceInit, mStackTraceDeinit, mStackTraceClear, mStackTraceFormatFrame, mStackTracePop \vert{}
| `src\debugger\symbols.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mDebuggerSymbolTableDestroy, mDebuggerSymbolLookup, mDebuggerSymbolAdd, mDebuggerSymbolRemove, mDebuggerLoadARMIPSSymbols \vert{}
| `src\debugger\test\lexer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\debugger\test\parser.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: parseSetup, parseTeardown \vert{}
| `src\feature\commandline.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _parseGraphicsArg, _parseLongGraphicsArg, _applyGraphicsArgs, _tableInsert, _tableApply \vert{}
| `src\feature\ffmpeg\ffmpeg-common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\feature\ffmpeg\ffmpeg-decoder.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: FFmpegDecoderInit, FFmpegDecoderOpen, FFmpegDecoderClose, FFmpegDecoderIsOpen, FFmpegDecoderRead \vert{}
| `src\feature\ffmpeg\ffmpeg-decoder.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: FFmpegDecoderInit, FFmpegDecoderOpen, FFmpegDecoderClose, FFmpegDecoderIsOpen, FFmpegDecoderRead \vert{}
| `src\feature\ffmpeg\ffmpeg-encoder.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _ffmpegPostVideoFrame, _ffmpegPostAudioFrame, _ffmpegSetVideoDimensions, _ffmpegSetAudioRate, _ffmpegWriteAudioFrame \vert{}
| `src\feature\ffmpeg\ffmpeg-encoder.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: FFmpegEncoderInit, FFmpegEncoderSetAudio, FFmpegEncoderSetVideo, FFmpegEncoderSetContainer, FFmpegEncoderSetDimensions \vert{}
| `src\feature\ffmpeg\ffmpeg-scale.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: FFmpegScale \vert{}
| `src\feature\ffmpeg\ffmpeg-scale.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: FFmpegScale \vert{}
| `src\feature\proxy-backend.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mVideoProxyBackendInit, _mVideoProxyBackendDeinit, _mVideoProxyBackendSetLayerDimensions, _mVideoProxyBackendLayerDimensions, _mVideoProxyBackendSwap \vert{}
| `src\feature\sqlite3\no-intro.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: NoIntroDBLoadClrMamePro \vert{}
| `src\feature\sqlite3\no-intro.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: NoIntroDBLoadClrMamePro, NoIntroDBDestroy, NoIntroDBLookupGameByCRC, NoIntroDBLookupGameByMD5, NoIntroDBLookupGameBySHA1 \vert{}
| `src\feature\thread-proxy.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mVideoThreadProxyInit, mVideoThreadProxyReset, mVideoThreadProxyDeinit, _writeData, _readData \vert{}
| `src\feature\updater.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _updateListSections, _updateUpdate, _updateList, _updateMatch, mUpdaterInit \vert{}
| `src\feature\video-backend.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: VideoBackendGetFrame, VideoBackendGetFrameSize, VideoBackendRecenter \vert{}
| `src\feature\video-logger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _writeData, _writeNull, _readData, mVideoLoggerRendererCreate, mVideoLoggerRendererInit \vert{}
| `src\gb\cheats.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBCheatSetCopyProperties, GBCheatParseDirectives, GBCheatDumpDirectives, GBCheatAddLine, GBCheatAddCodebreaker \vert{}
| `src\gb\debugger\cli.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBCLIDebuggerInit, _GBCLIDebuggerCustom, _frame, _load, _save \vert{}
| `src\gb\debugger\debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _printStatus \vert{}
| `src\gb\debugger\symbols.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBLoadSymbols \vert{}
| `src\gb\extra\proxy.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoProxyRendererInit, GBVideoProxyRendererDeinit, GBVideoProxyRendererWriteSGBPacket, GBVideoProxyRendererWriteVRAM, GBVideoProxyRendererWriteOAM \vert{}
| `src\gb\gb.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBInit, GBDeinit, GBInterruptHandlerInit, GBProcessEvents, GBSetInterrupts \vert{}
| `src\gb\io.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _writeSGBBits, GBIOInit, GBIOReset \vert{}
| `src\gb\mbc.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBMBCNone, GBMBCSwitchBank, GBMBCSwitchBank0, GBMBCSwitchHalfBank, _isMulticart \vert{}
| `src\gb\mbc\huc-3.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _latchHuC3Rtc, _huc3Commit, _GBHuC3 \vert{}
| `src\gb\mbc\licensed.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBMMM01, _GBHuC1 \vert{}
| `src\gb\mbc\mbc.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBMBC6MapChip, _GBMBCLatchRTC, _GBMBC1Update, _GBMBC1, _GBMBC2 \vert{}
| `src\gb\mbc\mbc-private.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBMBC1, _GBMBC2, _GBMBC3, _GBMBC5, _GBMBC6 \vert{}
| `src\gb\mbc\pocket-cam.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBPocketCamCapture, _GBPocketCam \vert{}
| `src\gb\mbc\tama5.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _tama6DMYToDayOfYear, _tama6DayOfYearToMonth, _tama6DayOfYearToDayOfMonth, _latchTAMA6Rtc \vert{}
| `src\gb\mbc\unlicensed.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBWisdomTree, _GBPKJD, _ntOldMulticart \vert{}
| `src\gb\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _pristineCow, GBSetActiveRegion, _GBMemoryDMAService, _GBMemoryHDMAService, GBMemoryInit \vert{}
| `src\gb\overrides.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gb\renderers\cache-set.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoCacheInit, GBVideoCacheAssociate, mapParserDMG0, mapParserDMG1, mapParserCGB0 \vert{}
| `src\gb\renderers\software.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoSoftwareRendererInit, GBVideoSoftwareRendererDeinit, GBVideoSoftwareRendererWriteSGBPacket, GBVideoSoftwareRendererWritePalette, GBVideoSoftwareRendererWriteVRAM \vert{}
| `src\gb\serialize.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBSerialize, GBDeserialize \vert{}
| `src\gb\sio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBSIOProcessEvents, GBSIOInit, GBSIOReset, GBSIODeinit, GBSIOSetDriver \vert{}
| `src\gb\sio\lockstep.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBSIOLockstepNodeInit, GBSIOLockstepNodeDeinit, GBSIOLockstepNodeWriteSB, _GBSIOLockstepNodeProcessEvents, GBSIOLockstepInit \vert{}
| `src\gb\sio\printer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBPrinterInit, GBPrinterDeinit, GBPrinterWriteSB, GBPrinterCreate \vert{}
| `src\gb\test\gbx.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gb\test\mbc.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gb\test\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gb\timer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBTimerIRQ, _GBTimerDivIncrement, _GBTimerUpdate, GBTimerReset, GBTimerDivReset \vert{}
| `src\gb\video.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBVideoDummyRendererInit, GBVideoDummyRendererDeinit, GBVideoDummyRendererWriteSGBPacket, GBVideoDummyRendererWritePalette, GBVideoDummyRendererWriteVRAM \vert{}
| `src\gba\bios.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _unLz77, _unHuffman, _unRl, _unFilter, _unBitPack \vert{}
| `src\gba\cart\ereader.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _eReaderReset, _eReaderWriteControl0, _eReaderWriteControl1, _eReaderReadData, _eReaderReedSolomon \vert{}
| `src\gba\cart\gpio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _readPins, _outputPins, _rtcReadPins, _rtcBeginCommand, _rtcProcessByte \vert{}
| `src\gba\cart\matrix.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _remapMatrix, GBAMatrixReset, GBAMatrixWrite, GBAMatrixWrite16, GBAMatrixSerialize \vert{}
| `src\gba\cart\unlicensed.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _multicartSettle, GBAUnlCartInit, GBAUnlCartDetect, GBAUnlCartReset, GBAUnlCartUnload \vert{}
| `src\gba\cart\vfame.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _isInMirroredArea, _reorderBits, GBAVFameDetect \vert{}
| `src\gba\cheats.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _addBreakpoint, _removeBreakpoint, GBACheatSetDeinit, GBACheatAddSet, GBACheatRemoveSet \vert{}
| `src\gba\cheats\codebreaker.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _cbLoadByteswap, _cbStoreByteswap, _cbDecrypt, _cbReseed \vert{}
| `src\gba\cheats\parv3.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _parEndBlock, _parElseBlock, _addPAR3Cond, _addPAR3Special \vert{}
| `src\gba\cheats\parv3.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBACheatAddProActionReplayRaw, GBACheatProActionReplayProbability \vert{}
| `src\gba\debugger\cli.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _GBACLIDebuggerInit, _GBACLIDebuggerCustom, _frame, _load, _save \vert{}
| `src\gba\dma.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _dmaEvent, GBADMAService, GBADMAInit, GBADMAReset, _isValidDMASAD \vert{}
| `src\gba\extra\battlechip.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIOBattlechipGateInit, GBASIOBattlechipGateHandlesMode, GBASIOBattlechipGateConnectedDevices, GBASIOBattlechipGateFinishMultiplayer, GBASIOBattlechipGateCreate \vert{}
| `src\gba\extra\proxy.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoProxyRendererInit, GBAVideoProxyRendererReset, GBAVideoProxyRendererDeinit, GBAVideoProxyRendererLoadState, GBAVideoProxyRendererSaveState \vert{}
| `src\gba\gba.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAInit, GBACP0Process, GBACP14Write, GBAInterruptHandlerInit, GBAProcessEvents \vert{}
| `src\gba\hle-bios.c` \vert{} - \vert{}
| `src\gba\hle-bios.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\io.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _pristineCow, _agbPrintStore, GBASetActiveRegion, GBAMemoryInit, GBAMemoryDeinit \vert{}
| `src\gba\overrides.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\renderers\cache-set.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoCacheInit, GBAVideoCacheAssociate, mapParser0, mapParser2, GBAVideoCacheWriteDISPCNT \vert{}
| `src\gba\renderers\common.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoRendererCleanOAM \vert{}
| `src\gba\renderers\gl.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoGLRendererInit, GBAVideoGLRendererDeinit, GBAVideoGLRendererReset, GBAVideoGLRendererLoadState, GBAVideoGLRendererSaveState \vert{}
| `src\gba\renderers\software-bg.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoSoftwareRendererDrawBackgroundMode2, GBAVideoSoftwareRendererDrawBackgroundMode3, GBAVideoSoftwareRendererDrawBackgroundMode4 \vert{}
| `src\gba\renderers\software-mode0.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\gba\renderers\software-obj.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoSoftwareRendererPreprocessSprite \vert{}
| `src\gba\renderers\software-private.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoSoftwareRendererDrawBackgroundMode0, GBAVideoSoftwareRendererDrawBackgroundMode2, GBAVideoSoftwareRendererDrawBackgroundMode3, GBAVideoSoftwareRendererDrawBackgroundMode4, GBAVideoSoftwareRendererDrawBackgroundMode5 \vert{}
| `src\gba\renderers\video-software.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoSoftwareRendererInit, GBAVideoSoftwareRendererDeinit, GBAVideoSoftwareRendererReset, GBAVideoSoftwareRendererLoadState, GBAVideoSoftwareRendererSaveState \vert{}
| `src\gba\replica.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _store16, _store32, _store64, _saveTypeSize, _digestsEqual \vert{}
| `src\gba\replicated-pair.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _requestedId, _sleep, _wake, GBAReplicatedPairInit, _copyTemplateAssets \vert{}
| `src\gba\replicated-runtime.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAReplicatedRuntimeInit, _countAuthored, GBAReplicatedRuntimeFrameReady, GBAReplicatedRuntimeGetMetrics, GBAReplicatedRuntimeDeinit \vert{}
| `src\gba\serialize.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASerialize, GBADeserialize \vert{}
| `src\gba\sharkport.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _importSavedata, GBASavedataSharkPortPayloadSize \vert{}
| `src\gba\sio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _sioFinish, _switchMode, GBASIOInit, GBASIODeinit, GBASIOReset \vert{}
| `src\gba\sio\dolphin.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIODolphinInit, GBASIODolphinReset, GBASIODolphinSetMode, GBASIODolphinHandlesMode, GBASIODolphinConnectedDevices \vert{}
| `src\gba\sio\gbp.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _gbpSioHandlesMode, _gbpSioConnectedDevices, GBASIOPlayerInit, GBASIOPlayerReset, GBASIOPlayerCheckScreen \vert{}
| `src\gba\sio\lockstep.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBASIOLockstepDriverInit, GBASIOLockstepDriverDeinit, GBASIOLockstepDriverReset, GBASIOLockstepDriverLoadState, GBASIOLockstepDriverSaveState \vert{}
| `src\gba\test\cheats.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: cheatsSetup, cheatsTeardown \vert{}
| `src\gba\test\replica.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _makeRom, _destroyCore, _fillSource, _assertCoreEqual \vert{}
| `src\gba\test\replicated-pair.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _discardLog, _initFixture \vert{}
| `src\gba\test\replicated-pair-scheduler.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _discardLog, _cooperativeRequestedId, _cooperativeSleep, _cooperativeWake, _noopUser \vert{}
| `src\gba\test\sio.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _handlesMulti, _setMode, _connectedDevices, _deviceId, _finishMultiplayer \vert{}
| `src\gba\timer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBATimerUpdate, GBATimerUpdate0, GBATimerUpdate1, GBATimerUpdate2, GBATimerUpdate3 \vert{}
| `src\gba\video.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: GBAVideoDummyRendererInit, GBAVideoDummyRendererReset, GBAVideoDummyRendererDeinit, GBAVideoDummyRendererLoadState, GBAVideoDummyRendererSaveState \vert{}
| `src\platform\3ds\3ds-vfs.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vf3dClose, _vf3dUnmap, _vf3dTruncate, _vf3dSync, _vd3dClose \vert{}
| `src\platform\3ds\ctr-gpu.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ctrInitGpu, ctrDeinitGpu, ctrSetViewportSize, ctrFlushBatch, ctrActivateTexture \vert{}
| `src\platform\3ds\ctr-gpu.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ctrInitGpu, ctrDeinitGpu, ctrSetViewportSize, ctrActivateTexture, ctrTextureMultiply \vert{}
| `src\platform\3ds\ctru-heap.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: userAppInit \vert{}
| `src\platform\3ds\main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _initGpu, _cleanup \vert{}
| `src\platform\cmake\DebugStrip.cmake` \vert{} - \vert{}
| `src\platform\cmake\devkitPro.cmake` \vert{} - \vert{}
| `src\platform\cmake\ExportDirectory.cmake` \vert{} - \vert{}
| `src\platform\cmake\Findepoxy.cmake` \vert{} - \vert{}
| `src\platform\cmake\FindFeature.cmake` \vert{} - \vert{}
| `src\platform\cmake\FindFunction.cmake` \vert{} - \vert{}
| `src\platform\cmake\FindLuaJIT.cmake` \vert{} - \vert{}
| `src\platform\cmake\FindSDL2.cmake` \vert{} - \vert{}
| `src\platform\example\client-server\client.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\example\client-server\server.c` \vert{} This source file is placed into the public domain. | funcs: _mExampleRun, _log \vert{}
| `src\platform\headless-main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _headlessShutdown, _parseHeadlessOpts, _parseLongHeadlessOpts, _parseSwi, _headlessCheckResiger \vert{}
| `src\platform\opengl\gl.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _initTex, mGLContextInit, _setTexDims, mGLContextSetLayerDimensions, mGLContextLayerDimensions \vert{}
| `src\platform\opengl\gl.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGLContextCreate \vert{}
| `src\platform\opengl\gles2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGLES2ContextInit \vert{}
| `src\platform\opengl\gles2.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mGLES2ContextCreate, mGLES2ContextUseFramebuffer, mGLES2ShaderInit, mGLES2ShaderDeinit, mGLES2ShaderAttach \vert{}
| `src\platform\posix\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mappedMemoryFree \vert{}
| `src\platform\psp2\main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _drawStart, _drawEnd, _batteryState \vert{}
| `src\platform\psp2\perf.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: connectServer \vert{}
| `src\platform\psp2\psp2-common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\psp2\psp2-context.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPSP2MapKey, _sampleRotation, _setRumble \vert{}
| `src\platform\psp2\psp2-context.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPSP2Setup, mPSP2Teardown, mPSP2MapKey, mPSP2LoadROM, mPSP2UnloadROM \vert{}
| `src\platform\psp2\psp2-memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mappedMemoryFree \vert{}
| `src\platform\psp2\sce-vfs.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vfsceClose, _vfsceUnmap, _vfsceTruncate, _vfsceSync, _vdsceClose \vert{}
| `src\platform\python\engine.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPythonScriptEngineInit, mPythonScriptEngineDeinit, mPythonScriptEngineIsScript, mPythonScriptEngineLoadScript, mPythonScriptEngineRun \vert{}
| `src\platform\python\engine.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPythonSetup \vert{}
| `src\platform\python\lib.h` \vert{} funcs: mPythonLoadScript, mPythonRunPending, mPythonLookupSymbol, mPythonSetDebugger, mPythonDebuggerEntered \vert{}
| `src\platform\python\log.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _pyLogShim \vert{}
| `src\platform\python\log.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _pyLog \vert{}
| `src\platform\python\pycommon.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\python\vfs-py.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\python\vfs-py.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vfpClose, _vfpUnmap, _vfpTruncate, _vfpSync \vert{}
| `src\platform\qt\AbstractUpdater.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AbstractUpdater.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: checkUpdate, downloadUpdate, updateAvailable, updateDone, updateProgress \vert{}
| `src\platform\qt\Action.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\Action.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: connect, isEnabled, isActive, isExclusive, setExclusive \vert{}
| `src\platform\qt\ActionMapper.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ActionMapper.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: addMenu, addHiddenMenu, clearMenu, rebuildMenu, addSeparator \vert{}
| `src\platform\qt\ApplicationUpdater.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ApplicationUpdater.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setChannel \vert{}
| `src\platform\qt\ArchiveInspector.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ArchiveInspector.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AssetInfo.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AssetInfo.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: addCustomProperty, setCustomProperty, customLocation \vert{}
| `src\platform\qt\AssetTile.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AssetTile.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, setPalette, setBoundary, selectIndex, setFlip \vert{}
| `src\platform\qt\AssetView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\AssetView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updateTiles, compositeTile, lookupObj, updateTilesGBA \vert{}
| `src\platform\qt\BattleChipModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\BattleChipModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: rowCount, removeRows, dropMimeData, flavor, setFlavor \vert{}
| `src\platform\qt\BattleChipUpdater.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\BattleChipUpdater.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\BattleChipView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\BattleChipView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setFlavor, insertChip, reinsert, resort, advanceFrameCounter \vert{}
| `src\platform\qt\CheatsModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\CheatsModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setData, columnCount, rowCount, removeAt, beginAppendRow \vert{}
| `src\platform\qt\CheatsView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\CheatsView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: eventFilter, load, save, addSet, removeSet \vert{}
| `src\platform\qt\CheckBoxDelegate.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\CheckBoxDelegate.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: paint \vert{}
| `src\platform\qt\DebuggerConsole.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\DebuggerConsole.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: postLine, repeat, updatePaused \vert{}
| `src\platform\qt\DiscordCoordinator.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updatePresence, init, deinit, gameStarted, gameStopped \vert{}
| `src\platform\qt\DiscordCoordinator.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: init, deinit, gameStarted, gameStopped \vert{}
| `src\platform\qt\Display.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\Display.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setDriver, isAspectRatioLocked, isIntegerScalingLocked, hasInterframeBlending, isFiltered \vert{}
| `src\platform\qt\DisplayGL.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: qHash \vert{}
| `src\platform\qt\DisplayGL.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: qHash, setTex, setVBO, setMessagePainter, setShowOSD \vert{}
| `src\platform\qt\DisplayQt.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: origin, screenOrigin \vert{}
| `src\platform\qt\DisplayQt.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: startDrawing, isDrawing, supportsShaders, setMaximumSize, stopDrawing \vert{}
| `src\platform\qt\DolphinConnector.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\DolphinConnector.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: attach, detach, updateAttached \vert{}
| `src\platform\qt\ForwarderGenerator.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ForwarderGenerator.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setTitle, setRom, setImage, rebuild, buildComplete \vert{}
| `src\platform\qt\ForwarderGenerator3DS.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ForwarderGenerator3DS.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: rebuild, extractCia, extractCxi, extractExefs, processCxi \vert{}
| `src\platform\qt\ForwarderGeneratorVita.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ForwarderGeneratorVita.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: rebuild, copyAssets, writeSfo, injectImage \vert{}
| `src\platform\qt\ForwarderView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ForwarderView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: build, validate, setSystem, connectBrowseButton, selectImage \vert{}
| `src\platform\qt\FrameView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\FrameView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: selectLayer, disableLayer, exportFrame, reset, updateTilesGBA \vert{}
| `src\platform\qt\GBAApp.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GBAApp.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: parseNoIntroDB, reloadGameDB, removeWorkerJob, waitOnJob, initMultiplayer \vert{}
| `src\platform\qt\GBAOverride.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GBAOverride.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: identify, save \vert{}
| `src\platform\qt\GBOverride.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GBOverride.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: identify, save \vert{}
| `src\platform\qt\GDBWindow.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GDBWindow.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: portChanged, bindAddressChanged, started, stopped, failed \vert{}
| `src\platform\qt\GIFView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\GIFView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, startRecording, stopRecording, recordingStarted, recordingStopped \vert{}
| `src\platform\qt\HistoryLineEdit.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\HistoryLineEdit.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: activeIndex, setModel, indexChanged, linePosted, emptyLinePosted \vert{}
| `src\platform\qt\IOViewer.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\IOViewer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: valueChanged, updateRegister, selectRegister, buttonPressed, bitFlipped \vert{}
| `src\platform\qt\Log.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\Log.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setDefaultTarget, postLog \vert{}
| `src\platform\qt\LogConfigModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\LogConfigModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setData, columnCount, rowCount, reset, save \vert{}
| `src\platform\qt\LogView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\LogView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: levelsEnabled, levelsDisabled, postLog, setLevels, clear \vert{}
| `src\platform\qt\LogWidget.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\LogWidget.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setNewlineTerminated, warn, error, echo \vert{}
| `src\platform\qt\main.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MapView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MapView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: exportMap, copyMap, selectMap, selectTile, eventFilter \vert{}
| `src\platform\qt\MemoryAccessLogModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryAccessLogModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: columnCount, rowCount, updateSelection, update, setSegment \vert{}
| `src\platform\qt\MemoryAccessLogView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryAccessLogView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updateRegion, selectFile, start, stop, load \vert{}
| `src\platform\qt\MemoryDump.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryDump.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setSegment, setAddress, setByteCount, save \vert{}
| `src\platform\qt\MemoryModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, setRegion, setSegment, setAlignment, alignment \vert{}
| `src\platform\qt\MemorySearch.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemorySearch.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: refresh, search, searchWithin, openMemory, createParams \vert{}
| `src\platform\qt\MemoryView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MemoryView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setWidth, update, jumpToAddress, setIndex, setSegment \vert{}
| `src\platform\qt\MessagePainter.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\MessagePainter.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: resize, paint, setScaleFactor, showMessage, clearMessage \vert{}
| `src\platform\qt\ObjView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ObjView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: exportObj, copyObj, selectObj, translateIndex, updateTilesGBA \vert{}
| `src\platform\qt\OpenGLBug.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: glContextHasBug \vert{}
| `src\platform\qt\OpenGLBug.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: glContextHasBug \vert{}
| `src\platform\qt\Override.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: identify, save \vert{}
| `src\platform\qt\OverrideView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\OverrideView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, saveOverride, recheck, updateOverrides, gameStarted \vert{}
| `src\platform\qt\PaletteView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\PaletteView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updatePalette, selectIndex, exportPalette \vert{}
| `src\platform\qt\PrinterView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\PrinterView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: donePrinting, save, copy, clear, printImage \vert{}
| `src\platform\qt\RegisterView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\RegisterView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updateRegisters, addRegisters, updateRegistersARM, updateRegistersSM83 \vert{}
| `src\platform\qt\ReportView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\ReportView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: generateReport, save, setShownReport, rebuildModel, openBugReportPage \vert{}
| `src\platform\qt\RotatedHeaderView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\RotatedHeaderView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: paintSection \vert{}
| `src\platform\qt\scripting\AutorunScriptModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\AutorunScriptModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: registerMetaTypes, deserialize, rowCount, setData, removeRows \vert{}
| `src\platform\qt\scripting\AutorunScriptView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\AutorunScriptView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: removeScript, addScript, moveUp, moveDown \vert{}
| `src\platform\qt\scripting\ScriptingTextBuffer.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\ScriptingTextBuffer.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setBufferName, print, clear, setSize, moveCursor \vert{}
| `src\platform\qt\scripting\ScriptingTextBufferModel.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\ScriptingTextBufferModel.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: attachToContext, rowCount, textBufferCreated, reset, bufferNameChanged \vert{}
| `src\platform\qt\scripting\ScriptingView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\scripting\ScriptingView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: submitRepl, load, loadMostRecent, controllerReset, selectBuffer \vert{}
| `src\platform\qt\SensorView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\SensorView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, eventFilter, event, updateSensors, setLuminanceValue \vert{}
| `src\platform\qt\SettingsView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\SettingsView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: biosLoaded, audioDriverChanged, displayDriverChanged, cameraDriverChanged, cameraChanged \vert{}
| `src\platform\qt\Swatch.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\Swatch.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setDimensions, setSize, setColor, indexPressed \vert{}
| `src\platform\qt\test\autoscript.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: addEntries, checkScripts, initTestCase, init, cleanup \vert{}
| `src\platform\qt\test\spanset.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: debugSpans, oneSpan, twoSpans, mergeSpans \vert{}
| `src\platform\qt\TilePainter.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\TilePainter.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: clearTile, setTile, setTileCount, setTileMagnification, indexPressed \vert{}
| `src\platform\qt\TileView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\TileView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: updatePalette, exportTiles, exportTile, copyTiles, copyTile \vert{}
| `src\platform\qt\utils.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: convertAddress, extractMatchingFile \vert{}
| `src\platform\qt\utils.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: convertAddress, lockAspectRatio, lockIntegerScaling, extractMatchingFile, merge \vert{}
| `src\platform\qt\VFileDevice.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: close, unmap, truncate, sync \vert{}
| `src\platform\qt\VFileDevice.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: close, seek, resize, copyFile \vert{}
| `src\platform\qt\VideoDumper.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\VideoDumper.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: present, imageAvailable \vert{}
| `src\platform\qt\VideoProxy.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\VideoProxy.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: attach, detach, setBlocking, setProxiedBackend, dataAvailable \vert{}
| `src\platform\qt\VideoView.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\VideoView.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setController, startRecording, stopRecording, setNativeResolution, recordingStarted \vert{}
| `src\platform\qt\Window.cpp` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\qt\Window.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: setConfig, argumentsPassed, resizeFrame, updateMultiplayerStatus, updateMultiplayerActive \vert{}
| `src\platform\sdl\gl-common.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLGLDoViewport, mSDLGLCommonSwap, mSDLGLCommonLoadBackground, mSDLGLCommonInit, mSDLGLCommonRunloop \vert{}
| `src\platform\sdl\gl-common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLGLDoViewport, mSDLGLCommonSwap, mSDLGLCommonInit, mSDLGLCommonRunloop, mSDLGLCommonLoadBackground \vert{}
| `src\platform\sdl\gles2-sdl.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLGLES2Init, mSDLGLES2Deinit, mSDLGLES2Create \vert{}
| `src\platform\sdl\gl-sdl.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLGLInit, mSDLGLDeinit, mSDLGLCreate \vert{}
| `src\platform\sdl\main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLDeinit, mSDLRun, _loadState \vert{}
| `src\platform\sdl\main.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLSWCreate, mSDLGLCreate, mSDLGLES2Create \vert{}
| `src\platform\sdl\sdl-common.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\sdl\sdl-events.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mSDLSetRumble, _mSDLRotationSample, mSDLInitEvents, mSDLDeinitEvents \vert{}
| `src\platform\sdl\sdl-events.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLInitEvents, mSDLDeinitEvents, mSDLAttachPlayer, mSDLDetachPlayer, mSDLEventsLoadConfig \vert{}
| `src\platform\sdl\sw-sdl1.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLSWInit, mSDLSWRunloop, mSDLSWDeinit, mSDLSWCreate \vert{}
| `src\platform\sdl\sw-sdl2.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mSDLSWInit, mSDLSWRunloop, mSDLSWDeinit, mSDLSWCreate \vert{}
| `src\platform\switch\main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: eglInit \vert{}
| `src\platform\test\fuzz-main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _fuzzRunloop, _fuzzShutdown, _parseFuzzOpts \vert{}
| `src\platform\test\perf-main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mPerfRunloop, _mPerfShutdown, _parsePerfOpts, _log, _mPerfRunCore \vert{}
| `src\platform\test\tbl-fuzz-main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\platform\wii\main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mapKey, _retraceCallback, _postAudioBuffer, _audioRateChanged, _audioDMA \vert{}
| `src\platform\windows\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mappedMemoryFree \vert{}
| `src\platform\windows\vfs-w32.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vdwClose, _vdwRewind, _vdwDeleteFile \vert{}
| `src\script\canvas.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptCanvasLayerDestroy, mScriptCanvasLayerUpdate, _getNextAvailableOverlay, mScriptCanvasContextDeinit, mScriptCanvasUpdateBackend \vert{}
| `src\script\console.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptConsoleLog, mScriptConsoleWarn, mScriptConsoleError, mScriptContextAttachLogger, mScriptContextDetachLogger \vert{}
| `src\script\context.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _createTLS, _engineContextDestroy, _engineAddGlobal, _contextAddGlobal, _contextRemoveGlobal \vert{}
| `src\script\image.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mPainterSetBlend, _mPainterSetFill, _mPainterSetFillColor, _mPainterSetStrokeWidth, _mPainterSetStrokeColor \vert{}
| `src\script\stdlib.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _mScriptCallbackRemove \vert{}
| `src\script\storage.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mScriptStorageBucketDeinit, mScriptStorageBucketSet, mScriptStorageBucketSetVoid, mScriptStorageBucketSetSInt, mScriptStorageBucketSetUInt \vert{}
| `src\script\test.h` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\script\test\classes.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: testAv0, testAv1, testAv2, testDeinit, testSetS \vert{}
| `src\script\test\context.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\script\test\image.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\script\test\lua.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: identityInt, addInts, testV0, testV1 \vert{}
| `src\script\test\stdlib.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _tableIncrement \vert{}
| `src\script\test\storage.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\script\test\types.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: voidOne, discard, identityInt, addInts, subInts \vert{}
| `src\script\types.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _allocList, _freeList, _allocTable, _freeTable, _deinitTableValue \vert{}
| `src\sm83\debugger\cli-debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _printStatus, _disassemble, _printFlags \vert{}
| `src\sm83\debugger\debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _destroyBreakpoint, _destroyWatchpoint, SM83DebuggerCheckBreakpoints, SM83DebuggerInit, SM83DebuggerDeinit \vert{}
| `src\sm83\debugger\memory-debugger.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _checkWatchpoints, SM83DebuggerInstallMemoryShim, SM83DebuggerRemoveMemoryShim \vert{}
| `src\sm83\decoder.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\sm83\isa-sm83.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83WriteHL, SM83WriteBC, SM83WriteDE \vert{}
| `src\sm83\sm83.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SM83Init, SM83Deinit, SM83SetComponents, SM83HotplugAttach, SM83HotplugDetach \vert{}
| `src\third-party\discord-rpc\include\discord_register.h` \vert{} funcs: Discord_Register, Discord_RegisterSteamGame \vert{}
| `src\third-party\discord-rpc\include\discord_rpc.h` \vert{} clang-format off | funcs: Discord_Initialize, Discord_Shutdown, Discord_RunCallbacks, Discord_UpdateConnection, Discord_UpdatePresence \vert{}
| `src\third-party\discord-rpc\include\mingw-std-threads\README.md` \vert{} - \vert{}
| `src\third-party\discord-rpc\include\rapidjson\allocators.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Free, Clear \vert{}
| `src\third-party\discord-rpc\include\rapidjson\document.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\encodedstream.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush, HasBOM \vert{}
| `src\third-party\discord-rpc\include\rapidjson\encodings.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Encode, Decode, Validate, PutBOM \vert{}
| `src\third-party\discord-rpc\include\rapidjson\error\en.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\error\error.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: IsError, Clear \vert{}
| `src\third-party\discord-rpc\include\rapidjson\filereadstream.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush, Read \vert{}
| `src\third-party\discord-rpc\include\rapidjson\filewritestream.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: PutN, Flush \vert{}
| `src\third-party\discord-rpc\include\rapidjson\fwd.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\biginteger.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\diyfp.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: NormalizedBoundaries \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\dtoa.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: GrisuRound, DigitGen, Grisu2 \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\ieee754.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Sign, Exponent, IsNan, IsInf, IsNanOrInf \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\itoa.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\meta.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\pow10.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\regex.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: IsValid, Match, Search \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\stack.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Swap, Clear, ShrinkToFit, Reserve \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\strfunc.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: CountStringCodePoint \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\strtod.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: CheckWithinHalfULP, StrtodFast, StrtodDiyFp \vert{}
| `src\third-party\discord-rpc\include\rapidjson\internal\swap.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Swap \vert{}
| `src\third-party\discord-rpc\include\rapidjson\istreamwrapper.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush \vert{}
| `src\third-party\discord-rpc\include\rapidjson\memorybuffer.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush, Clear, ShrinkToFit, PutN \vert{}
| `src\third-party\discord-rpc\include\rapidjson\memorystream.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush \vert{}
| `src\third-party\discord-rpc\include\rapidjson\msinttypes\inttypes.h` \vert{} ISO C9x  compliant inttypes.h for Microsoft Visual Studio \vert{}
| `src\third-party\discord-rpc\include\rapidjson\msinttypes\stdint.h` \vert{} ISO C9x  compliant stdint.h for Microsoft Visual Studio \vert{}
| `src\third-party\discord-rpc\include\rapidjson\ostreamwrapper.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush \vert{}
| `src\third-party\discord-rpc\include\rapidjson\pointer.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\prettywriter.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Null, Bool, Uint, Int64, Uint64 \vert{}
| `src\third-party\discord-rpc\include\rapidjson\rapidjson.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\reader.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. \vert{}
| `src\third-party\discord-rpc\include\rapidjson\schema.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available-> | funcs: PrintInvalidKeyword, PrintInvalidDocument, PrintValidatorPointers \vert{}
| `src\third-party\discord-rpc\include\rapidjson\stream.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Flush, PutReserve, PutUnsafe, PutN \vert{}
| `src\third-party\discord-rpc\include\rapidjson\stringbuffer.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: PutUnsafe, Flush, Clear, ShrinkToFit, Reserve \vert{}
| `src\third-party\discord-rpc\include\rapidjson\writer.h` \vert{} Tencent is pleased to support the open source community by making RapidJSON available. | funcs: Reset, IsComplete, GetMaxDecimalPlaces \vert{}
| `src\third-party\discord-rpc\README.md` \vert{} - \vert{}
| `src\third-party\discord-rpc\src\backoff.h` \vert{} funcs: reset \vert{}
| `src\third-party\discord-rpc\src\connection.h` \vert{} This is to wrap the platform specific kinds of connect/read/write. | funcs: GetProcessId, Destroy, Open, Close, Write \vert{}
| `src\third-party\discord-rpc\src\connection_unix.cpp` \vert{} static*/ BaseConnection* BaseConnection::Create() | funcs: GetProcessId \vert{}
| `src\third-party\discord-rpc\src\connection_win.cpp` \vert{} static*/ BaseConnection* BaseConnection::Create() | funcs: GetProcessId \vert{}
| `src\third-party\discord-rpc\src\discord_register_linux.cpp` \vert{} we want to register games so we can run them from Discord client as discord-<appid>:// | funcs: Mkdir, Discord_Register, Discord_RegisterSteamGame \vert{}
| `src\third-party\discord-rpc\src\discord_register_win.cpp` \vert{} Updated fixes for MinGW and WinXP | funcs: Discord_RegisterW, Discord_Register, Discord_RegisterSteamGame \vert{}
| `src\third-party\discord-rpc\src\discord_rpc.cpp` \vert{} snowflake (64bit int), turned into a ascii decimal string, at most 20 chars +1 null | funcs: Copy, Discord_UpdateConnection, Start, Notify, Stop \vert{}
| `src\third-party\discord-rpc\src\dllmain.cpp` \vert{} outsmart GCC's missing-declarations warning \vert{}
| `src\third-party\discord-rpc\src\msg_queue.h` \vert{} A simple queue. No locks, but only works with a single thread as producer and a single thre | funcs: CommitAdd, HavePendingSends, CommitSend \vert{}
| `src\third-party\discord-rpc\src\rpc_connection.cpp` \vert{} static*/ RpcConnection* RpcConnection::Create(const char* applicationId) \vert{}
| `src\third-party\discord-rpc\src\rpc_connection.h` \vert{} I took this from the buffer size libuv uses for named pipes; I suspect ours would usually b | funcs: Destroy, IsOpen, Open, Close, Write \vert{}
| `src\third-party\discord-rpc\src\serialization.cpp` \vert{} dest++ = '0'; | funcs: NumberToString, WriteKey, WriteOptionalString, JsonWriteNonce \vert{}
| `src\third-party\discord-rpc\src\serialization.h` \vert{} if only there was a standard library function for this | funcs: Free, Flush \vert{}
| `src\third-party\inih\ini.c` \vert{} inih -- simple .INI file parser | funcs: ini_parse_stream \vert{}
| `src\third-party\inih\ini.h` \vert{} inih -- simple .INI file parser | funcs: ini_parse, ini_parse_file, ini_parse_stream, ini_parse_string \vert{}
| `src\third-party\inih\README.md` \vert{} https://github.com/Blandinium/inih | funcs: handler \vert{}
| `src\third-party\libpng\arm\arm_init.c` \vert{} arm_init.c - NEON optimised filter functions | funcs: png_have_neon \vert{}
| `src\third-party\libpng\arm\palette_neon_intrinsics.c` \vert{} palette_neon_intrinsics.c - NEON optimised palette expansion functions \vert{}
| `src\third-party\libpng\ci\README.md` \vert{} - \vert{}
| `src\third-party\libpng\contrib\arm-neon\android-ndk.c` \vert{} contrib/arm-neon/android-ndk.c \vert{}
| `src\third-party\libpng\contrib\arm-neon\linux.c` \vert{} contrib/arm-neon/linux.c \vert{}
| `src\third-party\libpng\contrib\arm-neon\linux-auxv.c` \vert{} contrib/arm-neon/linux-auxv.c \vert{}
| `src\third-party\libpng\contrib\examples\pngpixel.c` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\third-party\libpng\contrib\examples\pngtopng.c` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\third-party\libpng\contrib\examples\simpleover.c` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\third-party\libpng\contrib\gregbook\readpng.c` \vert{} future versions of libpng will provide this macro: | funcs: readpng_version_info, readpng_init, readpng_get_bgcolor \vert{}
| `src\third-party\libpng\contrib\gregbook\readpng.h` \vert{} prototypes for public functions in readpng.c | funcs: readpng_version_info, readpng_init, readpng_get_bgcolor, readpng_cleanup \vert{}
| `src\third-party\libpng\contrib\gregbook\readpng2.c` \vert{} local prototypes | funcs: readpng2_info_callback, readpng2_row_callback, readpng2_end_callback, readpng2_error_handler, readpng2_warning_handler \vert{}
| `src\third-party\libpng\contrib\gregbook\readpng2.h` \vert{} prototypes for public functions in readpng2.c | funcs: readpng2_version_info, readpng2_check_sig, readpng2_init, readpng2_decode_data, readpng2_cleanup \vert{}
| `src\third-party\libpng\contrib\gregbook\readppm.c` \vert{} return value = 0 for success, 1 for bad sig, 2 for bad IHDR, 4 for no mem | funcs: readpng_version_info, readpng_init, readpng_get_bgcolor \vert{}
| `src\third-party\libpng\contrib\gregbook\rpng2-win.c` \vert{} getch replacement. Turns out, we don't really need this, | funcs: repl_getch \vert{}
| `src\third-party\libpng\contrib\gregbook\rpng2-x.c` \vert{} all for PvdM background code: \vert{}
| `src\third-party\libpng\contrib\gregbook\rpng-win.c` \vert{} getch replacement. Turns out, we don't really need this, | funcs: repl_getch, rpng_win_create_window, rpng_win_display_image, rpng_win_cleanup \vert{}
| `src\third-party\libpng\contrib\gregbook\rpng-x.c` \vert{} only happen with alpha (which could easily be avoided with | funcs: rpng_x_create_window, rpng_x_display_image, rpng_x_cleanup, rpng_x_msb \vert{}
| `src\third-party\libpng\contrib\gregbook\wpng.c` \vert{} local prototypes | funcs: wpng_isvalid_latin1, wpng_cleanup \vert{}
| `src\third-party\libpng\contrib\gregbook\writepng.c` \vert{} local prototype | funcs: writepng_error_handler, writepng_version_info, writepng_init \vert{}
| `src\third-party\libpng\contrib\gregbook\writepng.h` \vert{} prototypes for public functions in writepng.c | funcs: writepng_version_info, writepng_init, writepng_encode_image, writepng_encode_row, writepng_encode_finish \vert{}
| `src\third-party\libpng\contrib\libtests\fakepng.c` \vert{} Fake a PNG - just write it out directly. \vert{}
| `src\third-party\libpng\contrib\libtests\makepng.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\libtests\pngimage.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\libtests\pngstest.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\libtests\pngstest-errors.h` \vert{} contrib/libtests/pngstest-errors.h \vert{}
| `src\third-party\libpng\contrib\libtests\pngunknown.c` \vert{} pngunknown.c - test the read side unknown chunk handling \vert{}
| `src\third-party\libpng\contrib\libtests\pngvalid.c` \vert{} pngvalid.c - validate libpng by constructing then reading png files. \vert{}
| `src\third-party\libpng\contrib\libtests\readpng.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\libtests\tarith.c` \vert{} For conditions of distribution and use, see the disclaimer | funcs: png_warning, png_fixed_warning, validation_ascii_to_fp \vert{}
| `src\third-party\libpng\contrib\libtests\timepng.c` \vert{} For conditions of distribution and use, see the disclaimer | funcs: read_by_row, read_png \vert{}
| `src\third-party\libpng\contrib\mips-mmi\linux.c` \vert{} contrib/mips-mmi/linux.c | funcs: cpucfg_available, strstart, cpu_flags_cpucfg, cpu_flags_cpuinfo, png_have_mmi \vert{}
| `src\third-party\libpng\contrib\mips-msa\linux.c` \vert{} contrib/mips-msa/linux.c \vert{}
| `src\third-party\libpng\contrib\pngexif\README.md` \vert{} - \vert{}
| `src\third-party\libpng\contrib\pngminim\decoder\pngusr.h` \vert{} minrdpngconf.h: headers to make a minimal png-read-only library \vert{}
| `src\third-party\libpng\contrib\pngminim\encoder\pngusr.h` \vert{} minwrpngconf.h: headers to make a minimal png-write-only library \vert{}
| `src\third-party\libpng\contrib\pngminim\preader\pngusr.h` \vert{} minrdpngconf.h: headers to make a minimal png-read-only library \vert{}
| `src\third-party\libpng\contrib\pngminus\png2pnm.c` \vert{} png2pnm.c --- conversion from PNG-file to PGM/PPM-file | funcs: usage, png2pnm, do_png2pnm \vert{}
| `src\third-party\libpng\contrib\pngminus\pnm2png.c` \vert{} pnm2png.c --- conversion from PBM/PGM/PPM-file to PNG-file | funcs: usage, pnm2png, do_pnm2png, fscan_pnm_magic, fscan_pnm_token \vert{}
| `src\third-party\libpng\contrib\powerpc-vsx\linux.c` \vert{} contrib/powerpc-vsx/linux.c \vert{}
| `src\third-party\libpng\contrib\powerpc-vsx\linux_aux.c` \vert{} contrib/powerpc-vsx/linux_aux.c \vert{}
| `src\third-party\libpng\contrib\tools\checksum-icc.c` \vert{} checksum-icc.c \vert{}
| `src\third-party\libpng\contrib\tools\genpng.c` \vert{} Revised by Glenn Randers-Pehrson, 2017, to add buffer-size check. \vert{}
| `src\third-party\libpng\contrib\tools\makesRGB.c` \vert{} makesRGB.c -- build sRGB-to-linear and linear-to-sRGB conversion tables \vert{}
| `src\third-party\libpng\contrib\tools\pngcp.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\tools\pngfix.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\tools\png-fix-itxt.c` \vert{} For conditions of distribution and use, see the disclaimer \vert{}
| `src\third-party\libpng\contrib\tools\sRGB.h` \vert{} related or neighboring rights to this work.  This work is published from: \vert{}
| `src\third-party\libpng\contrib\visupng\cexcept.h` \vert{} const the_exception_context = &foo; | funcs: blah, init_exception_context \vert{}
| `src\third-party\libpng\contrib\visupng\PngFile.c` \vert{} PNGFILE.C -- Image File Functions | funcs: PngFileInitialize, PngFileOpenDlg, PngFileSaveDlg, PngLoadImage \vert{}
| `src\third-party\libpng\contrib\visupng\PngFile.h` \vert{} PNGFILE.H -- Header File for pngfile.c | funcs: PngFileInitialize, PngFileOpenDlg, PngFileSaveDlg, PngLoadImage, PngSaveImage \vert{}
| `src\third-party\libpng\contrib\visupng\resource.h` \vert{} Used by VisualPng.rc \vert{}
| `src\third-party\libpng\contrib\visupng\VisualPng.c` \vert{} VisualPng.C -- Shows a PNG image | funcs: CenterAbout, BuildPngList, SearchPngList, LoadImageFile, DisplayImage \vert{}
| `src\third-party\libpng\example.c` \vert{} example.c - an example of using libpng \vert{}
| `src\third-party\libpng\intel\intel_init.c` \vert{} intel_init.c - SSE2 optimized filter functions \vert{}
| `src\third-party\libpng\loongarch\loongarch_lsx_init.c` \vert{} loongarch_lsx_init.c - LSX optimized filter functions | funcs: png_has_lsx \vert{}
| `src\third-party\libpng\mips\mips_init.c` \vert{} mips_init.c - MSA optimised filter functions | funcs: png_have_msa, png_have_mmi \vert{}
| `src\third-party\libpng\png.c` \vert{} png.c - location for general purpose libpng functions \vert{}
| `src\third-party\libpng\png.h` \vert{} png.h - header file for PNG reference library \vert{}
| `src\third-party\libpng\pngconf.h` \vert{} pngconf.h - machine-configurable file for libpng \vert{}
| `src\third-party\libpng\pngdebug.h` \vert{} pngdebug.h - internal debugging macros for libpng \vert{}
| `src\third-party\libpng\pngerror.c` \vert{} pngerror.c - stub functions for i/o and memory allocation \vert{}
| `src\third-party\libpng\pngget.c` \vert{} pngget.c - retrieval of values from info struct \vert{}
| `src\third-party\libpng\pnginfo.h` \vert{} pnginfo.h - internal structures for libpng \vert{}
| `src\third-party\libpng\pngmem.c` \vert{} pngmem.c - stub functions for memory allocation \vert{}
| `src\third-party\libpng\pngpread.c` \vert{} pngpread.c - read a png file in push mode \vert{}
| `src\third-party\libpng\pngpriv.h` \vert{} pngpriv.h - private declarations for use inside libpng \vert{}
| `src\third-party\libpng\pngread.c` \vert{} pngread.c - read a PNG file \vert{}
| `src\third-party\libpng\pngrio.c` \vert{} pngrio.c - functions for data input \vert{}
| `src\third-party\libpng\pngrtran.c` \vert{} pngrtran.c - transforms the data in a row for PNG readers \vert{}
| `src\third-party\libpng\pngrutil.c` \vert{} pngrutil.c - utilities to read a PNG file \vert{}
| `src\third-party\libpng\pngset.c` \vert{} pngset.c - storage of image information into info struct \vert{}
| `src\third-party\libpng\pngstruct.h` \vert{} pngstruct.h - internal structures for libpng \vert{}
| `src\third-party\libpng\pngtest.c` \vert{} pngtest.c - a test program for libpng \vert{}
| `src\third-party\libpng\pngtrans.c` \vert{} pngtrans.c - transforms the data in a row (used by both readers and writers) \vert{}
| `src\third-party\libpng\pngwio.c` \vert{} pngwio.c - functions for data output \vert{}
| `src\third-party\libpng\pngwrite.c` \vert{} pngwrite.c - general routines to write a PNG file \vert{}
| `src\third-party\libpng\pngwtran.c` \vert{} pngwtran.c - transforms the data in a row for PNG writers \vert{}
| `src\third-party\libpng\pngwutil.c` \vert{} pngwutil.c - utilities to write a PNG file \vert{}
| `src\third-party\libpng\powerpc\powerpc_init.c` \vert{} powerpc_init.c - POWERPC optimised filter functions | funcs: png_have_vsx \vert{}
| `src\third-party\libpng\riscv\riscv_init.c` \vert{} riscv_init.c - RISC-V Vector optimized filter functions \vert{}
| `src\third-party\libpng\scripts\autoconf\README.md` \vert{} - \vert{}
| `src\third-party\libpng\scripts\cmake\AUTHORS.md` \vert{} Alexey Petruchik \vert{}
| `src\third-party\libpng\scripts\cmake\PNGCheckLibconf.cmake` \vert{} - \vert{}
| `src\third-party\libpng\scripts\cmake\PNGConfig.cmake` \vert{} - \vert{}
| `src\third-party\libpng\scripts\cmake\PNGGenConfig.cmake` \vert{} - \vert{}
| `src\third-party\libpng\scripts\cmake\PNGTest.cmake` \vert{} - \vert{}
| `src\third-party\libpng\scripts\cmake\README.md` \vert{} Originally written by Christian Ehrlicher, 2007. \vert{}
| `src\third-party\libpng\scripts\intprefix.c` \vert{} intprefix.c - generate an unprefixed internal symbol list \vert{}
| `src\third-party\libpng\scripts\prefix.c` \vert{} prefix.c - generate an unprefixed symbol list \vert{}
| `src\third-party\libpng\scripts\sym.c` \vert{} sym.c - define format of libpng.sym \vert{}
| `src\third-party\libpng\scripts\symbols.c` \vert{} symbols.c - find all exported symbols \vert{}
| `src\third-party\libpng\scripts\vers.c` \vert{} vers.c - define format of libpng.vers \vert{}
| `src\third-party\lzma\7z.h` \vert{} 7z.h -- 7z interface | funcs: SzArEx_Init, SzArEx_Free, SzArEx_GetFolderFullPackSize \vert{}
| `src\third-party\lzma\7zAlloc.c` \vert{} 7zAlloc.c -- Allocation functions | funcs: SzFree, SzFreeTemp \vert{}
| `src\third-party\lzma\7zAlloc.h` \vert{} 7zAlloc.h -- Allocation functions | funcs: SzFree, SzFreeTemp \vert{}
| `src\third-party\lzma\7zArcIn.c` \vert{} 7zArcIn.c -- 7z Input functions | funcs: SzBitUi32s_Free, SzBitUi64s_Free, SzAr_Init, SzAr_Free, SzArEx_Init \vert{}
| `src\third-party\lzma\7zBuf.c` \vert{} 7zBuf.c -- Byte Buffer | funcs: Buf_Init, Buf_Create, Buf_Free \vert{}
| `src\third-party\lzma\7zBuf.h` \vert{} 7zBuf.h -- Byte Buffer | funcs: Buf_Init, Buf_Create, Buf_Free, DynBuf_Construct, DynBuf_SeekToBeg \vert{}
| `src\third-party\lzma\7zBuf2.c` \vert{} 7zBuf2.c -- Byte Buffer | funcs: DynBuf_Construct, DynBuf_SeekToBeg, DynBuf_Write, DynBuf_Free \vert{}
| `src\third-party\lzma\7zCrc.c` \vert{} 7zCrc.c -- CRC32 init \vert{}
| `src\third-party\lzma\7zCrc.h` \vert{} 7zCrc.h -- CRC32 calculation \vert{}
| `src\third-party\lzma\7zCrcOpt.c` \vert{} 7zCrcOpt.c -- CRC32 calculation \vert{}
| `src\third-party\lzma\7zDec.c` \vert{} 7zDec.c -- Decoding from 7z folder \vert{}
| `src\third-party\lzma\7zFile.c` \vert{} 7zFile.c -- File IO | funcs: File_Construct \vert{}
| `src\third-party\lzma\7zFile.h` \vert{} 7zFile.h -- File IO | funcs: File_Construct, FileSeqInStream_CreateVTable, FileInStream_CreateVTable, FileOutStream_CreateVTable \vert{}
| `src\third-party\lzma\7zStream.c` \vert{} 7zStream.c -- 7z Stream functions | funcs: LookToRead2_CreateVTable \vert{}
| `src\third-party\lzma\7zTypes.h` \vert{} 7zTypes.h -- Basic types \vert{}
| `src\third-party\lzma\7zVersion.h` \vert{} - \vert{}
| `src\third-party\lzma\Aes.c` \vert{} Aes.c -- AES encryption / decryption | funcs: AesGenTables \vert{}
| `src\third-party\lzma\Aes.h` \vert{} Aes.h -- AES encryption / decryption | funcs: AesGenTables, AesCbc_Init \vert{}
| `src\third-party\lzma\AesOpt.c` \vert{} AesOpt.c -- Intel's AES \vert{}
| `src\third-party\lzma\Alloc.c` \vert{} Alloc.c -- Memory allocation functions | funcs: ConvertUInt64ToString, ConvertUInt64ToHex, Print, PrintAligned, PrintLn \vert{}
| `src\third-party\lzma\Alloc.h` \vert{} Alloc.h -- Memory allocation functions | funcs: MyFree, SetLargePageSize, MidFree, BigFree, AlignOffsetAlloc_CreateVTable \vert{}
| `src\third-party\lzma\Bcj2.c` \vert{} Bcj2.c -- BCJ2 Decoder (Converter for x86 code) | funcs: Bcj2Dec_Init \vert{}
| `src\third-party\lzma\Bcj2.h` \vert{} Bcj2.h -- BCJ2 Converter for x86 code | funcs: Bcj2Dec_Init, Bcj2Enc_Init, Bcj2Enc_Encode \vert{}
| `src\third-party\lzma\Bcj2Enc.c` \vert{} Bcj2Enc.c -- BCJ2 Encoder (Converter for x86 code) | funcs: Bcj2Enc_Init, Bcj2Enc_Encode_2 \vert{}
| `src\third-party\lzma\Bra.c` \vert{} Bra.c -- Converters for RISC code \vert{}
| `src\third-party\lzma\Bra.h` \vert{} Bra.h -- Branch converters for executables \vert{}
| `src\third-party\lzma\Bra86.c` \vert{} Bra86.c -- Converter for x86 code (BCJ) \vert{}
| `src\third-party\lzma\BraIA64.c` \vert{} BraIA64.c -- Converter for IA-64 code \vert{}
| `src\third-party\lzma\Compiler.h` \vert{} - \vert{}
| `src\third-party\lzma\CpuArch.c` \vert{} CpuArch.c -- CPU specific code | funcs: MyCPUID, x86cpuid_CheckAndRead, x86cpuid_GetFirm, CPU_Is_InOrder \vert{}
| `src\third-party\lzma\CpuArch.h` \vert{} CpuArch.h -- CPU specific code \vert{}
| `src\third-party\lzma\Delta.c` \vert{} Delta.c -- Delta converter | funcs: Delta_Init, MyMemCpy, Delta_Encode, Delta_Decode \vert{}
| `src\third-party\lzma\Delta.h` \vert{} Delta.h -- Delta converter | funcs: Delta_Init, Delta_Encode, Delta_Decode \vert{}
| `src\third-party\lzma\DllSecur.c` \vert{} DllSecur.c -- DLL loading security | funcs: My_SetDefaultDllDirectories, LoadSecurityDlls \vert{}
| `src\third-party\lzma\DllSecur.h` \vert{} DllSecur.h -- DLL loading for security | funcs: My_SetDefaultDllDirectories, LoadSecurityDlls \vert{}
| `src\third-party\lzma\LzFind.c` \vert{} LzFind.c -- Match finder for LZ algorithms | funcs: LzInWindow_Free, LzInWindow_Create, MatchFinder_ReduceOffsets, MatchFinder_ReadBlock, MatchFinder_MoveBlock \vert{}
| `src\third-party\lzma\LzFind.h` \vert{} LzFind.h -- Match finder for LZ algorithms | funcs: MatchFinder_NeedMove, MatchFinder_MoveBlock, MatchFinder_ReadIfRequired, MatchFinder_Construct, MatchFinder_Create \vert{}
| `src\third-party\lzma\LzFindMt.c` \vert{} LzFindMt.c -- multithreaded Match finder for LZ algorithms | funcs: MtSync_Construct, MtSync_GetNextBlock, MtSync_StopWriting, MtSync_Destruct, MtSync_Init \vert{}
| `src\third-party\lzma\LzFindMt.h` \vert{} LzFindMt.h -- multithreaded Match finder for LZ algorithms | funcs: MatchFinderMt_Construct, MatchFinderMt_Destruct, MatchFinderMt_CreateVTable, MatchFinderMt_ReleaseStream \vert{}
| `src\third-party\lzma\LzHash.h` \vert{} LzHash.h -- HASH functions for LZ algorithms \vert{}
| `src\third-party\lzma\Lzma2Dec.c` \vert{} Lzma2Dec.c -- LZMA2 Decoder | funcs: Lzma2Dec_Init \vert{}
| `src\third-party\lzma\Lzma2Dec.h` \vert{} Lzma2Dec.h -- LZMA2 Decoder | funcs: Lzma2Dec_Init \vert{}
| `src\third-party\lzma\Lzma2DecMt.c` \vert{} Lzma2DecMt.c -- LZMA2 Decoder Multi-thread | funcs: Lzma2DecMtProps_Init \vert{}
| `src\third-party\lzma\Lzma2DecMt.h` \vert{} Lzma2DecMt.h -- LZMA2 Decoder Multi-thread | funcs: Lzma2DecMtProps_Init, Lzma2DecMt_Destroy \vert{}
| `src\third-party\lzma\Lzma2Enc.c` \vert{} Lzma2Enc.c -- LZMA2 Encoder | funcs: LimitedSeqInStream_Init, Lzma2EncInt_InitBlock, LzmaEnc_Finish, LzmaEnc_SaveState, LzmaEnc_RestoreState \vert{}
| `src\third-party\lzma\Lzma2Enc.h` \vert{} Lzma2Enc.h -- LZMA2 Encoder | funcs: Lzma2EncProps_Init, Lzma2EncProps_Normalize, Lzma2Enc_Destroy, Lzma2Enc_SetDataSize \vert{}
| `src\third-party\lzma\Lzma86.h` \vert{} Lzma86.h -- LZMA + x86 (BCJ) Filter \vert{}
| `src\third-party\lzma\Lzma86Dec.c` \vert{} Lzma86Dec.c -- LZMA + x86 (BCJ) Filter Decoder \vert{}
| `src\third-party\lzma\Lzma86Enc.c` \vert{} Lzma86Enc.c -- LZMA + x86 (BCJ) Filter Encoder | funcs: Lzma86_Encode \vert{}
| `src\third-party\lzma\LzmaDec.c` \vert{} LzmaDec.c -- LZMA Decoder \vert{}
| `src\third-party\lzma\LzmaDec.h` \vert{} LzmaDec.h -- LZMA Decoder | funcs: LzmaDec_Init, LzmaDec_FreeProbs, LzmaDec_Free \vert{}
| `src\third-party\lzma\LzmaEnc.c` \vert{} LzmaEnc.c -- LZMA Encoder | funcs: LzmaEncProps_Init, LzmaEncProps_Normalize, LzmaEnc_FastPosInit \vert{}
| `src\third-party\lzma\LzmaEnc.h` \vert{} LzmaEnc.h -- LZMA Encoder | funcs: LzmaEncProps_Init, LzmaEncProps_Normalize, LzmaEnc_Destroy, LzmaEnc_SetDataSize \vert{}
| `src\third-party\lzma\LzmaLib.c` \vert{} LzmaLib.c -- LZMA library wrapper \vert{}
| `src\third-party\lzma\LzmaLib.h` \vert{} LzmaLib.h -- LZMA library interface \vert{}
| `src\third-party\lzma\MtCoder.c` \vert{} MtCoder.c -- Multi-thread Coder | funcs: MtProgressThunk_CreateVTable, MtCoderThread_Destruct \vert{}
| `src\third-party\lzma\MtCoder.h` \vert{} MtCoder.h -- Multi-thread Coder | funcs: MtProgressThunk_CreateVTable, MtCoder_Construct, MtCoder_Destruct \vert{}
| `src\third-party\lzma\MtDec.c` \vert{} MtDec.c -- Multi-thread Decoder | funcs: MtProgress_Init, MtProgress_SetError, MtDecThread_FreeInBufs, MtDecThread_CloseThread \vert{}
| `src\third-party\lzma\MtDec.h` \vert{} MtDec.h -- Multi-thread Decoder | funcs: MtProgress_Init, MtProgress_SetError, MtDecThread_FreeInBufs \vert{}
| `src\third-party\lzma\Ppmd.h` \vert{} Ppmd.h -- PPMD codec common code \vert{}
| `src\third-party\lzma\Ppmd7.c` \vert{} Ppmd7.c -- PPMdH codec | funcs: Ppmd7_Construct, Ppmd7_Free, Ppmd7_Alloc, InsertNode, SplitBlock \vert{}
| `src\third-party\lzma\Ppmd7.h` \vert{} Ppmd7.h -- PPMdH compression codec | funcs: Ppmd7_Construct, Ppmd7_Alloc, Ppmd7_Free, Ppmd7_Init, Ppmd7_Update1 \vert{}
| `src\third-party\lzma\Ppmd7Dec.c` \vert{} Ppmd7Dec.c -- PPMdH Decoder | funcs: Ppmd7z_RangeDec_Init, Range_Normalize, Range_Decode, Ppmd7z_RangeDec_CreateVTable, Ppmd7_DecodeSymbol \vert{}
| `src\third-party\lzma\Ppmd7Enc.c` \vert{} Ppmd7Enc.c -- PPMdH Encoder | funcs: Ppmd7z_RangeEnc_Init, RangeEnc_ShiftLow, RangeEnc_Encode, RangeEnc_EncodeBit_0, RangeEnc_EncodeBit_1 \vert{}
| `src\third-party\lzma\Precomp.h` \vert{} Precomp.h -- StdAfx \vert{}
| `src\third-party\lzma\RotateDefs.h` \vert{} RotateDefs.h -- Rotate functions \vert{}
| `src\third-party\lzma\Sha256.c` \vert{} Crypto/Sha256.c -- SHA-256 Hash | funcs: Sha256_Init, Sha256_WriteByteBlock \vert{}
| `src\third-party\lzma\Sha256.h` \vert{} Sha256.h -- SHA-256 Hash | funcs: Sha256_Init, Sha256_Update, Sha256_Final \vert{}
| `src\third-party\lzma\Sort.c` \vert{} Sort.c -- Sort functions | funcs: HeapSort, HeapSort64, HeapSortRef \vert{}
| `src\third-party\lzma\Sort.h` \vert{} Sort.h -- Sort functions | funcs: HeapSort, HeapSort64, HeapSortRef \vert{}
| `src\third-party\lzma\Threads.c` \vert{} Threads.c -- multithreading library \vert{}
| `src\third-party\lzma\Threads.h` \vert{} Threads.h -- multithreading library \vert{}
| `src\third-party\lzma\Util\7z\7zMain.c` \vert{} 7zMain.c - Test application for 7z Decoder | funcs: Print, Buf_EnsureSize \vert{}
| `src\third-party\lzma\Util\7z\Precomp.c` \vert{} Precomp.c -- StdAfx \vert{}
| `src\third-party\lzma\Util\7z\Precomp.h` \vert{} Precomp.h -- StdAfx \vert{}
| `src\third-party\lzma\Util\Lzma\LzmaUtil.c` \vert{} LzmaUtil.c -- Test application for LZMA compression | funcs: PrintHelp, PrintError, PrintErrorNumber, PrintUserError \vert{}
| `src\third-party\lzma\Util\LzmaLib\LzmaLibExports.c` \vert{} LzmaLibExports.c -- LZMA library DLL Entry point \vert{}
| `src\third-party\lzma\Util\SfxSetup\Precomp.c` \vert{} Precomp.c -- StdAfx \vert{}
| `src\third-party\lzma\Util\SfxSetup\Precomp.h` \vert{} Precomp.h -- StdAfx \vert{}
| `src\third-party\lzma\Util\SfxSetup\SfxSetup.c` \vert{} SfxSetup.c - 7z SFX Setup | funcs: PrintErrorMessage, FindSignature \vert{}
| `src\third-party\lzma\Xz.c` \vert{} const Byte XZ_FOOTER_SIG[XZ_FOOTER_SIG_SIZE] = { 'Y', 'Z' }; | funcs: Xz_Construct, Xz_Free, XzCheck_Init, XzCheck_Update, XzCheck_Final \vert{}
| `src\third-party\lzma\Xz.h` \vert{} Xz.h - Xz interface | funcs: XzCheck_Init, XzCheck_Update, XzCheck_Final, Xz_Construct, Xz_Free \vert{}
| `src\third-party\lzma\XzCrc64.c` \vert{} XzCrc64.c -- CRC64 calculation \vert{}
| `src\third-party\lzma\XzCrc64.h` \vert{} XzCrc64.h -- CRC64 calculation \vert{}
| `src\third-party\lzma\XzCrc64Opt.c` \vert{} XzCrc64Opt.c -- CRC64 calculation \vert{}
| `src\third-party\lzma\XzDec.c` \vert{} XzDec.c -- Xz Decode | funcs: BraState_Free, BraState_Init \vert{}
| `src\third-party\lzma\XzEnc.c` \vert{} XzEnc.c -- Xz Encode | funcs: XzEncIndex_Construct, XzEncIndex_Init, XzEncIndex_Free \vert{}
| `src\third-party\lzma\XzEnc.h` \vert{} XzEnc.h -- Xz Encode | funcs: XzFilterProps_Init, XzProps_Init, XzEnc_Destroy, XzEnc_SetDataSize \vert{}
| `src\third-party\lzma\XzIn.c` \vert{} XzIn.c - Xz input \vert{}
| `src\third-party\sqlite3\sqlite3.c` \vert{} Special Comments: \vert{}
| `src\third-party\sqlite3\sqlite3.h` \vert{} - \vert{}
| `src\third-party\sqlite3\sqlite3ext.h` \vert{} - \vert{}
| `src\third-party\zlib\adler32.c` \vert{} adler32.c -- compute the Adler-32 checksum of a data stream \vert{}
| `src\third-party\zlib\compress.c` \vert{} compress.c -- compress a memory buffer \vert{}
| `src\third-party\zlib\contrib\blast\blast.c` \vert{} version 1.3, 24 Aug 2013 | funcs: bits, decode \vert{}
| `src\third-party\zlib\contrib\blast\blast.h` \vert{} blast.h -- interface for blast.c | funcs: blast \vert{}
| `src\third-party\zlib\contrib\infback9\infback9.c` \vert{} infback9.c -- inflate deflate64 data using a call-back interface | funcs: makefixed9 \vert{}
| `src\third-party\zlib\contrib\infback9\infback9.h` \vert{} infback9.h -- header for using inflateBack9 functions \vert{}
| `src\third-party\zlib\contrib\infback9\inffix9.h` \vert{} inffix9.h -- table for decoding deflate64 fixed codes \vert{}
| `src\third-party\zlib\contrib\infback9\inflate9.h` \vert{} inflate9.h -- internal inflate state definition \vert{}
| `src\third-party\zlib\contrib\infback9\inftree9.c` \vert{} inftree9.c -- generate Huffman trees for efficient decoding | funcs: inflate_table9 \vert{}
| `src\third-party\zlib\contrib\infback9\inftree9.h` \vert{} inftree9.h -- header to use inftree9.c \vert{}
| `src\third-party\zlib\contrib\iostream\test.cpp` \vert{} Construct a stream object with this filebuffer.  Anything sent \vert{}
| `src\third-party\zlib\contrib\iostream\zfstream.cpp` \vert{} Hard code the compression level \vert{}
| `src\third-party\zlib\contrib\iostream\zfstream.h` \vert{} funcs: setcompressionlevel, setcompressionstrategy, is_open, sync, underflow \vert{}
| `src\third-party\zlib\contrib\iostream2\zstream.h` \vert{} Christian Michelsen Research AS | funcs: open, close, read \vert{}
| `src\third-party\zlib\contrib\iostream2\zstream_test.cpp` \vert{} - \vert{}
| `src\third-party\zlib\contrib\iostream3\zfstream.h` \vert{} A C++ I/O streams interface to the zlib gz* functions \vert{}
| `src\third-party\zlib\contrib\puff\puff.c` \vert{} version 2.3, 21 Jan 2013 | funcs: bits \vert{}
| `src\third-party\zlib\contrib\puff\puff.h` \vert{} See puff.c for purpose and usage. | funcs: puff \vert{}
| `src\third-party\zlib\contrib\puff\pufftest.c` \vert{} version 2.3, 21 Jan 2013 \vert{}
| `src\third-party\zlib\contrib\testzlib\testzlib.c` \vert{} see http://msdn2.microsoft.com/library/twchhe95(en-us,vs.80).aspx for __rdtsc | funcs: MyDoMinus64, BeginCountRdtsc, myGetRDTSC32 \vert{}
| `src\third-party\zlib\contrib\untgz\untgz.c` \vert{} untgz.c -- Display contents and extract files from a gzip'd TAR file | funcs: TGZnotfound \vert{}
| `src\third-party\zlib\crc32.c` \vert{} crc32.c -- compute the CRC-32 of a data stream \vert{}
| `src\third-party\zlib\crc32.h` \vert{} crc32.h -- tables for rapid CRC calculation \vert{}
| `src\third-party\zlib\deflate.c` \vert{} deflate.c -- compress data using the deflation algorithm \vert{}
| `src\third-party\zlib\deflate.h` \vert{} deflate.h -- internal compression state \vert{}
| `src\third-party\zlib\examples\enough.c` \vert{} enough.c -- determine the maximum size of inflate's Huffman code tables over \vert{}
| `src\third-party\zlib\examples\fitblk.c` \vert{} fitblk.c: example of fitting compressed output to a specified size | funcs: quit, partcompress, recompress \vert{}
| `src\third-party\zlib\examples\gun.c` \vert{} gun.c -- simple gunzip to give an example of the use of inflateBack() \vert{}
| `src\third-party\zlib\examples\gzappend.c` \vert{} gzappend -- command to append to a gzip file | funcs: rotate \vert{}
| `src\third-party\zlib\examples\gzjoin.c` \vert{} gzjoin -- command to join gzip files into one gzip file | funcs: bail, bclose, bload, bskip \vert{}
| `src\third-party\zlib\examples\gzlog.c` \vert{} version 2.3, 25 May 2019 \vert{}
| `src\third-party\zlib\examples\gzlog.h` \vert{} Version History: | funcs: gzlog_write, gzlog_compress, gzlog_close \vert{}
| `src\third-party\zlib\examples\gznorm.c` \vert{} gznorm.c -- normalize a gzip stream | funcs: gzip_normalize \vert{}
| `src\third-party\zlib\examples\zpipe.c` \vert{} zpipe.c: example of proper use of zlib's inflate() and deflate() | funcs: zerr \vert{}
| `src\third-party\zlib\examples\zran.c` \vert{} zran.c -- example of zlib/gzip stream indexing and random access | funcs: deflate_index_free, deflate_index_build \vert{}
| `src\third-party\zlib\examples\zran.h` \vert{} zran.h -- example of zlib/gzip stream indexing and random access | funcs: deflate_index_build, deflate_index_free, deflate_index_extract \vert{}
| `src\third-party\zlib\gzclose.c` \vert{} gzclose.c -- zlib gzclose() function \vert{}
| `src\third-party\zlib\gzguts.h` \vert{} gzguts.h -- zlib internal header definitions for gz* operations \vert{}
| `src\third-party\zlib\gzlib.c` \vert{} gzlib.c -- zlib functions common to reading and writing gzip files | funcs: gz_reset \vert{}
| `src\third-party\zlib\gzread.c` \vert{} gzread.c -- zlib functions for reading gzip files | funcs: gz_load, gz_avail, gz_look \vert{}
| `src\third-party\zlib\gzwrite.c` \vert{} gzwrite.c -- zlib functions for writing gzip files | funcs: gz_init, gz_comp, gz_zero \vert{}
| `src\third-party\zlib\infback.c` \vert{} infback.c -- inflate using a call-back interface | funcs: fixedtables \vert{}
| `src\third-party\zlib\inffast.c` \vert{} inffast.c -- fast decoding \vert{}
| `src\third-party\zlib\inffast.h` \vert{} inffast.h -- header to use inffast.c \vert{}
| `src\third-party\zlib\inffixed.h` \vert{} inffixed.h -- table for decoding fixed codes \vert{}
| `src\third-party\zlib\inflate.c` \vert{} inflate.c -- zlib decompression | funcs: inflateStateCheck \vert{}
| `src\third-party\zlib\inflate.h` \vert{} inflate.h -- internal inflate state definition \vert{}
| `src\third-party\zlib\inftrees.c` \vert{} inftrees.c -- generate Huffman trees for efficient decoding \vert{}
| `src\third-party\zlib\inftrees.h` \vert{} inftrees.h -- header to use inftrees.c \vert{}
| `src\third-party\zlib\test\example.c` \vert{} example.c -- usage example of the zlib compression library | funcs: myfree, test_compress, test_gzio \vert{}
| `src\third-party\zlib\trees.c` \vert{} trees.c -- output deflated data using Huffman coding \vert{}
| `src\third-party\zlib\trees.h` \vert{} header created automatically with -DGEN_TREES_H \vert{}
| `src\third-party\zlib\uncompr.c` \vert{} uncompr.c -- decompress a memory buffer \vert{}
| `src\third-party\zlib\zconf.h` \vert{} zconf.h -- configuration of the zlib compression library \vert{}
| `src\third-party\zlib\zlib.h` \vert{} zlib.h -- interface of the 'zlib' general purpose compression library \vert{}
| `src\third-party\zlib\zutil.c` \vert{} zutil.c -- target dependent utility functions for the compression library \vert{}
| `src\third-party\zlib\zutil.h` \vert{} zutil.h -- internal interface and configuration of the compression library \vert{}
| `src\tools\docgen.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: explainValue, explainValueScoped, explainType, printchomp, printval \vert{}
| `src\tools\font-sdf.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: createSdf \vert{}
| `src\tools\updater-main.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: rmdirRecursive, extractArchive \vert{}
| `src\util\circle-buffer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _checkIntegrity, mCircleBufferInit, mCircleBufferDeinit, mCircleBufferClear, mCircleBufferWrite8 \vert{}
| `src\util\configuration.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _tableDeinit, _sectionDeinit, _iniRead, _keyHandler, _sectionHandler \vert{}
| `src\util\convolve.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ConvolutionKernelCreate, ConvolutionKernelDestroy, ConvolutionKernelFillRadial, ConvolutionKernelFillCircle, Convolve1DPad0PackedS32 \vert{}
| `src\util\crc32.c` \vert{} code or tables extracted from it, as desired without restriction. \vert{}
| `src\util\elf-read.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ELFClose, ELFGetProgramHeaders, ELFGetSectionHeaders \vert{}
| `src\util\formatting.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: ftostr_l, ftostr_u \vert{}
| `src\util\gbk-table.c` \vert{} - \vert{}
| `src\util\geometry.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mRectangleUnion, mRectangleIntersection, mRectangleCenter \vert{}
| `src\util\hash.c` \vert{} MurmurHash3 was written by Austin Appleby, and is placed in the public \vert{}
| `src\util\image.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\image\export.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mPaletteExportRIFF, mPaletteExportACT \vert{}
| `src\util\image\font.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _makeTemporaryImage, mFontDestroy, mFontSetSize, mFontSpanWidth, mFontTextBoxSize \vert{}
| `src\util\image\png-io.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: PNGWritePalette, _pngWrite, _pngRead, _convertRowXBGR8 \vert{}
| `src\util\interpolator.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mInterpolatorSincInit, mInterpolatorSincDeinit, mInterpolatorCosineInit, mInterpolatorCosineDeinit \vert{}
| `src\util\md5.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: md5Step, md5Init, md5Update \vert{}
| `src\util\memory.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: mappedMemoryFree \vert{}
| `src\util\patch.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: loadPatch \vert{}
| `src\util\patch-fast.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _fastApplyPatch, initPatchFast, deinitPatchFast, diffPatchFast \vert{}
| `src\util\patch-ips.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _IPSApplyPatch, loadPatchIPS \vert{}
| `src\util\patch-ups.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _UPSApplyPatch, _BPSApplyPatch, loadPatchUPS \vert{}
| `src\util\ring-fifo.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: RingFIFOInit, RingFIFODeinit, RingFIFOClear \vert{}
| `src\util\sfo.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: SfoAddStrValue, SfoAddU32Value, SfoSetTitle, SfoInit, _sfoSort \vert{}
| `src\util\sha1.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: sha1Transform \vert{}
| `src\util\sha256.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _storeBigEndian32, _transform, sha256Init, sha256Update, sha256Finalize \vert{}
| `src\util\string.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: endswith, startswith \vert{}
| `src\util\table.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: HashTableInsertBinaryMoveKey, _removeItemFromList, _rebalance, TableInit, TableDeinit \vert{}
| `src\util\test\circle-buffer.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\geometry.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\hash.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\image.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\sfo.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\string-parser.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\string-utf8.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\table.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\text-codec.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\test\vfs.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\text-codec.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _cleanTree, _insertLeaf, TextCodecLoadTBL, TextCodecDeinit, TextCodecStartDecode \vert{}
| `src\util\vector.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\vfs.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public \vert{}
| `src\util\vfs\vfs-devlist.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vdlClose, _vdlRewind, _vdlDeleteFile \vert{}
| `src\util\vfs\vfs-dirent.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vdClose, _vdRewind, _vdDeleteFile \vert{}
| `src\util\vfs\vfs-fd.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vfdClose, _vfdUnmap, _vfdTruncate, _vfdSync \vert{}
| `src\util\vfs\vfs-fifo.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vffClose, _vffUnmap, _vffTruncate, _vffSync \vert{}
| `src\util\vfs\vfs-file.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vffClose, _vffUnmap, _vffTruncate, _vffSync \vert{}
| `src\util\vfs\vfs-lzma.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vf7zClose, _vf7zUnmap, _vf7zTruncate, _vf7zSync, _vd7zClose \vert{}
| `src\util\vfs\vfs-mem.c` \vert{} This Source Code Form is subject to the terms of the Mozilla Public | funcs: _vfmClose, _vfmCloseFree, _vfmUnmap, _vfmTruncate, _vfmTruncateNoExpand \vert{}
| `SUPPORT.md` \vert{} - \vert{}
| `UPSTREAM.md` \vert{} - \vert{}
| `version.cmake` \vert{} - \vert{}

