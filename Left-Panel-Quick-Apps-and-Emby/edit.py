import sqlite3, os, sys
p = sys.argv[1] if len(sys.argv) > 1 else 'launcher3-database'
c = sqlite3.connect(p)
print('before apps', c.execute('select * from quick_app_table').fetchall())
apps = [
    ('com.android.chrome', 'com.google.android.apps.chrome.Main'),
    ('com.tmobile.tuesdays', 'com.telekom.tworld.dashboard.LauncherActivity'),
    ('com.gemo.status', 'com.example.status.MainActivity'),
    ('com.alphainventor.filemanager', 'com.alphainventor.filemanager.activity.MainActivity'),
]
c.execute('delete from quick_app_table')
for i, (pk, cl) in enumerate(apps):
    c.execute('insert into quick_app_table(package_name,class_name,quick_type,sort_order) values (?,?,0,?)', (pk, cl, i))
c.execute('update quick_center_appwidgets_table set is_visible = case when card_type = 1 then 1 else 0 end')
c.commit()
c.execute('pragma wal_checkpoint(TRUNCATE)')
c.execute('pragma journal_mode=DELETE')
print('after apps', c.execute('select * from quick_app_table').fetchall())
print('cards', c.execute('select * from quick_center_appwidgets_table').fetchall())
print(c.execute('pragma integrity_check').fetchone())
c.close()
print(os.listdir(os.path.dirname(p)))
