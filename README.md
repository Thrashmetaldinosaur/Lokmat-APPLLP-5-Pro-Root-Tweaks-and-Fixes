# Lokmat APPLLP 5 Pro Root, Tweaks and Fixes

Tested on Android 15, build LOKMAT_APPLLP_5_PRO_EN_20261017, device YZL_C30_GD13_OLED_JL, slot A. Do not flash files intended for the 7 Pro.

## Verified watchface fixes
- S13MinimalWeather custom clockskin (actual active APPLLP 7 Pro design).
- Read-only Breezy Weather bridge (Magisk), with 600-second polling and stale-data protection.
- Launcher-scoped Fahrenheit conversion using Vector; native Fahrenheit setting remains unchanged.
- Correct face visually verified on APPLLP 5 Pro at 39 F; repeated 600-second bridge polling confirmed.

See [installation and rollback](watchface/INSTALL.md). Obtain Vector v2.2 from its upstream project.

## Other device status
Magisk root, OEM debloat and persistent Light Doze were completed in the project; Deep Doze is intentionally disabled. Google Services Framework registration has been submitted. See [root guide](root/README.md), [debloat](debloat/README.md), and [Light Doze module](light-doze/README.md).

No confidential OEM firmware or device-specific backups are included.



- [File Manager Plus default document picker](File-Manager-Plus-Default-Picker/README.md) — tested on the 5 Pro; Android preferred OPEN_DOCUMENT handler.
- [RoundCascade circular HeliBoard keyboard](RoundCascade-Circular-Keyboard/README.md) — tested 480×480 QWERTY and functional rows for the 5 Pro.
- [Show secure screens in scrcpy (No FLAG_SECURE v1.0)](Show-Secure-Screens-in-scrcpy/README.md) — tested on the 5 Pro Dec 17, 2026; System Framework-scoped Vector module so scrcpy and screenshots capture sign-in screens such as Audible's instead of black.
- [System-wide 25° display tilt](System-Wide-Tilt/README.md): ported from the APPLLP 7 Pro and tested on the 5 Pro on Dec 17, 2026. Includes the Quick Settings Tilt tile and the All Apps touch fix.
- [Swipe-down panel order + Wireless ADB tile](Quick-Settings-Order-and-Wireless-ADB/README.md): tested on the 5 Pro on Dec 17, 2026. Adds a Wireless ADB tile that opens Wireless debugging and sets a custom tile layout.
- [Left panel quick apps + Emby in slot 6](Left-Panel-Quick-Apps-and-Emby/README.md): tested on the 5 Pro on Dec 18, 2026. Sets four quick apps, hides the widget cards and forces Emby into the fixed 6th slot.
- [Crown turns change the volume](Crown-Turns-Volume/README.md): tested on the 5 Pro on Dec 20, 2026. A small root helper turns crown rotation into Volume Up/Down instead of scrolling. Pressing the crown is still Back.
- [Smaller notification cards](Smaller-Notification-Cards/README.md): tested on the 5 Pro on Dec 20, 2026. The 7 Pro's Compact Notifications v3.4 rebuilt for the 5 Pro (smaller text and icons, more cards on screen).
- [Charging screen: tap to close](Charging-Screen-Tap-to-Dismiss/README.md): tested on the 5 Pro on Dec 20, 2026. The unchanged 7 Pro module; the 5 Pro uses the same charging app.
- [WhatsApp as a linked device](WhatsApp-Linked-Device/README.md): tested on the 5 Pro on Dec 20, 2026. How to get WhatsApp's "Log in" QR code on the watch without registering it as your main phone.
- [Left panel: finger taps open apps](Left-Panel-Tap-Fix/README.md): tested on the 5 Pro on Dec 20, 2026. Fixes left-panel apps not opening with a real finger; the launcher read every tap as a swipe on round screens.
- [Make apps larger in square-screen mode](Square-Apps-Larger/README.md): tested on the 5 Pro on Dec 20, 2026. The 7 Pro's Square Scale module, set to 0.80 for the 5 Pro so corners don't clip.
- [Square and rectangle modes that work in every app](Square-and-Rectangle-Modes/README.md): Dec 27, 2026, updated to v1.9 on Dec 31. Replaces Square Scale. Chrome, Settings and recents now follow the Aspect ratio tile, both shapes fit the round screen, YouTube's bottom icons respond to taps, and app drawer taps and long press work better, also in tilt. Buttons just above the keyboard work in tilt too.
- [App drawer folders, Close all apps and Stay on charging](App-Drawer-Folders-v2.2/README.md): v2.2, folders tested on the 5 Pro on Dec 31, 2026. Folders open right on the home screen, without waiting for an app to start.
