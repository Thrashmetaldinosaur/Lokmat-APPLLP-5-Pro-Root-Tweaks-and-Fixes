LOKMAT APPLLP 5 Pro â€” DigitalPureBlackBreezy + Breezy Weather / Fahrenheit

Device model: YZL_C30_GD13_OLED_JL
Firmware: LOKMAT_APPLLP_5_PRO_EN_20261017, Android 15, slot A.
ADB USB serial at install: YOUR_ADB_SERIAL (verify before reuse; serial may vary on other watches).

FILES
- Pure-Face-APPLLP7-ORIGINAL.zip: exact original 7 Pro user-owned watchface archive. Checksum SHA256 4255c34cb4d1a3459b4d896aa0a0f7fc214b08084c8aecb8012ce950ac8d8cb2.
- DigitalPureBlack: original recovered clockskin, unmodified (95 files).
- DigitalPureBlackBreezy: customized face, weather temperature suffix Â°F, original preserved.
- DigitalPureBlackBreezy-APPLLP5-Pro-v1.0.zip: installable custom clockskin assets.
- Vector-v2.2-3080-Release.zip: official JingMatrix Vector Magisk framework, SHA256 9ee8323575d615f7b3f1076ff60b2a63a49390ef11881b52632311a37f6f79cc.
- APPLLP5Pro-Watchface-Fahrenheit-Vector-v1.0.apk: dedicated Vector hook for APPLLP 5 Pro, package com.appllp5.watchfacefahrenheit.
- APPLLP5Pro-Fahrenheit-LauncherHook-SOURCE-v1.0.zip: complete sanitized Java source + Gradle project and Xposed API stubs.
- APPLLP5Pro-Breezy-Watchface-Bridge-v1.0.zip: Magisk background bridge that reads Breezy's on-device SQLite database read-only and refreshes OEM weather values every 600 sec.
- BreezyRead.c / breezy-read-aarch64: source and Android arm64 native helper for read-only current weather data.

DATA FLOW
Breezy Weather (org.breezyweather, current position) local database -> read-only native helper -> Magisk service.sh -> Android Settings.System.WeatherTemp (C rounded) + WeatherIcon (condition) -> OEM launcher face.
Vector launcher-only hook intercepts com.wiite.support.watchface.runtime.SettingsProvider.getWeatherTemperature() float result and converts C to Fahrenheit in memory. It tells only the launcher to use the metric rendering branch to avoid a blank face. Other apps and native setting step_user_metric=0 remain Fahrenheit.
The Magisk bridge skips missing or >2h-stale weather data, does not force a network update, and leaves the original Breezy database untouched. It does not alter weather source, network, system partitions or notifications. Actual refresh cadence depends on Breezy's own scheduling.

REINSTALL ON EXACT SAME MODEL / FIRMWARE (Windows)
1. Root with Magisk and enable Zygisk. Backup userdata and original watchfaces.
2. In PowerShell, set $adb="$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"; $s="YOUR_ADB_SERIAL", then verify & $adb devices -l and & $adb -s $s shell getprop ro.build.display.id. DO NOT RUN if model/build differs.
3. & $adb -s $s shell mkdir -p /sdcard/clockskin
   & $adb -s $s push ".\DigitalPureBlackBreezy" /sdcard/clockskin/
4. & $adb -s $s install -r ".\APPLLP5Pro-Watchface-Fahrenheit-Vector-v1.0.apk"
5. In Magisk Modules install official Vector ZIP and Breezy Bridge ZIP (or push files to /data/local/tmp and use su -c '/debug_ramdisk/magisk --install-module /data/local/tmp/<name>.zip'). Fully reboot.
6. Set Vector module scope ONLY to com.android.launcher3 (user 0). Using Vector CLI:
   & $adb -s $s shell su -c '/data/adb/modules/zygisk_vector/cli scope set com.appllp5.watchfacefahrenheit com.android.launcher3/0'
   & $adb -s $s shell su -c '/data/adb/modules/zygisk_vector/cli modules ls'
7. Ensure & $adb -s $s shell settings put system step_user_metric 0 (native Fahrenheit); restart launcher or reboot.
8. On watch, long-press face, swipe to DigitalPureBlackBreezy and tap to select.
9. Verify: & $adb -s $s shell su -c 'cat /data/adb/modules/appllp5_breezy_bridge/bridge-status.log'
   & $adb -s $s shell settings get system step_user_metric -> 0
   & $adb -s $s shell cmd deviceidle enabled light -> 1 (if optional Light Doze installed)
   & $adb -s $s shell cmd deviceidle enabled deep -> 0.
   Screenshots and log must verify displayed Â°F and updates, not just a copied ZIP.

ROLLBACK
- Select previous Original DigitalPureBlack face or another stock face on watch. Original remains installed.
- Disable/remove com.appllp5.watchfacefahrenheit in Vector (CLI: 'modules disable com.appllp5.watchfacefahrenheit'); reboot or restart launcher.
- Remove Magisk module 'appllp5_breezy_bridge' in Magisk and reboot. This does not touch Breezy data or system Fahrenheit units.
- If no other use for Vector, remove Vector through Magisk after disabling its hooked modules.
- Return stock weather values via normal OEM Weather app refresh; this bridge does not delete or change OEM weather DB.
- No factory reset, flash or firmware modification is necessary to reverse these add-ons.

REMINDERS
- Do not apply the 7 Pro Vector hook directly on the 5 Pro. The adapted APK is guarded for this exact firmware.

