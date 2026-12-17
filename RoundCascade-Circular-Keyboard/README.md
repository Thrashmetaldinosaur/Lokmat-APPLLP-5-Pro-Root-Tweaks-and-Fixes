# RoundCascade keyboard — APPLLP 5 Pro

**Verified December 17, 2026** on APPLLP 5 Pro, Android 15, HeliBoard **4.2**, 480 × 480 screen. This is a HeliBoard custom layout, not a Vector or Magisk module.

![Verified 5 Pro keyboard](verified-APPLLP5.png)

The main QWERTY layout tapers inward toward the lower circular-display boundary. A separate custom **functional keys** layout pulls Shift and Delete inward and centers the bottom row (symbols, punctuation, spacebar, action). The stock layouts stay available.

## Files

- [`RoundCascade-QWERTY.json`](RoundCascade-QWERTY.json) — the custom letter rows.
- [`RoundCascade-Functional.json`](RoundCascade-Functional.json) — round-screen functional and bottom row.

## Install via HeliBoard (no root needed)

1. Install or open HeliBoard 4.2 on the **APPLLP 5 Pro**. Save your existing preferences or take screenshots of your layout choices first.
2. Transfer both JSON files to the watch's **Downloads** folder with `adb push`, or download them onto the watch.
3. Go to **HeliBoard Settings → Languages & Layouts → English (US) → Layout → Add custom layout → Load file**. Browse to `RoundCascade-QWERTY.json` using File Manager Plus and save. Select the new English custom layout.
4. Go to **HeliBoard Settings → Secondary layouts → Functional keys → Load file**. Select `RoundCascade-Functional.json`, save it, and choose the imported **RoundCascade** functional layout.
5. Restart HeliBoard if necessary. Open any text field and test the lower corners, Shift, Delete, spacebar, and symbols toggle.

## Revert

In **English (US) → Layout**, select **QWERTY**; in **Secondary layouts → Functional keys**, select the standard **Functional keys** option. You can keep the custom JSON layouts installed for later testing.

## Tests and limitations

- On-device keyboard screenshot captured at **480 × 480**.
- Touch test produced `zf b`; Delete removed the final `b` as expected.
- Numeric, symbol, emoji, and alternate language layouts have **not** received dedicated circular-fit modifications.
- Similar source files were tested separately on the 7 Pro; do not assume changes are interchangeable without a fresh screen check.

Related: [Set File Manager Plus as the preferred file opener](../File-Manager-Plus-Default-Picker/README.md).
