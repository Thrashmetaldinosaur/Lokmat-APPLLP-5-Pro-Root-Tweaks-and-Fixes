# Left panel: finger taps open apps

Tested on the APPLLP 5 Pro on Dec 20, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Vector v2.2).

## The problem

Tapping an app in the left panel (QuickCenter, the swipe-right screen with the quick apps) did nothing with a real finger. `adb shell input tap` on the same spot opened the app, which made it look fine from a PC.

## Cause

`com.android.launcher3.feature.quickcenter.QuickCenterView.getMoveDirection()` checks the touch slop only when the screen is **not** round. On the round 5 Pro it treats the first `ACTION_MOVE` of every touch as a swipe and picks a direction straight away. With zero movement that is "horizontal", so `onInterceptTouchEvent()` steals the gesture and the icon only gets `ACTION_CANCEL`.

A finger always sends at least one `ACTION_MOVE` during a tap, even without moving, because the touchscreen reports pressure and contact-size changes. `input tap` sends only down and up, which is why it worked. A recorded finger tap replayed with `sendevent` reproduced the failure exactly. The same tap without the pressure change worked.

## The fix

`com.appllp5.leftpaneltap` (Vector/LSPosed, scope `com.android.launcher3` only) hooks `getMoveDirection()`. While the finger is still inside the touch slop, it does what the firmware does on square screens: no direction yet and no intercept. Swipes past the slop are unchanged, so swiping the panel closed still works.

APK: `APPLLP5-Left-Panel-Tap-Fix-v1.0.apk`, SHA-256 `fb68ac4f292cf4e3dfe113ce667ab54db5acdf9a152b6fe8f5b09a4646999a7a`.

## Install
```
adb install -r --no-incremental APPLLP5-Left-Panel-Tap-Fix-v1.0.apk
adb shell su -c "/data/adb/lspd/cli scope set com.appllp5.leftpaneltap com.android.launcher3/0"
adb shell su -c "/data/adb/lspd/cli modules enable com.appllp5.leftpaneltap"
adb shell su -c "am force-stop com.android.launcher3"
```

## Verified on the 5 Pro
- Vector log: `APPLLP5-LeftPanelTap: hooked QuickCenterView.getMoveDirection`.
- A recorded finger tap on Chrome, replayed with `sendevent`, did nothing before the fix and opened Chrome after it.
- Real finger taps on the panel open apps. Swiping the panel closed still works.

## Rollback
Disable `com.appllp5.leftpaneltap` in Vector and force-stop the launcher, or `adb uninstall com.appllp5.leftpaneltap`.

## Source
`src/` has the module (`Hook.java`, manifest, scope) and the Xposed API stubs it compiles against. `python build.py` builds and signs it with the Android SDK (build-tools 35, android-35) and JDK 17.
