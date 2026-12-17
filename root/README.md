# Root guide
Verified: APPLLP 5 Pro, YZL_C30_GD13_OLED_JL, MT6769V/CB, Android 15, incremental mp1V13742, display build LOKMAT_APPLLP_5_PRO_EN_20261017, slot A.
1. Back up your own firmware using upstream MTKClient before unlocking. Preserve GPT, preloader and init_boot_a; never share device-specific partitions. Unlocking wipes user data.
2. Obtain official Magisk v31.1 from https://github.com/topjohnwu/Magisk/releases/tag/v31.1 and patch your own stock init_boot_a image using Magisk on the target watch. Copy the patched image to your PC.
3. Confirm bootloader is unlocked and verify fastboot getvar product and fastboot getvar current-slot. Stop if product or slot differs. Do not use images from another watch.
4. On the verified unlocked A-slot device, run fastboot -s YOUR_SERIAL flash init_boot_a YOUR_PATCHED_IMAGE.img then fastboot -s YOUR_SERIAL reboot.
5. Complete Magisk additional setup and verify adb -s YOUR_SERIAL shell su -c id reports uid=0.
Rollback: flash your own original init_boot_a to the same verified A slot and reboot. This does not relock the bootloader or restore wiped data.
Original project used on-device Magisk patch tooling; the standard app patch workflow described here is not separately retested. No firmware images are distributed.
