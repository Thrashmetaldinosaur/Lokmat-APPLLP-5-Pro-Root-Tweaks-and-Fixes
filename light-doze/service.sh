#!/system/bin/sh
# APPLLP 5 Pro Android 15 - Magisk service.sh
MODDIR=${0%/*}
LOG="$MODDIR/boot-status.log"
note(){ echo "$(/system/bin/date '+%Y-%m-%dT%H:%M:%S%z') | $*" >> "$LOG"; }
note "service.sh launched"
DEVICE=$(/system/bin/getprop ro.product.device)
ANDROID=$(/system/bin/getprop ro.build.version.release)
SLOT=$(/system/bin/getprop ro.boot.slot_suffix)
if [ "$DEVICE" != "YZL_C30_GD13_OLED_JL" ] || [ "$ANDROID" != "15" ] || [ "$SLOT" != "_a" ]; then
  note "ABORT unexpected device=$DEVICE android=$ANDROID slot=$SLOT"
  exit 1
fi
i=0
while [ "$i" -lt 60 ]; do
  [ "$(/system/bin/getprop sys.boot_completed)" = "1" ] && break
  /system/bin/sleep 2
  i=$((i + 1))
done
if [ "$(/system/bin/getprop sys.boot_completed)" != "1" ]; then
  note "ABORT Android boot incomplete"
  exit 1
fi
/system/bin/sleep 8
apply(){
  out=$(/system/bin/cmd deviceidle disable deep 2>&1) || { note "FAIL disable deep: $out"; return 1; }
  out=$(/system/bin/cmd deviceidle enable light 2>&1) || { note "FAIL enable light: $out"; return 1; }
  l=$(/system/bin/cmd deviceidle enabled light 2>&1)
  d=$(/system/bin/cmd deviceidle enabled deep 2>&1)
  [ "$l" = "1" ] && [ "$d" = "0" ] && { note "VERIFIED light=1 deep=0"; return 0; }
  note "FAIL unexpected light=$l deep=$d"
  return 1
}
apply || exit 1
/system/bin/sleep 20
l=$(/system/bin/cmd deviceidle enabled light 2>&1)
d=$(/system/bin/cmd deviceidle enabled deep 2>&1)
if [ "$l" != "1" ] || [ "$d" != "0" ]; then
  note "LATE CHANGE light=$l deep=$d; retrying once"
  apply || exit 1
else
  note "POST-BOOT CONFIRMED light=1 deep=0"
fi
exit 0
