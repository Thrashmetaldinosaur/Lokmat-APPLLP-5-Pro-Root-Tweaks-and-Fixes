param([Parameter(Mandatory=$true)][string]$Serial,[string]$Adb='adb',[switch]$Restore)
$ErrorActionPreference='Stop'
function Check { if($LASTEXITCODE -ne 0){throw 'ADB command failed'} }
$product=(& $Adb -s $Serial shell getprop ro.product.device).Trim(); Check
$build=(& $Adb -s $Serial shell getprop ro.build.version.incremental).Trim(); Check
if($product -ne 'YZL_C30_GD13_OLED_JL' -or $build -ne 'mp1V13742'){throw 'Device/build mismatch'}
$state=Join-Path $PSScriptRoot 'disabled-by-this-device.txt'
if($Restore){if(!(Test-Path $state)){throw 'No local rollback record'}; foreach($pkg in Get-Content $state){if($pkg -notin (Get-Content (Join-Path $PSScriptRoot 'packages.txt'))){throw 'Unexpected package'}; & $Adb -s $Serial shell pm enable --user 0 $pkg; Check}; Remove-Item $state; exit}
$before=@(& $Adb -s $Serial shell pm list packages -d); Check
foreach($pkg in Get-Content (Join-Path $PSScriptRoot 'packages.txt')){if("package:$pkg" -in $before){continue}; $out=& $Adb -s $Serial shell pm disable-user --user 0 $pkg; Check; if(($out -join ' ') -notmatch 'new state: disabled-user'){throw "Unexpected result: $out"}; Add-Content $state $pkg; $out}
