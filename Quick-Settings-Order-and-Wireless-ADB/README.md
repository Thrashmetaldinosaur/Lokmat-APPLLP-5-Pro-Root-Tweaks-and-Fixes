# APPLLP 5 Pro: swipe-down panel order and a Wireless ADB tile

**Tested on December 17, 2026** on the rooted LOKMAT APPLLP 5 Pro (`YZL_C30_GD13_OLED_JL`), Android 15, build `LOKMAT_APPLLP_5_PRO_EN_20261017`, Magisk + Zygisk Vector.

This adds two things to the watch's swipe-down panel:

1. A **Wireless ADB** tile (gear icon, same as the [APPLLP 7 Pro shortcut](https://github.com/Thrashmetaldinosaur/Lokmat-APPLLP-7-Pro-Root-and-Fixes/tree/main/OEM-Launcher-Media-and-Wireless-ADB-v6)) that opens Android's native **Wireless debugging** screen. It doesn't switch ADB on by itself.
2. A script that sets the panel to this layout, listed from the bottom of the panel (the first thing you see) up to Edit:

| Row (bottom first) | Tiles |
| --- | --- |
| 1 | Aspect ratio · Bluetooth · Tilt |
| 2 | Data · Flashlight · Wi-Fi |
| 3 | Bri.Bar (wide) · Location |
| 4 | Wireless ADB · Airplane · DND |

The Tilt tile comes from the [System-wide Tilt](../System-Wide-Tilt/README.md) modules. Without them, row 1 is just Aspect ratio and Bluetooth.

The panel belongs to the OEM launcher (`StatusPanelContentView` / `StatusPanelAdapter` in `com.android.launcher3`), not Android SystemUI. The Wireless ADB tile exists only in memory, and the OEM's own saved tile preferences are left alone.

## 1. Wireless ADB tile

```sh
adb install -r --no-incremental APPLLP5-Wireless-ADB-Tile-v1.0.apk
adb shell su -c "/data/adb/lspd/cli scope set com.appllp5.wirelessadbtile com.android.launcher3/0"
adb shell su -c "/data/adb/lspd/cli modules enable com.appllp5.wirelessadbtile"
adb shell su -c "am force-stop com.android.launcher3"
```

Use `--no-incremental`. With an incremental install, Vector couldn't read the APK at boot. Restarting the launcher was enough to load this module; a reboot works too.

## 2. Panel order

The OEM launcher saves the panel in `qs_tile_list` inside `/data/user/0/com.android.launcher3/shared_prefs/spUtils.xml`, as a JSON list ordered from the top of the panel down. [reorder_qs.py](reorder_qs.py) shows the tiles listed in its `ORDER` and hides the rest. Edit `ORDER` to choose a different layout. It keeps every tile's on/off state and adds nothing new to the saved list.

```sh
adb shell su -c "cp -p /data/user/0/com.android.launcher3/shared_prefs/spUtils.xml /data/local/tmp/spUtils.ORIGINAL.xml"
adb shell su -c "cp /data/user/0/com.android.launcher3/shared_prefs/spUtils.xml /sdcard/spUtils.xml"
adb pull /sdcard/spUtils.xml spUtils.ORIGINAL.xml
python reorder_qs.py spUtils.ORIGINAL.xml spUtils.NEW.xml
adb push spUtils.NEW.xml /sdcard/spUtils.NEW.xml
adb shell su -c "am force-stop com.android.launcher3; P=/data/user/0/com.android.launcher3/shared_prefs/spUtils.xml; cp /sdcard/spUtils.NEW.xml \$P; chown system:system \$P; chmod 660 \$P; restorecon \$P; rm /sdcard/spUtils.xml /sdcard/spUtils.NEW.xml"
adb shell input keyevent 3
```

Stop the launcher before copying the file back. Otherwise it can overwrite the change from memory. You can still rearrange the panel afterwards with the watch's own **Edit** button.

## Verified on the watch

- The launcher logged both hooks (`APPLLP5_WADB_TILE: tile inserted first`) and the Tilt tile, inserted after the last visible tile.
- Screen captures of the panel matched the layout above, from Edit at the top down to Aspect ratio · Bluetooth · Tilt at the bottom.
- Tapping Wireless ADB opened `com.android.settings/.SubSettings` on the **Use wireless debugging** page. ADB Wi-Fi stayed off until it was switched on by hand.

## Rollback

```sh
adb shell su -c "/data/adb/lspd/cli modules disable com.appllp5.wirelessadbtile"
adb shell su -c "am force-stop com.android.launcher3; P=/data/user/0/com.android.launcher3/shared_prefs/spUtils.xml; cp /data/local/tmp/spUtils.ORIGINAL.xml \$P; chown system:system \$P; chmod 660 \$P; restorecon \$P"
adb shell input keyevent 3
```

Optionally `adb uninstall com.appllp5.wirelessadbtile`.

## Build from source

`src/` has the hook and minimal Xposed stubs. [build.py](build.py) builds without Gradle, using JDK 17, build-tools 35.0.0, the `android-35` platform jar and a debug keystore.

APK SHA-256: `cc8f9c12bde7fbcd967241695de31d4c6204fe9ec5a9b44c8f3615f27bd92cbe`
