#!/system/bin/sh
# APPLLP 5 Pro Breezy -> OEM watch face, read-only Breezy data.
MODDIR=${0%/*}
LOG="$MODDIR/bridge-status.log"
BIN="$MODDIR/breezy-read"
CMD=/system/bin/cmd
SETTINGS=/system/bin/settings
SLEEP=/system/bin/sleep

note() {
  printf '%s | %s\n' "$(/system/bin/date '+%Y-%m-%dT%H:%M:%S%z' 2>/dev/null)" "$*" >> "$LOG"
}

note "Breezy bridge start"
DEVICE=$(/system/bin/getprop ro.product.device)
BUILD=$(/system/bin/getprop ro.build.display.id)
OS=$(/system/bin/getprop ro.build.version.release)
SLOT=$(/system/bin/getprop ro.boot.slot_suffix)
if [ "$DEVICE" != "YZL_C30_GD13_OLED_JL" ] || [ "$BUILD" != "LOKMAT_APPLLP_5_PRO_EN_20261017" ] || [ "$OS" != "15" ] || [ "$SLOT" != "_a" ]; then
  note "ABORT identity mismatch: $DEVICE / $BUILD / $OS / $SLOT"
  exit 1
fi

i=0
while [ "$i" -lt 90 ] && [ "$(/system/bin/getprop sys.boot_completed)" != "1" ]; do
  "$SLEEP" 2
  i=$((i+1))
done
if [ "$(/system/bin/getprop sys.boot_completed)" != "1" ]; then
  note "ABORT Android boot did not complete"
  exit 1
fi
"$SLEEP" 12
chmod 0755 "$BIN" || { note "ABORT cannot chmod helper"; exit 1; }

is_int() {
  case "$1" in
    ''|'-'|*[!0-9-]*) return 1 ;;
  esac
  # Reject double minus and minus not at beginning.
  case "$1" in
    -*) case "${1#-}" in ''|*[!0-9]*) return 1;; esac ;;
    *) case "$1" in *-*) return 1;; esac ;;
  esac
  return 0
}

refresh() {
  if [ ! -f /data/user/0/org.breezyweather/databases/breezyweather.db ]; then
    note "SKIP Breezy database absent"
    return
  fi
  data=$("$BIN" 2>&1) || { note "SKIP Breezy read failed: $data"; return; }
  deci=$(printf '%s\n' "$data" | /system/bin/sed -n 's/^temp_deci_c=//p' | /system/bin/head -n 1)
  age=$(printf '%s\n' "$data" | /system/bin/sed -n 's/^age_seconds=//p' | /system/bin/head -n 1)
  code=$(printf '%s\n' "$data" | /system/bin/sed -n 's/^code=//p' | /system/bin/head -n 1)
  daytime=$(printf '%s\n' "$data" | /system/bin/sed -n 's/^is_daylight=//p' | /system/bin/head -n 1)
  is_int "$deci" && is_int "$age" || { note "SKIP invalid reading temp=$deci age=$age"; return; }
  if [ "$deci" -lt -700 ] || [ "$deci" -gt 600 ] || [ "$age" -lt -60 ] || [ "$age" -gt 7200 ]; then
    note "SKIP out-of-range/stale temp=$deci age=$age"
    return
  fi
  if [ "$deci" -ge 0 ]; then
    celsius=$(((deci+5)/10))
  else
    celsius=$(((deci-5)/10))
  fi
  icon=
  case "$code" in
    clear|sunny) if [ "$daytime" = "0" ]; then icon=14; else icon=1; fi ;;
    partly_cloudy|partly-cloudy|mostly_clear|mostly-clear) if [ "$daytime" = "0" ]; then icon=15; else icon=2; fi ;;
    cloudy|overcast|mostly_cloudy|mostly-cloudy) icon=3 ;;
    fog|mist|haze) icon=4 ;;
    drizzle|rain|showers|light_rain|heavy_rain) icon=5 ;;
    thunder|thunderstorm|thunderstorms) icon=7 ;;
    snow|snowy|snowfall) icon=9 ;;
    sleet|mixed|mixed_precipitation) icon=12 ;;
  esac
  current=$("$SETTINGS" get system WeatherTemp 2>/dev/null)
  if [ "$current" != "$celsius" ]; then
    "$SETTINGS" put system WeatherTemp "$celsius" || { note "FAIL write WeatherTemp"; return; }
  fi
  if [ -n "$icon" ]; then
    oldicon=$("$SETTINGS" get system WeatherIcon 2>/dev/null)
    if [ "$oldicon" != "$icon" ]; then
      "$SETTINGS" put system WeatherIcon "$icon" || note "WARN failed WeatherIcon"
    fi
  fi
  nativeunit=$("$SETTINGS" get system step_user_metric 2>/dev/null)
  note "UPDATED Breezy temp_dC=$deci, OEM_temp_C=$celsius, condition=$code icon=${icon:-unchanged}, age_sec=$age, native_unit=$nativeunit"
}

while true; do
  refresh
  "$SLEEP" 600
done
