#!/system/bin/sh
# APPLLP 5 Pro: crown turns change volume instead of scrolling.
# Disable: touch /data/adb/crownvol/disable, then reboot (or pkill crownvol).
# Swap direction: touch /data/adb/crownvol/invert, then pkill crownvol (it restarts).
D=/data/adb/crownvol
until [ "$(getprop sys.boot_completed)" = "1" ]; do sleep 2; done
sleep 5
while [ ! -f $D/disable ]; do
  if [ -f $D/invert ]; then $D/crownvol -i >> $D/log 2>&1; else $D/crownvol >> $D/log 2>&1; fi
  sleep 3
done
