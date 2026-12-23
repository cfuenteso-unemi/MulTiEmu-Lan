# ref-Arcadune (solo lectura)

**Base local:** `C:\dev\ref-Arcadune`
**Total de archivos indexados:** 414

## Red LAN y GBA Link (1)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\deeplink\DeepLink.kt` \vert{} funcs: openLeanbackUri, uriForGame, launchIntentForGame \vert{}

## UI y Temas (57)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\debug\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\Color.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\cheats\CheatsActivity.kt` \vert{} The game menu's Cheats page, opened from the library (long-press a game > Cheats) before th | funcs: handleOnBackPressed, onSaveInstanceState, goBack, intentFor \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\covermanager\CoverManagerScreen.kt` \vert{} funcs: CoverManagerScreen, MissingCoverGameCard \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\coversearch\CoverSearchActivity.kt` \vert{} Shows a Google Images search for a game's box art. The user long-presses an image to use it | funcs: onProgressChanged, handleOnBackPressed \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\GameActivity.kt` \vert{} The console skin shows at once while the game loads, instead of a spinner on an empty scree | funcs: GameScreen, getDialogClass \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\MobileGameScreen.kt` \vert{} funcs: MobileGameScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\achievements\GameMenuAchievementsScreen.kt` \vert{} funcs: GameMenuAchievementsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\cheats\GameMenuCheatsScreen.kt` \vert{} Rendered inside the same pause-menu window (not a Dialog) so Android never unhides its | funcs: GameMenuCheatsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\cheats\GameMenuCheatsViewModel.kt` \vert{} funcs: setEnabled, isSupported, unsupportedReason, addCheat, deleteCheat \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\coreoptions\GameMenuCoreOptionsScreen.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\coreoptions\GameMenuCoreOptionsViewModel.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\GameMenuActivity.kt` \vert{} Keep the game full screen while the menu is open: without this Android brings its \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\GameMenuChoiceScreen.kt` \vert{} funcs: GameMenuChoiceScreen, tiltChoiceIcon \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\GameMenuFastForwardScreen.kt` \vert{} Pick how fast the game runs: Off, then 2X to 8X (as far as this system's emulator can go). | funcs: GameMenuFastForwardScreen, FastForwardAudioBar \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\GameMenuHomeScreen.kt` \vert{} The pause menu, after Delta: "Main Menu" and "Resume" on top, and a grid of glass tiles for | funcs: GameMenuHomeScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\GameMenuNavigationRoutes.kt` \vert{} funcs: canGoBack, findByRoute \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\states\GameMenuStatesScreen.kt` \vert{} Save State and Load State, like Delta: a grid of cards, each with the screenshot taken when | funcs: GameMenuStatesScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\states\GameMenuStatesViewModel.kt` \vert{} funcs: deleteState \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\gamemenu\tilt\TiltConfigurationMenuEntry.kt` \vert{} funcs: fromTiltConfiguration \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\home\HomeScreen.kt` \vert{} At most once a day; shows the update notice below when a new version is out. | funcs: HomeNotices, HomeNotification \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\library\LibraryScreen.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\AboutDialog.kt` \vert{} funcs: AboutDialog \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\CustomNameDialog.kt` \vert{} funcs: CustomNameDialog \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\MainActivity.kt` \vert{} What to do once Android has answered the microphone question (grant or refusal, the game st | funcs: startGame, shouldAskForMicrophone \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\achievements\RetroAchievementsSettingsScreen.kt` \vert{} funcs: RetroAchievementsSettingsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\advanced\AdvancedSettingsScreen.kt` \vert{} funcs: AdvancedSettingsScreen, InputSettings, GeneralSettings, FactoryResetDialog \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\bios\BiosSettingsScreen.kt` \vert{} funcs: BiosScreen, PickBiosCard, DetectedEntries, SupportedEntries \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\coreselection\CoresSelectionScreen.kt` \vert{} funcs: CoresSelectionScreen, CoresInfoBanner \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\general\SettingsScreen.kt` \vert{} funcs: SettingsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\saves\SavesSettingsScreen.kt` \vert{} funcs: SavesSettingsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\savesync\SaveSyncSettingsScreen.kt` \vert{} funcs: SaveSyncSettingsScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\ArcaduneComponents.kt` \vert{} funcs: ArcaduneGlassCard, ArcaduneIconBadge, ArcaduneSystemBadge, ArcadunePillButton \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\ArcaduneMotion.kt` \vert{} Shared motion specs across Arcadune. Interactive presses use responsive springs, while \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\LemuroidSmallGameImage.kt` \vert{} funcs: LemuroidSmallGameImage \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\LemuroidTexts.kt` \vert{} funcs: LemuroidGameTexts, LemuroidTexts \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\LemuroidTheme.kt` \vert{} The accent colours the player can pick. All are soft pastels: on a dark background strong, | funcs: load, choose, arcaduneColorScheme \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\BaseGameActivity.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\BaseGameScreen.kt` \vert{} The game screen. With [showScreenWhileLoading] the screen (the console skin) is on screen f | funcs: BaseGameScreen, ExitQuestion, RestartQuestion, GameQuestion \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\BaseGameScreenViewModel.kt` \vert{} What the quick buttons may do for this game: fast forward, and quick save / load. \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\ExternalGameLauncherActivity.kt` \vert{} This activity is used as an entry point when launching games from outside the library: home | funcs: initializeLoadingFlow, loadGame, waitPendingOperations, displayErrorMessage, getLoadingLiveData \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\ScreenSize.kt` \vert{} The DS has a Screen size of its own, set from the game menu, instead of following the one i | funcs: appliesTo, hasOwnConsoleSetting, consolePreferenceKey, ratioOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\GameContextMenuListener.kt` \vert{} funcs: onCreateContextMenu \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\gamecrash\GameCrashActivity.kt` \vert{} funcs: launch \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\gamemenu\GameMenuHelper.kt` \vert{} funcs: setupAudioOption, setupFastForwardOption, setupSaveOption, setupSettingsOption, setupChangeDiskOption \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\GameMenuContract.kt` \vert{} funcs: speedsUpTo, nextFrameSpeed \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\ImmersiveActivity.kt` \vert{} funcs: onWindowFocusChanged, hideSystemUI \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\main\BusyActivity.kt` \vert{} funcs: activity, isBusy \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\ActivityUtils.kt` \vert{} - \vert{}
| `lemuroid-app\src\release\java\com\swordfish\lemuroid\app\mobile\shared\compose\ui\Color.kt` \vert{} - \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\savesync\ActivateGoogleDriveActivity.kt` \vert{} funcs: onActivityResult, authenticateGoogle, disableGoogleDriveIntegration, googleSignInClient \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\android\RetrogradeActivity.kt` \vert{} RetrogradeActivity.kt | funcs: supportFragmentInjector, fragmentInjector \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\android\RetrogradeAppCompatActivity.kt` \vert{} funcs: supportFragmentInjector, fragmentInjector \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\android\RetrogradeComponentActivity.kt` \vert{} funcs: supportFragmentInjector, fragmentInjector \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\PerActivity.kt` \vert{} PerActivity.kt \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\PerChildFragment.kt` \vert{} PerChildFragment.kt \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\PerFragment.kt` \vert{} PerFragment.kt \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\graphics\ColorUtils.kt` \vert{} funcs: randomColor, color \vert{}

