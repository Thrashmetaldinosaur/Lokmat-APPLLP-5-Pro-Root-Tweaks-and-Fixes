# App drawer with folders, Close all apps and Stay on charging, v2.2 (`com.appllp5.fullfirstpage`)

Vector module, scope `com.android.launcher3` only. Download: [APPLLP5-App-Drawer-v2.2.apk](APPLLP5-App-Drawer-v2.2.apk) ([SHA-256](SHA256SUMS.txt)).

This is the 7 Pro's drawer module rebuilt for the 5 Pro. It only works on `LOKMAT_APPLLP_5_PRO_EN_20261017`, with the drawer set to style 5 (`adb shell settings get system app_list_style` shows `5`).

## What it does

- **Folders in the app drawer.** Up to 8, each with a preview of its apps. Open the **Folders** app in the drawer to create, edit or delete one. Apps in a folder leave the main list, and deleting the folder puts them back.
- **10 icons per page** and no large clock. The four favorites at the bottom stay.
- **Close all apps** tile in the swipe-down panel. It force stops running apps and clears app caches. Long press to choose which apps it leaves alone. Cache can include things you want to keep, such as songs a music app saved for offline use.
- **Stay on charging** tile, in place of Do Not Disturb. It keeps the screen on while charging.
- **Notification taps** open the app instead of dropping you back on the watch face.

The [7 Pro page](https://github.com/Thrashmetaldinosaur/lokmat-appllp-7-pro-root-and-fixes/blob/main/Firmware-V1.2-20261201/App-Drawer-Folders-CloseAll-StayOn-NotificationTap-v2.3.3/README.md) describes these in more detail. Differences on the 5 Pro: there is no favorites row or fifth favorite, Close all apps never closes Breezy Weather because the watch face gets its weather from it, and the notification fix also covers taps in the notification list.

## Folders open right away

Opening a folder used to start the module's own app. The first open after a restart, or after Android had closed that app, took 0.9 to 1.3 seconds on the 7 Pro. The home screen now shows the folder itself, which takes about 0.13 seconds, also the first time.

- No extra app has to start or stay running, so there is nothing to exempt from battery optimization.
- Tap an app to open it. Tap outside the folder, press Back or press Home to close it.
- If the new window can't be shown, the folder opens the old way.

## How the fast folders work

The module already runs inside the launcher. It catches the launcher's call to open a folder icon (`LauncherApps.startMainActivity`) and shows the folder in a window of the launcher instead. When the folder closes it calls the drawer's own `backFromApp()`. Without that the drawer thinks an app is still opening and ignores the next tap. The code is in `FolderWindow.java` and `FolderPopup.java`.

## Install

```powershell
adb install -r --no-incremental APPLLP5-App-Drawer-v2.2.apk
adb shell pm grant com.appllp5.fullfirstpage android.permission.WRITE_SECURE_SETTINGS
```

Turn the module on in Vector with the scope `com.android.launcher3`, then restart. Folders can't be saved without the `pm grant` step. **Don't run two drawer modules at once.**

## Testing (31 December 2026)

On the 5 Pro after a restart: folders opened one after another, with the watch upright and tilted. Taps were sent by command. The opening times above were measured on the 7 Pro. The other features load in this version but weren't tested again in it.

## Build

Android Gradle project, `compileSdk 35`, Java 17: `gradle :app:assembleDebug`. Your own build will have a different signing key, so uninstall the module before installing it.

## Remove

Turn the module off in Vector and restart, or run `adb uninstall com.appllp5.fullfirstpage` and restart. Apps in folders return to the main list.
