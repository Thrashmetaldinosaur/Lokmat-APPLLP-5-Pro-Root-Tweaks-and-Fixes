# Lokmat APPLLP 5 Pro Root, Tweaks and Fixes

Tested on Android 15, build LOKMAT_APPLLP_5_PRO_EN_20261017, device YZL_C30_GD13_OLED_JL, slot A. Do not flash files intended for the 7 Pro.

## Verified watchface fixes
- DigitalPureBlackBreezy custom clockskin.
- Read-only Breezy Weather bridge (Magisk), with 600-second polling and stale-data protection.
- Launcher-scoped Fahrenheit conversion using Vector; native Fahrenheit setting remains unchanged.
- Post-reboot test displayed 36 F. Repeated polling cycles have not yet been independently verified.

See [installation and rollback](watchface/INSTALL.md). Obtain Vector v2.2 from its upstream project.

## Other device status
Magisk root, OEM debloat and persistent Light Doze were completed in the project; Deep Doze is intentionally disabled. Google Services Framework registration has been submitted. See [root guide](root/README.md), [debloat](debloat/README.md), and [Light Doze module](light-doze/README.md).

No confidential OEM firmware or device-specific backups are included.

