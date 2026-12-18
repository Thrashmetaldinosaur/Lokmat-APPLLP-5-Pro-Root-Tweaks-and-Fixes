"""Rewrite the OEM launcher's saved swipe-down panel order (qs_tile_list in spUtils.xml).
Usage: python reorder_qs.py in.xml out.xml
Visible tiles are placed in ORDER (top of panel first); every other tile is kept, hidden, in its old order.
The in-memory Wireless ADB tile is added first and the Tilt tile after the last visible tile by their modules."""
import html, json, re, sys

ORDER = ['airplane_mode', 'do_not_disturb', 'brightness_slider', 'gps',
         'mobile_data', 'flashlight', 'wifi', 'app_screen_type', 'bluetooth']

src, dst = sys.argv[1], sys.argv[2]
xml = open(src, encoding='utf-8').read()
m = re.search(r'(<string name="qs_tile_list">)(.*?)(</string>)', xml, re.S)
tiles = json.loads(html.unescape(m.group(2)))
by = {t['name']: t for t in tiles}
missing = [n for n in ORDER if n not in by]
if missing:
    sys.exit('missing tiles: %s' % missing)
new = []
for n in ORDER:
    t = dict(by[n]); t['isVisible'] = True; new.append(t)
for t in tiles:
    if t['name'] not in ORDER:
        t = dict(t); t['isVisible'] = False; new.append(t)
enc = html.escape(json.dumps(new, separators=(',', ':')), quote=True).replace('&#x27;', '&apos;')
xml = xml[:m.start(2)] + enc + xml[m.end(2):]
open(dst, 'w', encoding='utf-8', newline='\n').write(xml)
print([t['name'] for t in new if t['isVisible']])
