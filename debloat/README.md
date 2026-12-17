# Debloat
Tested package list: 15 OEM fitness, diagnostics and utility packages. Disables rather than uninstalls. Fitness and OEM store functions will be unavailable.
Run: ` .\Debloat.ps1 -Serial YOUR_ADB_SERIAL `
Rollback: ` .\Debloat.ps1 -Serial YOUR_ADB_SERIAL -Restore `
The generalized script skips already-disabled packages and records only changes made by this run. This wrapper is newly adapted; original package list verified live.
