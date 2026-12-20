#!/system/bin/sh
# run as root: sh /data/local/tmp/install.sh
mkdir -p /data/adb/crownvol /data/adb/service.d
pkill -f service.d/crownvol.sh
pkill -x crownvol
sleep 1
cp /data/local/tmp/crownvol /data/adb/crownvol/crownvol || exit 1
chmod 755 /data/adb/crownvol/crownvol
tr -d '\r' < /data/local/tmp/crownvol.sh > /data/adb/service.d/crownvol.sh
chmod 755 /data/adb/service.d/crownvol.sh
nohup sh /data/adb/service.d/crownvol.sh >/dev/null 2>&1 &
echo installed
