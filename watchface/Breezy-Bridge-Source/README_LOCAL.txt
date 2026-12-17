APPLLP 5 Pro â€” Breezy Weather to OEM face, local only
Device guard: YZL_C30_GD13_OLED_JL, LOKMAT_APPLLP_5_PRO_EN_20261017, Android 15, slot A.
Breezy Weather v6.2.2 stores current temp in 0.1C units in its SQLite DB. This module reads the DB read-only, updates Settings.System.WeatherTemp (whole degrees C) and WeatherIcon, and sleeps 600 seconds between checks. Stale data (>2h) or missing data is skipped.
Separately installed Vector Xposed hook com.appllp5.watchfacefahrenheit, launcher-only scope, intercepts the OEM face's float temperature and converts it C->F *in memory*, fakes the metric flag only within launcher. Native Android step_user_metric=0 (Fahrenheit) is preserved.
The DigitalPureBlackBreezy face is a variant of the original 7 Pro face with a Fahrenheit glyph. Original DigitalPureBlack is preserved.
Do not publish confidential OEM firmware.
Rollback: select original face; remove this Magisk module; disable the APPLLP5 Fahrenheit Vector module and optionally remove Vector if not used by other modules. No factory reset needed.
