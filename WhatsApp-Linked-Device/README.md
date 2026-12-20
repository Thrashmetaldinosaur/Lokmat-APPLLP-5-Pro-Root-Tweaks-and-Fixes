# WhatsApp on the watch as a linked device

Tested on the APPLLP 5 Pro on Dec 20, 2026 with WhatsApp 2.26.49.97 from the Play Store.

On the watch's normal screen size, WhatsApp treats the watch as a phone and only offers to register a phone number.
**Don't type your number there.** That registers the watch as your main WhatsApp device and signs out your phone.
The menu that should offer linking also can't be reached on the round screen.

WhatsApp only offers "Log in" as a linked (companion) device when it thinks it's on a tablet. Shrinking the display density temporarily
makes the 480 × 480 screen look like a tablet (about 640 dp wide), and WhatsApp then shows the QR code.

## Steps
1. Note the current density: `adb shell wm density` (it was 154 on this watch).
2. Make it tablet-sized and restart WhatsApp:
   ```
   adb shell wm density 120
   adb shell am force-stop com.whatsapp
   ```
3. Open WhatsApp on the watch, tap **Agree and continue**, then **Log in**. A QR code appears; scroll down if it's cut off.
4. On your phone: WhatsApp, then the ⋮ menu (Settings on iPhone), then **Linked devices**, then **Link a device**, and scan the watch.
5. Once the chats load, put the density back: `adb shell wm density 154` (or `adb shell wm density reset` if you never changed it).

WhatsApp stays linked after the density goes back. If it ever logs the watch out, repeat the steps.
