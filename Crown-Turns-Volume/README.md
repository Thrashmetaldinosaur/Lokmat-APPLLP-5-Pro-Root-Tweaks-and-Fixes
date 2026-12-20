# Crown turns change the volume

Tested on the APPLLP 5 Pro on Dec 20, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Magisk root).

Turning the crown changes the volume and shows the normal volume slider, instead of scrolling the app on screen.
Pressing the crown is still **Back**, because the press comes from a separate input device (`mtk-kpd`) that this doesn't touch.

## How it works
The crown's rotation is its own input device, `rotary-encoder` (`REL_WHEEL`). `crownvol` is a small native root helper that:
1. grabs that device exclusively (`EVIOCGRAB`), so Android and apps no longer receive crown scrolls;
2. creates a virtual keyboard, `appllp5-crown-volume`, that can only send Volume Up and Volume Down;
3. sends one volume key press for each detent of the crown.

A Magisk `service.d` script starts it after boot and restarts it if it ever exits.

Android 14's accessibility `setMotionEventSources(SOURCE_ROTARY_ENCODER)` didn't receive crown events on this firmware, so a root helper is used instead.

## Files
- `crownvol`: arm64 binary built with NDK r27 (`aarch64-linux-android34-clang -O2`).
  SHA-256 `441edaf25e3a67e80a4f2ab3be3a650db0e335ede56414ca2f4a9ff4a0a3c4a8`
- `crownvol.c`: its source.
- `crownvol.sh`: the boot script, which goes in `/data/adb/service.d/`.
- `install.sh`: copies both into place and starts the helper right away.

## Install
```
adb push crownvol crownvol.sh install.sh /data/local/tmp/
adb shell "tr -d '\r' < /data/local/tmp/install.sh > /data/local/tmp/i.sh; su -c 'sh /data/local/tmp/i.sh'"
```
No reboot is needed.

## Settings
- Swap direction: `adb shell su -c "touch /data/adb/crownvol/invert; pkill -x crownvol"` (it restarts within 3 seconds).
- Back to normal direction: `adb shell su -c "rm /data/adb/crownvol/invert; pkill -x crownvol"`

## Rollback
- Crown scrolling back right away: `adb shell su -c "touch /data/adb/crownvol/disable; pkill -x crownvol"`
- Remove completely: `adb shell su -c "rm -rf /data/adb/service.d/crownvol.sh /data/adb/crownvol"`, then reboot.

Build: `aarch64-linux-android34-clang -O2 -Wall -o crownvol crownvol.c` from the Android NDK.
