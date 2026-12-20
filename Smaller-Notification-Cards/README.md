# Smaller notification cards (`com.appllp5.compact` v1.0)

Tested on the APPLLP 5 Pro on Dec 20, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Vector v2.2).

This is the APPLLP 7 Pro's Compact Notifications v3.4 rebuilt for the 5 Pro. The 5 Pro's launcher has the same
`NotificationPanelAdapter` and card view ids, so the only changes are the package name and the firmware check.

## What it does
It shrinks LOKMAT's notification cards so more fit on the round screen:
- Title 14 sp on one line, body 12 sp with up to two lines, time 10 sp
- App icon 24 dp
- Tighter spacing above and below

Card width, side insets, buttons, swipe to dismiss and taps are unchanged.

## Verified
After a launcher restart the Vector log shows every card part found by name and `ROW_RESIZED`:
```
APPLLP5CompactV3: hook registration create=1 bind=2 active=true
APPLLP5CompactV3.3: ids root=0x7f0a037d card=0x7f0a0176 title=0x7f0a044e body=0x7f0a042c time=0x7f0a044d icon=0x7f0a01dd
APPLLP5CompactV3: ROW_RESIZED: title=14sp body=12sp icon=24dp bottom=2dp; ...
```

## Install
```
adb install -r --no-incremental APPLLP5-Compact-Notifications-v1.0.apk
adb shell su -c "/data/adb/lspd/cli scope set com.appllp5.compact com.android.launcher3/0"
adb shell su -c "/data/adb/lspd/cli modules enable com.appllp5.compact"
adb shell su -c "am force-stop com.android.launcher3"
```
The launcher restarts by itself; no reboot is needed. APK SHA-256 `69e76a1c2f3c0913a77420a13c0b8bdf2f51087298980d2137c30d9fa8aa2a96`.

## Rollback
Disable the module in Vector and restart the launcher (`am force-stop com.android.launcher3`).

## Build
`python build.py` (JDK 17, Android SDK build-tools 35.0.0, android-35 platform, debug keystore).
`src/stubs` holds compile-only Xposed API stubs.
