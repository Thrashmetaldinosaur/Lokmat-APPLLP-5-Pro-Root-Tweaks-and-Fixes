# APPLLP 5 Pro: system-wide display tilt (ported from the 7 Pro)

**Tested on December 17, 2026** on the rooted LOKMAT APPLLP 5 Pro (`YZL_C30_GD13_OLED_JL`), Android 15, build `LOKMAT_APPLLP_5_PRO_EN_20261017`, 480 × 480 display, Magisk + Zygisk Vector.

The whole watch interface rotates clockwise (25° by default) so it's easier to read with your wrist held straight out. That includes video, games and other native graphics. A Quick Settings **Tilt** tile switches it on and off, and the app drawer's icon taps still land on the right app while tilted.

This is the same set of modules as the [APPLLP 7 Pro tilt fix](https://github.com/Thrashmetaldinosaur/Lokmat-APPLLP-7-Pro-Root-and-Fixes/tree/main/System-Wide-Tilt-and-AllApps-Touch-Fix), with the same unmodified APKs. Before installing, every launcher class and method the hooks depend on was checked in the 5 Pro's OEM launcher (`MtkLauncher3QuickStep`), and all 17 were found. The global transform reads the display size at runtime, so it detects 480 × 480 on its own. Package and setting names keep their `appllp7` prefix.

## Modules

| Component | Package | Vector scope | Files |
| --- | --- | --- | --- |
| Global display tilt v1.1 | `com.appllp7.privilegedrootprobe` | **System Framework** only | [GlobalDisplayTilt-v1.1](GlobalDisplayTilt-v1.1/) |
| All Apps touch-coordinate fix v1.0 | `com.appllp7.allappscoordfix` | `com.android.launcher3` only | [AllAppsCoordinateFix-v1.0](AllAppsCoordinateFix-v1.0/) |
| OEM Quick Settings Tilt tile v0.2 | `com.appllp7.oemtilttile` | `com.android.launcher3` only | [OEMTiltTile-v0.2](OEMTiltTile-v0.2/) |

## Installation

1. Install all three APKs. **Use `--no-incremental`.** On this watch, an incremental install left Vector unable to read the APK at boot, so the module silently didn't load.

   ```sh
   adb install -r --no-incremental GlobalDisplayTilt-v1.1/Privileged-Root-Probe-v1.1-stable.apk
   adb install -r --no-incremental AllAppsCoordinateFix-v1.0/AllApps-Coordinate-Fix-v1.0-stable.apk
   adb install -r --no-incremental OEMTiltTile-v0.2/APPLLP-OEM-Tilt-Tile.apk
   ```

2. Set the scopes and enable the modules. These commands use the Vector CLI as root; in that CLI, System Framework is the `system` entry.

   ```sh
   adb shell su -c "/data/adb/lspd/cli scope set com.appllp7.privilegedrootprobe system/0 android/0"
   adb shell su -c "/data/adb/lspd/cli scope set com.appllp7.allappscoordfix com.android.launcher3/0"
   adb shell su -c "/data/adb/lspd/cli scope set com.appllp7.oemtilttile com.android.launcher3/0"
   adb shell su -c "/data/adb/lspd/cli modules enable com.appllp7.privilegedrootprobe com.appllp7.allappscoordfix com.appllp7.oemtilttile"
   ```

3. Set the defaults, then reboot:

   ```sh
   adb shell settings put global appllp7_tilt_target_angle 25
   adb shell settings put global appllp7_tilt_scale_percent 100
   adb shell settings put global appllp7_allapps_touchfix_enabled 1
   adb shell settings put global appllp7_tilt_angle 0
   adb reboot
   ```

4. Use the **Tilt** tile in the swipe-down Quick Settings panel, or `adb shell settings put global appllp7_tilt_angle 25`.

The tilt works alongside the 5 Pro 10-icon app drawer module (`com.appllp5.fullfirstpage`); both loaded together after reboot.

## Verified on the 5 Pro

- After reboot, the Vector log showed all three modules loading. GlobalDisplayTilt reported `APPLIED angle=0 zoom=100% width=480.0 height=480.0`, and the All Apps fix reported `HOOKS READY`.
- Setting the angle to 25 applied `root matrix 25 deg zoom=100% on 480.0x480.0`. Captures of the charging screen, the watch face and the app drawer were all rotated 25° clockwise.
- In the tilted 10-icon app drawer, an injected tap on the visible Status Hub icon opened Status Hub.
- The launcher logged the Tilt tile being inserted into Quick Settings, and its on/off state matched the angle.

**Not yet tested on the 5 Pro:** tapping the tile with a finger, video playback while tilted, and behaviour after a reboot with tilt left on. The [7 Pro page](https://github.com/Thrashmetaldinosaur/Lokmat-APPLLP-7-Pro-Root-and-Fixes/tree/main/System-Wide-Tilt-and-AllApps-Touch-Fix) lists what was tested there, and its known limitation also applies here. The interface is a rotated square on a round screen, so content in the corners (bottom-left with a clockwise tilt) can fall outside the visible circle.

## Rollback

```sh
adb shell settings put global appllp7_tilt_angle 0                 # straighten immediately
adb shell settings put global appllp7_allapps_touchfix_enabled 0   # disable drawer correction
adb shell su -c "/data/adb/lspd/cli modules disable com.appllp7.privilegedrootprobe com.appllp7.allappscoordfix com.appllp7.oemtilttile"
adb reboot
```

## APK SHA-256

| Component | File | SHA-256 |
| --- | --- | --- |
| GlobalDisplayTilt-v1.1 | `Privileged-Root-Probe-v1.1-stable.apk` | `5b434d4565c2c6a1bc1778774970e76dff65cc1eb9160c990ee6c245213186bf` |
| AllAppsCoordinateFix-v1.0 | `AllApps-Coordinate-Fix-v1.0-stable.apk` | `ca58018d6355145a1a43bf9721f16d5429a5be8cd3300542728954cbc4f1b67a` |
| OEMTiltTile-v0.2 | `APPLLP-OEM-Tilt-Tile.apk` | `5d4d6a341ba16c03faec0321052022f58395811d51e1d88496471098b88f2b29` |

