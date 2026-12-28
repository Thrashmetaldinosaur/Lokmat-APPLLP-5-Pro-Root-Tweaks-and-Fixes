# Make apps larger in square-screen mode

> **Replaced on Dec 27, 2026** by [Square and rectangle modes that work in every app](../Square-and-Rectangle-Modes/README.md), which also fixes rectangle and the apps that ignored the tile. Kept here for reference.

Tested on the APPLLP 5 Pro on Dec 20, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Vector v2.2).

The screen-type tile in the swipe-down panel shrinks the current app into a square so square or portrait layouts fit the round screen. The stock preset makes the square small. This makes it as large as possible on the 5 Pro without clipping the corners.

This is the **unchanged** APPLLP 7 Pro module, `com.zvi.squarescale` (Square Scale v1.0), APK SHA-256 `58adc934d00d84b34c179a34df0609ad0f32ebdaad34e94d88a015565d084195`. The 5 Pro launcher's tile (`StatusPanelContentView.handleQsTileClick`, tile `app_screen_type`) writes the same settings as the 7 Pro:

| Setting | Off | On (stock) |
| --- | --- | --- |
| `watch_app_screen_type` | 0 | 1 |
| `watch_small_screen_stat` | 0 | 1 |
| `watch_small_screen_scale_h` / `_v` | 0.86 | 0.72 |

The module hooks the settings provider in `system_server` and replaces only the exact 0.72 write with the value of `persist.sys.square_scale` (default 0.85).

## 5 Pro size: 0.80

0.85 is right on the 7 Pro but clips the corners on the 5 Pro. The 5 Pro reports itself as 480x480 at 182 dpi, but with 339 dpi across and 254 dpi down, which can't match its round panel. Sizes from the 7 Pro don't carry over, so the value was set by eye. **0.80** (about 384 px) is the 5 Pro setting.

## Install
```
adb install -r --no-incremental SquareScale.apk
adb shell su -c "/data/adb/lspd/cli scope set com.zvi.squarescale android/0 system/0"
adb shell su -c "/data/adb/lspd/cli modules enable com.zvi.squarescale"
adb shell su -c "setprop persist.sys.square_scale 0.80"
adb reboot
```
On the 5 Pro the scope must include **`system`** (System Framework) as well as `android`. With only `android`, the module didn't load into `system_server`.

After the reboot, turn square on from the screen-type tile. If square is already on, turn it off and on again.

## Verified on the 5 Pro
- Vector log: `SquareScale: hooked SettingsProvider call` in `system_server`.
- A `PUT_system` provider call writing 0.72, the same path the tile uses, was replaced: `SquareScale: watch_small_screen_scale_h 0.72 -> 0.85` (before the 5 Pro value was set).
- `adb shell settings put` doesn't go through that path, so it can't be used to test the hook.

## Change the size
```
adb shell su -c "setprop persist.sys.square_scale 0.78"
```
Range 0.5 to 1.0. Applies the next time square is turned on.

## Rollback
Disable `com.zvi.squarescale` in Vector and reboot, or `adb uninstall com.zvi.squarescale`. Then `adb shell su -c "setprop persist.sys.square_scale ''"`.

**Warning:** this hooks `system_server`. A broken hook there can stop the watch from booting until the module is disabled (Vector safe mode).

Source: [Hook.java](Hook.java), [AndroidManifest.xml](AndroidManifest.xml), the same as the 7 Pro repo.
