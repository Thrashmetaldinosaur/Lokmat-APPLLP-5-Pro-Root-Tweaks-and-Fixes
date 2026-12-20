# Charging screen: tap to close

Tested on the APPLLP 5 Pro on Dec 20, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Vector v2.2).

A short tap on the green charging animation closes it to the watch face, and charging keeps going. Swipes, long presses and the buttons behave as before.

This is the **unchanged** APPLLP 7 Pro module (`com.appllp7.chargetap` v0.1). The 5 Pro ships the same charging app,
`com.wiite.power` (`/product/app/WearInChargingUiRound`, v1.1.0) with the same `com.wiiter.power.activity.MainActivity`,
so the 7 Pro APK works as is. APK SHA-256 `b2a7c238df79389171314716d642a4c66bb69571384aff0276deadfa069af053`, identical to the 7 Pro release.

## Install
```
adb install -r --no-incremental APPLLP-ChargeTap-v0.1.apk
adb shell su -c "/data/adb/lspd/cli scope set com.appllp7.chargetap com.wiite.power/0"
adb shell su -c "/data/adb/lspd/cli modules enable com.appllp7.chargetap"
adb shell settings put global appllp7_charging_tap_dismiss_enabled 1
adb shell su -c "am force-stop com.wiite.power"
```

## Verified on the 5 Pro
- Vector log: `APPLLP7ChargeTap: Charging screen tap hook ready` in `com.wiite.power`.
- Two test taps on the charging screen each logged `Charger screen dismissed by tap` and returned to the launcher.

## Rollback
- Instant: `adb shell settings put global appllp7_charging_tap_dismiss_enabled 0`
- Full: disable `com.appllp7.chargetap` in Vector, then `adb uninstall com.appllp7.chargetap`.
  **Don't uninstall `com.wiite.power`.** `rollback.sh` does the same, with an optional serial and `--uninstall`.

Source: [ChargeTapDismiss.java](ChargeTapDismiss.java). It hooks `MainActivity.dispatchTouchEvent` and calls `finish()` for a single-finger tap of 800 ms or less that moves no more than 36 dp.
