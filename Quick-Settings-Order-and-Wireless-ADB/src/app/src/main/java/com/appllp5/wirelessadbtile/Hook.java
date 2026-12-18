package com.appllp5.wirelessadbtile;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import java.util.List;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Adds a "Wireless ADB" tile at the top of the OEM launcher's swipe-down panel
 * (StatusPanelContentView / StatusPanelAdapter). Tapping it opens Android's
 * native Wireless Debugging screen. It never toggles ADB itself.
 * Scope: com.android.launcher3 only. The tile is in-memory; saved OEM tile prefs are untouched.
 */
public final class Hook implements IXposedHookLoadPackage {
    private static final String TAG = "APPLLP5_WADB_TILE";
    private static final String NAME = "appllp_wireless_adb";
    private Class<?> tileClass;

    private static String name(Object o) {
        if (o == null) return "";
        try { return (String) XposedHelpers.callMethod(o, "getName"); } catch (Throwable t) { return ""; }
    }

    @SuppressWarnings("unchecked")
    private void ensureTile(Object panel) {
        try {
            List<Object> items = (List<Object>) XposedHelpers.getObjectField(panel, "items");
            if (items == null) return;
            for (Object it : items) if (NAME.equals(name(it))) return;
            items.add(0, XposedHelpers.newInstance(tileClass, NAME, false, true));
            Log.i(TAG, "tile inserted first; count=" + items.size());
        } catch (Throwable t) { Log.e(TAG, "ensureTile failed", t); }
    }

    private static void openWirelessDebugging(Object panel) {
        Bundle extras = new Bundle();
        extras.putString(":settings:show_fragment", "com.android.settings.development.WirelessDebuggingFragment");
        try {
            XposedHelpers.callMethod(panel, "startActivity",
                new ComponentName("com.android.settings", "com.android.settings.SubSettings"), extras);
            Log.i(TAG, "opened Wireless Debugging via panel launcher");
            return;
        } catch (Throwable direct) {
            Log.w(TAG, "panel startActivity unavailable: " + direct);
        }
        try {
            Context ctx = (Context) XposedHelpers.callMethod(panel, "getContext");
            try {
                Object drawer = XposedHelpers.callMethod(panel, "getGlobalWindowController");
                XposedHelpers.callMethod(drawer, "autoCloseDrawer", 267L, true);
            } catch (Throwable ignored) { }
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.setComponent(new ComponentName("com.android.settings", "com.android.settings.SubSettings"));
            i.putExtra(":settings:show_fragment", "com.android.settings.development.WirelessDebuggingFragment");
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                ctx.startActivity(i);
                Log.i(TAG, "opened Wireless Debugging via context");
            } catch (Throwable t) {
                Intent dev = new Intent("android.settings.APPLICATION_DEVELOPMENT_SETTINGS");
                dev.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(dev);
                Log.i(TAG, "fallback: opened Developer options (" + t + ")");
            }
        } catch (Throwable t) { Log.e(TAG, "open failed", t); }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!"com.android.launcher3".equals(p.packageName) || !p.packageName.equals(p.processName)) return;
        try {
            tileClass = XposedHelpers.findClass("com.android.launcher3.core.model.QsTile", p.classLoader);
            final Class<?> drawables = XposedHelpers.findClass("com.android.launcher3.R$drawable", p.classLoader);
            Class<?> panel = XposedHelpers.findClass("com.android.launcher3.feature.statusbar.StatusPanelContentView", p.classLoader);
            Class<?> adapter = XposedHelpers.findClass("com.android.launcher3.feature.statusbar.StatusPanelAdapter", p.classLoader);
            XposedBridge.hookAllMethods(panel, "checkExtraQsTile", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam h) { ensureTile(h.thisObject); }
            });
            XposedBridge.hookAllMethods(panel, "refreshQsTileData", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam h) { ensureTile(h.thisObject); }
            });
            XC_MethodHook click = new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam h) {
                    if (h.args.length < 1 || !NAME.equals(name(h.args[0]))) return;
                    openWirelessDebugging(h.thisObject);
                    h.setResult(null);
                }
            };
            XposedBridge.hookAllMethods(panel, "handleQsTileClick", click);
            XposedBridge.hookAllMethods(panel, "onQsTileClick", click);
            XposedBridge.hookAllMethods(adapter, "getQsTileNameText", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam h) {
                    if (h.args.length > 0 && NAME.equals(name(h.args[0]))) h.setResult("Wireless ADB");
                }
            });
            XposedBridge.hookAllMethods(adapter, "getQsTileIcon", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam h) {
                    if (h.args.length > 0 && NAME.equals(name(h.args[0]))) {
                        try { h.setResult(XposedHelpers.getStaticIntField(drawables, "ic_setting")); }
                        catch (Throwable t) { h.setResult(android.R.drawable.ic_menu_manage); }
                    }
                }
            });
            XposedBridge.hookAllMethods(adapter, "getQsTileBackground", new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam h) {
                    if (h.args.length > 0 && NAME.equals(name(h.args[0]))) {
                        try {
                            Object alias = XposedHelpers.newInstance(tileClass, "settings", false, true);
                            h.setResult(XposedHelpers.callMethod(h.thisObject, "getQsTileBackground", alias));
                        } catch (Throwable t) { Log.e(TAG, "background failed", t); }
                    }
                }
            });
            XposedBridge.log(TAG + ": hooks installed");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": install FAILED " + t);
        }
    }
}