## Controles y Skins (91)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\GameScreenLayout.kt` \vert{} funcs: buildConstraintSet, buildConstraintSetPortrait, buildConstraintSetLandscape, buildConstraintSetLandscapeNoOverlay \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\SkinEditor.kt` \vert{} Which skin a controller uses ([controller] is its name). Players who had chosen black and w | funcs: load, save, variant, setVariant \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\input\GamePadBindingActivity.kt` \vert{} funcs: handleKeyEvent \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\input\GamePadShortcutBindingActivity.kt` \vert{} funcs: handleKeyEvent \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\library\LibraryPageKeys.kt` \vert{} The shoulder buttons of a gamepad turn the library's pages: L1 or L2 goes to the previous p | funcs: attach, detach, handle, directionOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\inputdevices\ConsoleButtons.kt` \vert{} The buttons a console has, by the names printed on it, read from its touch skin: the skin s | funcs: keysFor \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\inputdevices\InputDevicesSettingsScreen.kt` \vert{} funcs: inputDevicesConsoleRoute, InputDevicesSettingsScreen, InputDevicesConsoleScreen, rememberConsoles, ConsolesCategory \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\inputdevices\InputDevicesSettingsViewModel.kt` \vert{} The console whose mapping this page shows and changes; null for the mapping all consoles sh | funcs: resetAllBindings, resetSystemBindings, unbindAllButtons, initializeState, getEnabledDevicesViews \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\skins\SkinGalleryScreen.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\skins\SkinLayoutEditorScreen.kt` \vert{} Full-screen 1:1 immersive controller layout studio outside a game. | funcs: skinLayoutRoute, SkinLayoutEditorScreen \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelInput.kt` \vert{} Turbo buttons being held, by (port, RetroPad key), and the normal buttons held, the same wa | funcs: getAllTiltConfigurations, getControllerConfigState, refreshControllerConfigs, sendStickMotions, sendMergedMotionEvents \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelTouchControls.kt` \vert{} funcs: getTouchControlsSettings, getTouchHapticFeedbackMode, updateTouchControllerSettings, resetTouchControls, updateScreenOrientation \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\StickDpad.kt` \vert{} The PlayStation left stick also presses the D-pad, for games made before the DualShock that | funcs: axis \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\InputBindingUpdater.kt` \vert{} Saved in the background (the screen closes right away); the settings list updates when it l | funcs: getTitle, getMessage, handleKeyEvent, onKeyDown, onKeyUp \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\inputclass\InputClass.kt` \vert{} funcs: getInputKeys, getAxesMap \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\inputclass\InputClassGamePad.kt` \vert{} funcs: getInputKeys, getAxesMap \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\inputclass\InputClassKeyboard.kt` \vert{} funcs: getInputKeys, getAxesMap \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\inputclass\InputClassUnknown.kt` \vert{} funcs: getInputKeys, getAxesMap \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\InputDeviceManager.kt` \vert{} The button mapping of every enabled device. With a [systemId], a device that has its own ma | funcs: getInputBindingsObservable, getDeviceBindingsObservable, getSystemsWithOwnMappingObservable, preferenceChanges, getGameShortcutsObservable \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\InputKey.kt` \vert{} funcs: displayName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\InputUtils.kt` \vert{} funcs: inputKeySetOf, inputKeysOf, retroKeysOf, bindingsOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\lemuroiddevice\LemuroidInputDevice.kt` \vert{} funcs: getCustomizableKeys, getDefaultBindings, isSupported, isEnabledByDefault, getSupportedShortcuts \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\lemuroiddevice\LemuroidInputDeviceGamePad.kt` \vert{} funcs: getDefaultBindings, getDefaultBindingForKey, isEnabledByDefault, getSupportedShortcuts, isSupported \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\lemuroiddevice\LemuroidInputDeviceKeyboard.kt` \vert{} funcs: getCustomizableKeys, getDefaultBindings, isEnabledByDefault, getSupportedShortcuts, isSupported \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\lemuroiddevice\LemuroidInputDeviceUnknown.kt` \vert{} funcs: getDefaultBindings, isSupported, isEnabledByDefault, getSupportedShortcuts, getCustomizableKeys \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\RetroKey.kt` \vert{} funcs: displayName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\ShortcutBindingUpdater.kt` \vert{} Saved in the background (the screen closes right away); the settings list updates when it l | funcs: getTitle, getMessage, handleKeyEvent, onKeyDown, onKeyUp \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\input\TurboKeys.kt` \vert{} Turbo buttons: a gamepad button bound to one of these presses the button it stands for over | funcs: isTurbo, toTurbo, baseOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\ControllerConfigsManager.kt` \vert{} Where a port's choice is kept. A port that offers a light gun keeps it per game: a Zapper p | funcs: getControllerConfigs, getSharedPreferencesId, getPreferenceKey, getDefaultConfig \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\compose\MergedPaddingValues.kt` \vert{} funcs: asPaddingValues, plus \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\controls\LemuroidControlAnalog.kt` \vert{} funcs: LemuroidControlAnalog \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\controls\LemuroidControlButton.kt` \vert{} funcs: LemuroidControlButton \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\controls\LemuroidControlCross.kt` \vert{} funcs: LemuroidControlCross \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\controls\LemuroidControlFaceButtons.kt` \vert{} funcs: LemuroidControlFaceButtons \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Arcade4.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Arcade6.kt` \vert{} funcs: rememberCentralAnchorsForSixButtons \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Atari2600.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Atari7800.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\BaseLayout.kt` \vert{} funcs: BaseLayoutLeft, BaseLayoutRight \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\DOS.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\GB.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\GBA.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Genesis3.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Genesis6.kt` \vert{} funcs: rememberCentralAnchorsForSixButtons \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\GG.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Lynx.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\MelonDS.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\N64.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\NES.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\NGP.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\Nintendo3DS.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\PCE.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\PSP.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\PSX.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\PSXDualShock.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\shared\Controls.kt` \vert{} funcs: SecondaryButtonSelect, SecondaryButtonL1, SecondaryButtonL2, SecondaryButtonR1, SecondaryButtonR2 \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\SMS.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\SNES.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\layouts\WS.kt` \vert{} - \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\LemuroidPadTheme.kt` \vert{} funcs: gray, compositeFill, foregroundFill, icons \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\sensors\TiltConfiguration.kt` \vert{} funcs: process, controlIds \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\sensors\TiltSensor.kt` \vert{} Do nothing here | funcs: getTiltEvents, onRunStateChanged, start, pause, stop \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\settings\TouchControllerID.kt` \vert{} funcs: getConfig \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\settings\TouchControllerSettingsManager.kt` \vert{} funcs: computeInsetsPaddings, observeSettings, storeSettings, updateCachedSettings, resetSettings \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\GlassSurface.kt` \vert{} funcs: getOrCreate, GlassSurface \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidButtonForeground.kt` \vert{} funcs: LemuroidButtonForeground \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidButtonPressFeedback.kt` \vert{} funcs: LemuroidButtonPressFeedback \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidCentralButton.kt` \vert{} funcs: LemuroidCentralButton \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidCompositeForeground.kt` \vert{} funcs: LemuroidCompositeForeground \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidControlBackground.kt` \vert{} funcs: LemuroidControlBackground \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidCrossForeground.kt` \vert{} funcs: LemuroidCrossForeground, LemuroidCrossButton \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\ui\LemuroidCrossForegroundAlternate.kt` \vert{} funcs: LemuroidCrossForegroundAlternate \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\radial\utils\LemuroidGamePadUtils.kt` \vert{} funcs: buildCentral6ButtonsAnchors \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\ArcaduneSkins.kt` \vert{} Small pictures drawn on buttons whose name says less than a picture: the DS microphone, | funcs: fillOf, labelOf \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\ArcaduneSkinView.kt` \vert{} The player's changes to a skin: global size & opacity, screen scale & position, plus option | funcs: controlScale, effectiveScale, screenScaleOf, screenOffsetOf, hasScreenChangesAt \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\ConsoleShell.kt` \vert{} Where each screen is in the picture the emulator draws, in that picture's own pixels: one s | funcs: fitIn, withPictureRatio, single \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\DsOverlayScreens.kt` \vert{} Where the DS small screen sits when the DS is sideways on Stretch to fill: the main screen | funcs: resolve, fromKey, component1, component2, placeDsOverlayScreens \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\HandTunedLayouts.kt` \vert{} The layouts the player arranged by hand on a phone (2026-11-21), one per console and \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\SkinArt.kt` \vert{} Designed artwork for a skin, like Delta's: a picture for the body and one for each control, | funcs: part, folder, artKey, artCarriesLabel \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\SkinArtLoader.kt` \vert{} Holds all controllers across both orientations so the gallery and game transitions never th | funcs: isCached, cached, load, loadGrain, decodeAssetBitmap \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\SkinDark.kt` \vert{} The Dark look of a light console (the NES, SNES, N64, Game Boy, DS, PlayStation...): its ow | funcs: hasDarkLook, darkened, liftedIfBlack, readableOnDark, lightened \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\SkinInput.kt` \vert{} The touch handling of Arcadune's skins, for every finger at once. | funcs: onDown, onMove, onUp, applyDown, applyMove \vert{}
| `lemuroid-touchinput\src\main\java\com\swordfish\touchinput\skin\SkinSpread.kt` \vert{} One control as it is drawn: a circle for round buttons, sticks and d-pads (whose square box | funcs: movedTo, push, overlapPairs, gapBetween \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\Controller.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\gamepad\GamepadsManager.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: getGamepadKeyEvent \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\controller\ControllerConfig.kt` \vert{} PlayStation DualShock: the left stick also presses the D-pad (at its edge), for games made | funcs: getTouchControllerConfig, isPortShown \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\controller\MultiTouchGestureDetector.java` \vert{} https://github.com/dinuscxj/MultiTouchGestureDetector/blob/master/multitouchgesturedetector \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\controller\TouchControllerCustomizer.kt` \vert{} private lateinit var touchDetector: MultiTouchGestureDetector | funcs: getEvents, onBegin, onScale, onMove, onRotate \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\WorkerKey.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\ControllerConfigs.kt` \vert{} Light guns. Each is a choice for the port the console plugs its gun into, next to a pad wit | funcs: subclass \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\files\InputStreamUtils.kt` \vert{} - \vert{}

## Audio (35)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\achievements\RetroAchievementsSoundPlayer.kt` \vert{} Plays a synthesized crystalline trophy chime and a double-pulse tactile celebration | funcs: playUnlockCelebration, release, playChime, triggerHaptics, buildStaticTrack \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\PlayTimeTracker.kt` \vert{} funcs: appendPendingJournal, flushPendingToDatabase, serializeJournalRecord, parseJournalText, formatForGame \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\AudioSmoothing.kt` \vert{} Arcadune's own "Smooth sound", for cores that play their system's raw sound without the con | funcs: hasSwitch, preferenceKey, filterFor \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\datatype\Effect.kt` \vert{} Unless required by applicable law or agreed to in writing, software \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\datatype\EffectDescription.kt` \vert{} Unless required by applicable law or agreed to in writing, software \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\datatype\ParamDescription.kt` \vert{} Unless required by applicable law or agreed to in writing, software \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\EffectsAdapter.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: bindEffect, onStartTrackingTouch, onStopTrackingTouch, onProgressChanged, updateEffectParam \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\MainActivity.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: onRequestPermissionsResult, handleMidiDevices, onDeviceAdded \vert{}
| `libretrodroid\src\main\cpp\oboe\apps\fxlab\app\src\main\kotlin\com\mobileer\androidfxlab\NativeInterface.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: addEffect, enableEffectAt, updateParamsAt, removeEffectAt, rotateEffectAt \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\audio-device\src\main\java\com\google\oboe\samples\audio_device\AudioDeviceAdapter.java` \vert{} Unless required by applicable law or agreed to in writing, software \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\audio-device\src\main\java\com\google\oboe\samples\audio_device\AudioDeviceInfoConverter.java` \vert{} Unless required by applicable law or agreed to in writing, software \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\audio-device\src\main\java\com\google\oboe\samples\audio_device\AudioDeviceListEntry.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: getId \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\audio-device\src\main\java\com\google\oboe\samples\audio_device\AudioDeviceSpinner.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setup, setDirectionType, setupAudioDeviceCallback, onAudioDevicesAdded, onAudioDevicesRemoved \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\drumthumper\src\main\kotlin\com\plausibleaudio\drumthumper\DrumPlayer.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setupAudioStream, startAudioStream, teardownAudioStream, loadWavAssets, unloadWavAssets \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\drumthumper\src\main\kotlin\com\plausibleaudio\drumthumper\DrumThumperActivity.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: logDevices, onAudioDevicesAdded, onAudioDevicesRemoved, resetOutput, gainPosToGainVal \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\drumthumper\src\main\kotlin\com\plausibleaudio\drumthumper\TriggerPad.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: triggerDown, triggerUp, extractAttributes, calcTextSizeInPixels, onSizeChanged \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\hello-oboe\src\main\java\com\google\oboe\samples\hellooboe\BackgroundRunner.java` \vert{} This will avoid ANRs that can occur if the AudioServer or HAL crashes | funcs: handleMessage, handleMessageInBackground \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\hello-oboe\src\main\java\com\google\oboe\samples\hellooboe\MainActivity.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: handleMessageInBackground \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\hello-oboe\src\main\java\com\google\oboe\samples\hellooboe\PlaybackEngine.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setDefaultStreamValues, startEngine, stopEngine, setToneOn, setBufferSizeInBursts \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\LiveEffect\src\main\java\com\google\oboe\samples\liveEffect\DuplexStreamForegroundService.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: onStartCommand \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\LiveEffect\src\main\java\com\google\oboe\samples\liveEffect\LiveEffectEngine.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setRecordingDeviceId, setPlaybackDeviceId, delete, native_setDefaultStreamValues, setDefaultStreamValues \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\LiveEffect\src\main\java\com\google\oboe\samples\liveEffect\MainActivity.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: onClick, onItemSelected, onNothingSelected \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\MegaDrone\src\main\java\com\google\oboe\samples\megadrone\MainActivity.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: stopEngine, native_setDefaultStreamValues, setDefaultStreamValues \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\AudioPlayer.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setPlaybackEnabled, onStop, startAudioStreamNative, stopAudioStreamNative \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\MainActivity.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: MainControls, DefaultPreview \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\ui\theme\Color.kt` \vert{} - \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\ui\theme\Shape.kt` \vert{} - \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\ui\theme\Theme.kt` \vert{} Other default colors to override | funcs: SamplesTheme \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\minimaloboe\src\main\kotlin\com\example\minimaloboe\ui\theme\Type.kt` \vert{} Set of Material typography styles to start with \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\RhythmGame\src\main\java\com\google\oboe\samples\rhythmgame\GameSurfaceView.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: native_onTouchInput, native_surfaceDestroyed, surfaceDestroyed \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\RhythmGame\src\main\java\com\google\oboe\samples\rhythmgame\MainActivity.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: setDefaultStreamValues, native_onStart, native_onStop, native_setDefaultStreamValues \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\RhythmGame\src\main\java\com\google\oboe\samples\rhythmgame\RendererWrapper.java` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: native_onSurfaceCreated, native_onSurfaceChanged, native_onDrawFrame, onSurfaceCreated, onSurfaceChanged \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\SoundBoard\src\main\kotlin\com\google\oboe\samples\soundboard\MainActivity.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: startEngine, stopEngine, native_setDefaultStreamValues, setup, setDefaultStreamValues \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\SoundBoard\src\main\kotlin\com\google\oboe\samples\soundboard\MusicTileView.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: onConfigurationChanged, onTileOn, onTileOff, getIndexFromLocation, onDraw \vert{}
| `libretrodroid\src\main\cpp\oboe\samples\SoundBoard\src\main\kotlin\com\google\oboe\samples\soundboard\NoteListener.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: noteOn, noteOff, onTileOn, onTileOff \vert{}

## Cores y Video (38)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\coreselection\CoresSelectionViewModel.kt` \vert{} funcs: buildUiState \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\shortcuts\ShortcutsGenerator.kt` \vert{} Prefer custom cover URI (local file) if set | funcs: pinShortcutForGame, retrieveBitmap, retrieveFallbackBitmap, getDesiredIconSize, supportShortcuts \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\achievements\HardcorePolicy.kt` \vert{} Single authoritative boundary policy for RetroAchievements Hardcore Mode. | funcs: currentEpoch, bumpEpoch, isEpochValid, resolveLaunchDecision, canLoadSaveState \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\coreoptions\CoreOption.kt` \vert{} funcs: fromLibretroDroidVariable \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\coreoptions\CoreOptionsPreferenceHelper.kt` \vert{} funcs: addPreferences, addControllers, convertToPreference, buildListPreference \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\coreoptions\LemuroidCoreOption.kt` \vert{} funcs: getKey, getDisplayName, getEntries, getEntriesValues, getCurrentValue \vert{}
| `lemuroid-app-ext-free\src\main\java\com\swordfish\lemuroid\ext\feature\core\CoreUpdaterImpl.kt` \vert{} CoreManager.kt | funcs: downloadCores, retrieveFile, retrieveAssets, downloadCoreFromGithub, downloadFile \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\core\CoreUpdaterImpl.kt` \vert{} funcs: downloadCores, downloadAlternativeCoreFromGithub, installCores, computePlayModuleName, waitForCompletion \vert{}
| `lemuroid-metadata-libretro-db\src\main\java\com\swordfish\lemuroid\metadata\libretrodb\db\LibretroDatabase.kt` \vert{} funcs: gameDao \vert{}
| `lemuroid-metadata-libretro-db\src\main\java\com\swordfish\lemuroid\metadata\libretrodb\db\LibretroDBManager.kt` \vert{} - \vert{}
| `lemuroid-metadata-libretro-db\src\main\java\com\swordfish\lemuroid\metadata\libretrodb\LibretroDBMetadataProvider.kt` \vert{} it can be any disc's, so its title drops the disc part. The cover keeps the full name, whic | funcs: withoutDiscNumber, retrieveMetadata, convertToGameMetadata, findByFilename, findByPathAndFilename \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\AchievementsBridge.kt` \vert{} funcs: onRetryableFailure, onCompletedResponse, openTrack, readSector, firstTrackSector \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\AchievementsData.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\DetachedVirtualFile.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\GLRetroShader.kt` \vert{} This program is free software: you can redistribute it and/or modify \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\GLRetroView.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: getAudioDropoutCount \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\GLRetroViewData.kt` \vert{} This program is free software: you can redistribute it and/or modify \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\ImmersiveMode.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\KtUtils.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: runOnUIThread, isUIThread \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\LibretroDroid.java` \vert{} This program is free software: you can redistribute it and/or modify | funcs: create, loadGameFromPath, loadGameFromBytes, loadGameFromVirtualFiles, resume \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\RetroException.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\RumbleEvent.kt` \vert{} Represents a rumble event. Libretro exposes two independently controlled motors. The streng \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\ShaderConfig.kt` \vert{} This program is free software: you can redistribute it and/or modify \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\Variable.kt` \vert{} - \vert{}
| `libretrodroid\src\main\java\com\swordfish\libretrodroid\VirtualFile.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\LibretroTitleMatcher.kt` \vert{} Finds the libretro database entry that belongs to a game even when the names differ in regi | funcs: baseTitle, normalize, regionRank, findBest \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\assetsmanager\NoAssetsManager.kt` \vert{} funcs: clearAssets, retrieveAssetsIfNeeded \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\assetsmanager\PPSSPPAssetsManager.kt` \vert{} The zip is saved first and checked against its published fingerprint, then unpacked. | funcs: clearAssets, retrieveAssetsIfNeeded, handleSuccess, updatedRequested, getAssetsDirectory \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoreFingerprints.kt` \vert{} SHA-256 of every file Arcadune downloads and runs, taken from its GitHub release. \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoresSelection.kt` \vert{} funcs: getSelectedCores, getAllSelectedCores, updateCoreConfigForSystem, getCoreConfigForSystem, getSelectedCoreConfigForSystemFlow \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoreUpdater.kt` \vert{} funcs: downloadCores, downloadFile, downloadZip \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoreVariable.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoreVariablesManager.kt` \vert{} The options for a core: its defaults, then the player's choices for the system, then (when | funcs: getOptionsForCore, hasGameSettings, convertMapToCoreVariables, convertCoreVariablesToMap, retrieveCustomCoreVariables \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\DownloadVerifier.kt` \vert{} Checks downloaded emulator cores and assets against the SHA-256 fingerprints built into the | funcs: sha256, expectedCoreFingerprint, verifyCore, verify \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\GpuLimits.kt` \vert{} What this phone's graphics chip can draw into, asked once with a small hidden OpenGL ES con | funcs: maxTextureSize, query \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\coroutines\CoroutineUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\coroutines\FlowUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\coroutines\LifecycleUtils.kt` \vert{} - \vert{}

## Guardados y Backups (28)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\saves\SavesSettingsViewModel.kt` \vert{} Every game takes part in finding shared save names, not only the listed ones. | funcs: suggestedGameSaveFileName, refresh, warmSingleGameOptions, runSaveOperation, exportSavesFolder \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\savesync\SaveSyncSettingsViewModel.kt` \vert{} funcs: refresh, buildState, computeCoreNames, computeCoreVisibleNames, getContext \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelSaves.kt` \vert{} The cartridge clock; empty for games without one. | funcs: saveSlot, canLoadStateForEpoch, loadSlot, captureSaveSnapshot, writeSaveSnapshot \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\savesync\SaveSyncWork.kt` \vert{} funcs: doWork, shouldPerformSaveSync, shouldScheduleThisSync, displayNotification, enqueueManualWork \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\SaveSyncPreferences.kt` \vert{} funcs: addSaveSyncPreferences, updatePreferences, onPreferenceTreeClick, keySyncEnabled, keyForceSync \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\settings\States.kt` \vert{} funcs: rememberHarmonyPreferences, booleanPreferenceState, indexPreferenceState \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\settings\SafeBooleanPreferenceSettingValueState.kt` \vert{} funcs: rememberSafePreferenceBooleanSettingState, reset \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\settings\SafeIndexPreferenceSettingValueState.kt` \vert{} funcs: rememberSafePreferenceIndexSettingState, reset \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\settings\SafeIntPreferenceSettingValueState.kt` \vert{} funcs: rememberSafePreferenceIntSettingState, reset \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\settings\SafeStringsSetPreferenceSettingValueState.kt` \vert{} funcs: rememberSafePreferenceStringsSetSettingState, reset \vert{}
| `lemuroid-app-ext-free\src\main\java\com\swordfish\lemuroid\ext\feature\savesync\SaveSyncManagerImpl.kt` \vert{} funcs: getProvider, getSettingsActivity, isSupported, isConfigured, getLastSyncInfo \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\savesync\DriveFactory.kt` \vert{} DriveFactory.kt | funcs: create \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\savesync\SaveSyncManagerImpl.kt` \vert{} funcs: getProvider, getSettingsActivity, isSupported, isConfigured, getLastSyncInfo \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\backup\SavesArchive.kt` \vert{} Reads and writes backups of saves and save states as a single zip file. | funcs: write, read, stagingFolderFor, resolveTarget \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\backup\SavesBackupManager.kt` \vert{} Backs up, restores, inspects, and exports the user's saves and save states via the system | funcs: roots, suggestedFileName, initialOrCachedStats, inspectStorage, backup \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\backup\SavesStorageInspector.kt` \vert{} Inspects on-device save/state folders and formats user-visible storage paths and export lis | funcs: inspect, listExportableSaveFiles, formatDisplayPath, supportsSingleFileSave, readBoundedSaveBytes \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\IncompatibleStateException.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\migrators\MelonDsSavesMigrator.kt` \vert{} funcs: loadPreviousSaveForGame \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\migrators\SavesMigrator.kt` \vert{} funcs: loadPreviousSaveForGame \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\SaveFileLocator.kt` \vert{} Decides which file holds a game's battery save (.srm). | funcs: stemOf, collidingGames, locate, consoleFile, likePrefix \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\SaveInfo.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\SavesCoherencyEngine.kt` \vert{} The date of an old DeSmuME save converted for melonDS (see DesmumeMigrationHandler). | funcs: shouldDiscardAutoSaveState \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\SavesManager.kt` \vert{} The game's battery save, or null when it has none yet. | funcs: getSaveRAM, setSaveRAM, getRTC, setRTC, getSaveRAMInfo \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\SaveState.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\StatesManager.kt` \vert{} True when the files are on disk, so callers can say so (a failed write used to go unnoticed | funcs: getSlotSave, setSlotSave, deleteSlotSave, getAutoSaveInfo, getAutoSave \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\saves\StatesPreviewManager.kt` \vert{} A mostly-black game frame can contain a few bright pixels. Do not zoom into those. | funcs: getPreviewForSlot, setPreviewForSlot, deletePreviewForSlot, cropBlackBorders, scalePreview \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\savesync\SaveSyncManager.kt` \vert{} funcs: getProvider, getSettingsActivity, isSupported, isConfigured, getLastSyncInfo \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\coroutines\MutableStateProperty.kt` \vert{} funcs: getValue, setValue \vert{}

## Biblioteca y Portadas (61)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\covermanager\CoverManagerViewModel.kt` \vert{} Finds the games whose cover does not load. Every cover is loaded once through the app's ima | funcs: check, isKnown, publish, loads \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\GameService.kt` \vert{} Android 15 enforces a 6-hour rolling quota on dataSync foreground services. | funcs: onBind, onStartCommand, onTimeout, displayNotification, hideNotification \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\game\RetroAchievementsOverlay.kt` \vert{} Non-interactive in-game RetroAchievements HUD overlay. | funcs: RetroAchievementsOverlay \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\library\LibraryViewModel.kt` \vert{} The game library as one row of pages the player swipes through, like Delta: Favorites, Rece | funcs: gamesOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\MainGameContextActions.kt` \vert{} funcs: MainGameContextActions, ContextActionContent \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\achievements\GameViewModelAchievements.kt` \vert{} Authoritative runtime flag consulted by save-state loading, cheats, rewind, and pause | funcs: buildNativeConfig, setTransitionInProgress, showStatusBanner \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\covers\CoverCompression.kt` \vert{} Covers are stored small: a downloaded cover is scaled down to at most [MAX_SIDE] pixels and | funcs: compress, compressFile, intercept \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\covers\CoverPlaceholderDrawable.kt` \vert{} The cover of a game without artwork: a clean monochrome card holding just Arcadune's pixel | funcs: draw, setAlpha, setColorFilter, getOpacity, getIntrinsicWidth \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\covers\CoverUtils.kt` \vert{} Covers are kept in the app's own storage, not in its cache folder: Android empties app cach | funcs: loadCover, buildImageLoader, coversDirectory, moveCoversOutOfCacheOnce, clearOldLargeCoversOnce \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\covers\LibretroThumbnailsMirrorInterceptor.kt` \vert{} thumbnails.libretro.com is sometimes unreachable. The same images are published in the | funcs: intercept, findOnMirror, tryMirror, candidateFileNames, closestFileName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\covers\ThrottleFailedThumbnailsInterceptor.kt` \vert{} funcs: intercept \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\ExternalRomMatcher.kt` \vert{} Finds the library game for a ROM file another app (a frontend such as Daijisho, ES-DE or ZN | funcs: findGame, pickBest, pathParts, fileNameOf \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\GameLauncher.kt` \vert{} Starts [game]. Returns false when the request is ignored because another launch is still | funcs: launchGameAsync, waitForPreviousGameToFinish, tryStartLaunch, onLaunchEnded \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\GameProcessLock.kt` \vert{} funcs: acquire, isHeldByAnotherProcess \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\ShaderChooser.kt` \vert{} funcs: getShaderForSystem, getDefaultShaderForSystem, getHDShaderForSystem, getLowQualityHdMode, getMediumQualityHdMode \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelCheats.kt` \vert{} Keeps the cheats of the running game in line with the list the player keeps in the game men | funcs: applyWhenReady, gameClosed, lastGameExitWasCrash, apply, clearForHardcoreNow \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelRetroGameView.kt` \vert{} The running game and its screen filter, so options changed in the game menu can be applied. | funcs: getGameState, initialize \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelRewind.kt` \vert{} Rewind: while the game runs, a save state is taken every [SNAPSHOT_INTERVAL_MS] and kept in | funcs: takeSnapshots, currentCoroutineContextIsActive, push, onRewindPressed, clearAndDisable \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelSideEffects.kt` \vert{} funcs: getUiEffects, showToast, showMenu, loadQuickSave, requestSuccessfulFinish \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\game\viewmodel\GameViewModelTilt.kt` \vert{} funcs: changeTiltConfiguration, getTiltConfiguration, getSimulatedTiltEvents \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\GameInteractor.kt` \vert{} Copies the image at [sourceUri] into app-private storage, then stores | funcs: onGamePlay, onGameQuickResume, onGameRestart, onFavoriteToggle, onCreateShortcut \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\CoreUpdateBroadcastReceiver.kt` \vert{} funcs: onReceive \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\CoreUpdateWork.kt` \vert{} funcs: doWork, bindMyWorkerFactory \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\LibraryIndexBroadcastReceiver.kt` \vert{} funcs: onReceive \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\LibraryIndexScheduler.kt` \vert{} funcs: scheduleLibrarySync, scheduleCoreUpdate, cancelLibrarySync, cancelCoreUpdate \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\LibraryIndexWork.kt` \vert{} funcs: doWork, bindMyWorkerFactory \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\library\PendingOperationsMonitor.kt` \vert{} funcs: anyOperationInProgress, anySaveOperationInProgress, anyLibraryOperationInProgress, isDirectoryScanInProgress, operationsInProgress \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\main\GameLaunchTaskHandler.kt` \vert{} Let's slightly delay the sync. Maybe the user wants to play another game. | funcs: handleGameStart, handleGameFinish, cancelBackgroundWork, rescheduleBackgroundWork, handleUnsuccessfulGameFinish \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\GameShortcut.kt` \vert{} funcs: getDefault, displayName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\LightGunGames.kt` \vert{} Games that are played with a light gun, so their gun port starts on the gun without the pla | funcs: isGunGame, normalize \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\startup\GameProcessInitializer.kt` \vert{} funcs: create, dependencies \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\games\GameUtils.kt` \vert{} funcs: getGameSubtitle, getSystemNameForGame \vert{}
| `lemuroid-metadata-libretro-db\src\main\java\com\swordfish\lemuroid\metadata\libretrodb\db\dao\GameDao.kt` \vert{} funcs: findByName, findByFileName, findAllByFileName, findByCRC, findBySerial \vert{}
| `lemuroid-metadata-libretro-db\src\main\java\com\swordfish\lemuroid\metadata\libretrodb\db\entity\LibretroRom.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\core\CoreLibraryLocator.kt` \vert{} Authoritative locator and GitHub release URL builder for all Arcadune emulation cores. | funcs: isDeviceAbiHosted, selectSupportedAbi, buildDownloadUrlString, buildDownloadUri, getVersionedCoresDirectory \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\game\GameLoader.kt` \vert{} GameLoader.kt | funcs: load \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\game\GameLoaderError.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\CoreID.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\covers\CustomCoverManager.kt` \vert{} Manages custom cover artwork files stored in the app's private external storage. | funcs: getCoversDirectory, extensionForUri, coverFileForGame, importCover, deleteCover \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\dao\DataFileDao.kt` \vert{} funcs: selectDataFilesForGame, selectByLastIndexedAtLessThan, insert, delete \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\dao\GameDao.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: selectById, selectByIdFlow, selectByFileUri, selectByFileUris, selectByLastIndexedAtLessThan \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\dao\GameListQuery.kt` \vert{} funcs: orderBy, parse, bySystems \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\dao\GameSearchDao.kt` \vert{} Sanitizes arbitrary user input into safe FTS4 prefix tokens (`token*`). | funcs: migrate, migrateFtsForVersion10, sanitizeFtsQuery, search, rawSearch \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\dao\Migrations.kt` \vert{} SG-1000 became its own console. Its .sg games used to be listed as Master System, and a res | funcs: migrate \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\entity\DataFile.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\entity\Game.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: displayName, displayCoverUrl, areItemsTheSame, areContentsTheSame \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\db\RetrogradeDatabase.kt` \vert{} RetrogradeDatabase.kt | funcs: gameDao, dataFileDao, gameSearchDao, gameSearchDaoInternal \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\ExposedSetting.kt` \vert{} One choice. [neededTextureSize] is how wide a picture the graphics chip must hold for it (0 | funcs: fitsThisPhone, valuesForThisPhone \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\GameSystem.kt` \vert{} GameSystem.kt \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\LemuroidLibrary.kt` \vert{} GameLibrary.kt | funcs: indexLibrary, indexProviders, indexSingleProvider, processBatch, fetchEntriesFromDatabase \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\metadata\GameMetadata.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\metadata\GameMetadataProvider.kt` \vert{} GameMetadataProvider.kt | funcs: retrieveMetadata \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\MetaSystemID.kt` \vert{} only for Arcade (without separating FBNeo, MAME2000 or MAME2003). \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\StorageFilesMerger.kt` \vert{} funcs: mergeDataFiles, normalizeFileName, parseM3uEntries, parseCueFileReferences, extractM3UEntries \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\SystemCoreConfig.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\library\SystemID.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\GameCacheUtils.kt` \vert{} funcs: getDataFileForGame, getCacheFileForGame, getCacheDirForGame, buildPath \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\RomFolders.kt` \vert{} The folders with the player's games: the main one (chosen first, kept where it always was) | funcs: mainFolder, extraFolders, allFolders, addExtra, removeExtra \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\RomFiles.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\scanner\MagicNumber.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\scanner\SerialScanner.kt` \vert{} multiDisc: one file that holds several discs (a multi-disc PBP). Its serial can be any disc \vert{}

## Otros (103)
| Ruta relativa | Resumen / funciones clave |
| :--- | :--- |
| `baselineprofile\src\main\java\com\swordfish\lemuroid\baselineprofile\BaselineProfileGenerator.kt` \vert{} Refer to the [baseline profile documentation](https://d.android.com/topic/performance/basel | funcs: generate \vert{}
| `baselineprofile\src\main\java\com\swordfish\lemuroid\baselineprofile\StartupBenchmarks.kt` \vert{} This test class benchmarks the speed of app startup. | funcs: startupCompilationNone, startupCompilationBaselineProfiles, benchmark \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\LemuroidApplication.kt` \vert{} Android's automatic startup is switched off for this app (see the manifest), which also | funcs: onRetryableFailure, onCompletedResponse, openTrack, readSector, firstTrackSector \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\LemuroidApplicationComponent.kt` \vert{} RetrogradeApplicationComponent.kt \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\LemuroidApplicationModule.kt` \vert{} RetrogradeApplicationModule.kt | funcs: context, saveSyncManager, mainActivity, externalGameLauncherActivity, gameActivity \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\home\HomeViewModel.kt` \vert{} False when a ROMs folder was chosen but Android no longer lets Arcadune read it. Games then | funcs: getViewStates, changeLocalStorageFolder, chooseLostFolderAgain, updatePermissions, isRomsFolderReadable \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\MainNavigationRoutes.kt` \vert{} A 100% opaque surface per destination so underlying screens never bleed through. \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\MainTopBar.kt` \vert{} funcs: MainTopBar \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\main\MainViewModel.kt` \vert{} funcs: buildStateFlow, changeRoute \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\achievements\RetroAchievementsSettingsViewModel.kt` \vert{} funcs: onUsernameChanged, onPasswordChanged, signIn, refreshAccountIfNeeded, refreshAccount \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\advanced\AdvancedSettingsViewModel.kt` \vert{} funcs: buildState, resetAllSettings \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\bios\BiosSettingsViewModel.kt` \vert{} funcs: importPicked, clearPickResult, displayName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\general\SettingsViewModel.kt` \vert{} funcs: folderName, refreshSavesSummary \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\feature\settings\SettingsManager.kt` \vert{} The screen filter of [game]: its own one when it has settings of its own, otherwise its con | funcs: getString, autoSave, rewindEnabled, hapticFeedbackMode, lowLatencyAudio \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\mobile\shared\NotificationsManager.kt` \vert{} funcs: gameRunningNotification, libraryIndexingNotification, installingCoresNotification, saveSyncNotification, showSaveFailedNotification \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\achievements\RetroAchievementsModels.kt` \vert{} - \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\rumble\RumbleManager.kt` \vert{} funcs: collectAndProcessRumbleEvents, stopAllVibrators, getVibrators, vibrate, computeAmplitude \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\HapticFeedbackMode.kt` \vert{} funcs: parse \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\HDModeQuality.kt` \vert{} funcs: parse \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\SettingsInteractor.kt` \vert{} The ROMs folder is kept: clearing it made the next scan see no files at all, and the game | funcs: changeLocalStorageFolder, resetAllSettings, deleteDownloadedCores \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\settings\StorageFrameworkPickerLauncher.kt` \vert{} Another games folder next to the main one (re-picking one already there only renews | funcs: showStorageAccessFrameworkNotSupportedDialog, onActivityResult, updatePersistableUris, startLibraryIndexWork, pickFolder \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\startup\DebugInitializer.kt` \vert{} funcs: create, enableStrictMode, dependencies \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\startup\MainProcessInitializer.kt` \vert{} funcs: create, dependencies \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\storage\cache\CacheCleanerWork.kt` \vert{} funcs: doWork, performCleaning, cleanLRU, cleanAll, enqueueCleanCacheLRU \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\systems\MetaSystemInfo.kt` \vert{} funcs: getName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\update\AppUpdater.kt` \vert{} Updates Arcadune from its GitHub releases: finds the latest release, downloads the same kin | funcs: checkAutomatically, check, download \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\update\UpdateInstallReceiver.kt` \vert{} Android shows its "Do you want to update this app?" screen. | funcs: onReceive \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\shared\update\UpdatePanel.kt` \vert{} The update notice of the library: shown only while there is an update to get. The X hides i | funcs: UpdateNotice, dismissedVersion, dismiss, UpdateSettingsContent \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\ComposeUtils.kt` \vert{} funcs: stringListResource, ComposableLifecycle \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\ContextUtils.kt` \vert{} funcs: retrieveProcessName \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\settings\Components.kt` \vert{} On a wide screen (landscape, tablets) the cards keep a readable width, centred. | funcs: LemuroidSettingsPage, LemuroidLazySettingsPage, LemuroidSettingsSwitch, LemuroidSettingsMenuLink, LemuroidSettingsGroup \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\settings\LemuroidSettingsList.kt` \vert{} funcs: LemuroidSettingsList \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\settings\LemuroidSettingsListMultiSelect.kt` \vert{} funcs: LemuroidSettingsListMultiSelect \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\android\WorkManagerUtils.kt` \vert{} funcs: createSyncForegroundInfo \vert{}
| `lemuroid-app\src\main\java\com\swordfish\lemuroid\app\utils\settings\SharedPreferenceUtils.kt` \vert{} - \vert{}
| `lemuroid-app-ext-free\src\main\java\com\swordfish\lemuroid\ext\feature\context\ContextHandler.kt` \vert{} funcs: attachBaseContext \vert{}
| `lemuroid-app-ext-free\src\main\java\com\swordfish\lemuroid\ext\feature\review\ReviewManager.kt` \vert{} The real ReviewManager is implemented in the play version. This is basically stubbed. | funcs: initialize, launchReviewFlow \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\context\ContextHandler.kt` \vert{} funcs: attachBaseContext \vert{}
| `lemuroid-app-ext-play\src\main\java\com\swordfish\lemuroid\ext\feature\review\ReviewManager.kt` \vert{} Only sessions which lasted more than 10 minutes considered good sessions | funcs: initialize, launchReviewFlow \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsAuthClient.kt` \vert{} funcs: loginWithPassword, verifyAndRefreshAccount, parseLoginPayload, executeLoginRequest \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsConsoleMap.kt` \vert{} funcs: getConsoleId, isSupported, isCoreHardcoreCompliant, hardcoreUnsupportedReason, libretroLibraryName \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsOfflineQueue.kt` \vert{} funcs: dedupeKey, prefs, queueLockFile, parseSubmissionPostData, computeAwardAchievementSignature \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsPreferences.kt` \vert{} Public builds keep this `false` until Arcadune's `User-Agent` receives official | funcs: isHardcoreActive, isHardcoreApproved, prefs, observeState \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsTokenStore.kt` \vert{} Let the cipher pick the IV. Android Keystore keys refuse an IV chosen by the caller | funcs: encrypt, decrypt, engine \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\achievements\RetroAchievementsUserAgent.kt` \vert{} funcs: build, redactSecrets, sanitizeToken \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\bios\Bios.kt` \vert{} funcs: displayName \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\bios\BiosManager.kt` \vert{} BIOS files picked by hand in Settings are not in the games folder: a rescan must keep them. | funcs: getMissingBiosFiles, deleteBiosBefore, getBiosInfo, getBiosInfoAsync, tryAddBiosAfter \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\Cheat.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\CheatApplier.kt` \vert{} Makes the emulator's cheats match the player's list. | funcs: clear, enable, activeCheats, apply, undoCheatsFor \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\CheatPolicy.kt` \vert{} Decides how a cheat code is handed to an emulator core. | funcs: systemIgnoresCheats, chunks, isSupported, isMasterCode, isNotNeeded \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\CheatsDownloader.kt` \vert{} Downloads the cheats of a game from libretro's public cheat database | funcs: download, listFileNames, rawUrl, fetch, parseTreeNames \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\CheatsStore.kt` \vert{} Keeps each game's cheats in a small JSON file inside [directory]. | funcs: load, save, loadApplied, saveApplied, startApplying \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\cheats\ChtParser.kt` \vert{} Reads cheat files in the libretro ".cht" format: | funcs: parse, unquote, decodeEntities \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\AndroidWorkerInjection.kt` \vert{} funcs: inject \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\AndroidWorkerInjectionModule.kt` \vert{} funcs: workerInjectorFactories, workerInjectorFactoriesWithStringKeys \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\HasWorkerInjector.kt` \vert{} funcs: workerInjector \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\injection\PerApp.kt` \vert{} This program is free software: you can redistribute it and/or modify \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\logging\TimberLoggingHandler.kt` \vert{} https://android.googlesource.com/platform/frameworks/base.git/+/master/core/java/com/androi | funcs: close, flush, publish, getAndroidLevel, loggerNameToTag \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\migration\DesmumeMigrationHandler.kt` \vert{} Converts DeSmuME (.dsv / footer-tagged .srm) and melonDS raw (.srm) Nintendo DS battery sav | funcs: resolveSaveData, selectRawSave, convertDsvToRaw \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\preferences\SharedPreferencesHelper.kt` \vert{} stored directory which are only read in the main process. | funcs: getSharedPreferences, getSharedPreferencesDataStore, getLegacySharedPreferences \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\BaseStorageFile.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\cache\CacheCleaner.kt` \vert{} 3% of the phone's storage, rounded to a supported size. A Dreamcast game is a copy of over | funcs: getSupportedCacheLimits, getDefaultCacheLimit, getClosestCacheLimit, getInternalMemorySize, cleanAll \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\DirectoriesManager.kt` \vert{} funcs: getInternalStatesDirectory, getCoresDirectory, getSystemDirectory, getStatesDirectory, getStatesPreviewDirectory \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\GroupedStorageFiles.kt` \vert{} funcs: allFiles \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\DocumentFileParser.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\LocalStorageProvider.kt` \vert{} LocalGameLibraryProvider.kt | funcs: listBaseStorageFiles, getStorageFile, getExternalFolder, walkDirectory, getDataFile \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\StorageAccessFrameworkProvider.kt` \vert{} Every games folder in turn (the main one, then the extra ones). A folder Android no longer | funcs: listBaseStorageFiles, getStorageFile, traverseDirectoryEntries, getGameRomFiles \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\local\StorageAccessLostException.kt` \vert{} - \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\StorageFile.kt` \vert{} StorageFile.kt \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\StorageProvider.kt` \vert{} GameLibraryProvider.kt | funcs: listBaseStorageFiles, getInputStream, getStorageFile, getGameRomFiles \vert{}
| `retrograde-app-shared\src\main\java\com\swordfish\lemuroid\lib\storage\StorageProviderRegistry.kt` \vert{} GameLibraryProviderRegistry.kt | funcs: getProvider \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\Android.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\bitmap\BitmapUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\compose\ComposeUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\db\CursorUtil.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\drawable\TextDrawable.kt` \vert{} funcs: draw, getOpacity, getIntrinsicWidth, getIntrinsicHeight, setAlpha \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\files\ChdReader.kt` \vert{} Pure-Kotlin reader for MAME CHD v3/v4/v5 disc images (CD-ROM, GD-ROM, DVD/raw). | funcs: readAt, close \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\files\FileUtils.kt` \vert{} funcs: extractExtension, discardExtension \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\graphics\GLSurfaceViewUtils.kt` \vert{} This rescaling limits the artifacts introduced by shaders. \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\graphics\GraphicsUtils.kt` \vert{} funcs: colorToRgb, colorToRgba, rgbaToColor, convertDpToPixel, convertPixelsToDp \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\BooleanKt.kt` \vert{} funcs: allTrue \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\ByteArrayKt.kt` \vert{} ByteArrayKt.kt \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\CollectionKt.kt` \vert{} CollectionKt.kt \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\CustomDelegates.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\FileKt.kt` \vert{} This program is free software: you can redistribute it and/or modify | funcs: readBytesUncompressedStream \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\IntentUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\IntKt.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\LongKt.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\MapUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\NullableUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\SequenceUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\SharedPreferencesDelegates.kt` \vert{} funcs: getValue, setValue, indexToPercentage \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\StringsUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\Utils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\kotlin\ViewGroupKt.kt` \vert{} ViewGroupKt.kt \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\math\Fraction.kt` \vert{} funcs: fromValue \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\math\GeometryUtils.kt` \vert{} funcs: computeSizeOfItemsAroundCircumference \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\math\MathUtils.kt` \vert{} funcs: linearInterpolation, distance, convertPolarCoordinatesToSquares, mapEllipticalDiskCoordinatesToSquare \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\paging\PagingUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\preferences\DummyDataStore.kt` \vert{} funcs: putString, putStringSet, putInt, putLong, putFloat \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\preferences\SharedPreferencesDataStore.kt` \vert{} funcs: putString, putStringSet, putInt, putLong, putFloat \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\view\ViewUtils.kt` \vert{} - \vert{}
| `retrograde-util\src\main\java\com\swordfish\lemuroid\common\xml\XmlPullParserUtil.kt` \vert{} Unless required by applicable law or agreed to in writing, software | funcs: skip, readText \vert{}

