#!/system/bin/sh
# Restore measured factory state (both disabled).
/system/bin/cmd deviceidle disable light >/dev/null 2>&1 || true
/system/bin/cmd deviceidle disable deep >/dev/null 2>&1 || true
exit 0
