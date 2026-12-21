# Left panel: quick apps, no widget cards, Emby in slot 6

Tested on the APPLLP 5 Pro on Dec 18, 2026 (build LOKMAT_APPLLP_5_PRO_EN_20261017, Vector v2.2).

The left panel (swipe right from the home screen) ends up as one row of six apps and nothing else:
Chrome, T-Mobile Tuesdays, Status Hub, File Manager Plus, the stock recents button, then **Emby**.

![verified](verify-left-panel.png)

## What it does
1. **Quick apps.** `edit.py` writes the first four apps into the launcher database (`quick_app_table`).
   Edit the `apps` list in the script for your own picks. The stock UI allows at most 4.
2. **Hide widget cards.** The same script sets `is_visible = 0` for every card in
   `quick_center_appwidgets_table` except card type 1 (the quick apps row). Weather, battery and the others disappear.
3. **Slot 6 forced to Emby.** The 6th slot is normally a fixed "all apps" button that settings cannot change.
   The Vector module `com.appllp5.quickcenterslot6` (`APPLLP5-Left-Panel-Slot6-v1.0.apk`) hooks the launcher's
   quick-app row and puts Emby there, with a tap that opens Emby.
   - Pick another app: `adb shell settings put global appllp5_quickcenter_slot6 <package>/<activity>`
   - Restore the stock button: `adb shell settings put global appllp5_quickcenter_slot6 off`

## Install
```
adb install -r --no-incremental APPLLP5-Left-Panel-Slot6-v1.0.apk
adb shell su -c "/data/adb/lspd/cli modules enable com.appllp5.quickcenterslot6"
adb shell su -c "/data/adb/lspd/cli scope set com.appllp5.quickcenterslot6 com.android.launcher3/0"
```
Database edit (back it up first):
```
D=/data/user/0/com.android.launcher3/databases
adb shell "su -c 'cp $D/launcher3-database /data/local/tmp/ld.db; chmod 644 /data/local/tmp/ld.db'"
adb pull /data/local/tmp/ld.db launcher3-database
cp launcher3-database launcher3-database.backup
python edit.py launcher3-database
adb push launcher3-database /data/local/tmp/ld_new.db
adb shell "su -c 'am force-stop com.android.launcher3; cp /data/local/tmp/ld_new.db $D/launcher3-database; rm -f $D/launcher3-database-journal; chown system:system $D/launcher3-database; chmod 660 $D/launcher3-database; restorecon $D/launcher3-database'"
```
No reboot is needed. The launcher restarts on its own.

## Rollback
Disable the module in Vector, then push the backup database the same way.

## Build
`python build.py` (JDK 17 + Android SDK build-tools 35.0.0 + android-35 platform; signs with the debug keystore).
The `src/stubs` folder holds compile-only Xposed API stubs. No OEM source is included.

## Update, Dec 20, 2026
T-Mobile Tuesdays was removed and **Play Store** (`com.android.vending/.AssetBrowserActivity`) added in its place, using the same database method.
The stock picker's + button does nothing once the row is full, so edit the database instead.

If tapping a quick app with your finger does nothing, install the [left panel tap fix](../Left-Panel-Tap-Fix/README.md).
