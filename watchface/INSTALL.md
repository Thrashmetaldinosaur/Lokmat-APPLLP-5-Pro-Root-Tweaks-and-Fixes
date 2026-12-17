# S13MinimalWeather with Breezy Fahrenheit
This is the actual active APPLLP 7 Pro face, migrated and visually verified on the 5 Pro (480x480). The original degree-only temperature glyph is retained.
Tested on YZL_C30_GD13_OLED_JL, Android 15, LOKMAT_APPLLP_5_PRO_EN_20261017, slot A.
1. Root with Magisk, enable Zygisk, install upstream Vector v2.2 and Breezy Weather.
2. Extract S13MinimalWeather-APPLLP5-Pro-v1.0.zip. Run adb push S13MinimalWeather /sdcard/clockskin/ .
3. Install APPLLP5Pro-Watchface-Fahrenheit-Vector-v1.0.apk via adb install -r. Install APPLLP5Pro-Breezy-Watchface-Bridge-v1.0.zip in Magisk and reboot.
4. Set Vector scope only to com.android.launcher3/0 for com.appllp5.watchfacefahrenheit. CLI: adb shell su -c "/data/adb/modules/zygisk_vector/cli scope set com.appllp5.watchfacefahrenheit com.android.launcher3/0". Enable the module in Vector.
5. Set native Fahrenheit: adb shell settings put system step_user_metric 0. Restart launcher (adb shell am force-stop com.android.launcher3; adb shell input keyevent 3) to rescan imported faces. Long-press face and select S13MinimalWeather.
6. Verify displayed temperature and bridge log at /data/adb/modules/appllp5_breezy_bridge/bridge-status.log. Polling every 600 seconds confirmed in consecutive log entries; Breezy data older than 2 hours is skipped.
Rollback: select another face, disable the Fahrenheit hook in Vector, remove Breezy bridge in Magisk, reboot. No firmware changes required.
![Verified APPLLP 5 Pro face](verified-APPLLP5.png)
