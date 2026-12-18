package com.appllp5.quickcenterslot6;

import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Replaces the fixed "all apps" (9-dot) button in the last Quick Apps slot of the
 * left panel (QuickCenter) with a chosen app. Default: Emby (com.mb.android/.MainActivity).
 * Override with: settings put global appllp5_quickcenter_slot6 pkg/cls  ("off" restores stock).
 */
public class Hook implements IXposedHookLoadPackage {
    private static final String TAG = "APPLLP5-QCSlot6";
    private static final String DEFAULT = "com.mb.android/com.mb.android.MainActivity";
    private static final String KEY = "appllp5_quickcenter_slot6";
    private static final Integer TAG_ALL_APPS = 3;
    private static Bitmap cachedIcon;
    private static String cachedFor;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.launcher3".equals(lpparam.packageName)) return;
        try {
            Class<?> vh = XposedHelpers.findClass(
                    "com.android.launcher3.feature.quickcenter.widget.IconViewHolder", lpparam.classLoader);
            XposedBridge.hookAllMethods(vh, "bind", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        apply(param.thisObject);
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": " + t);
                    }
                }
            });
            XposedBridge.log(TAG + ": hooked IconViewHolder.bind");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook failed " + t);
        }
    }

    private static void apply(Object holder) {
        Object row = XposedHelpers.callMethod(holder, "getQuickCenterItemView");
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        Context ctx = group.getContext();
        String target = Settings.Global.getString(ctx.getContentResolver(), KEY);
        if (target == null || target.isEmpty()) target = DEFAULT;
        if ("off".equals(target)) return;
        final ComponentName cn = ComponentName.unflattenFromString(target);
        if (cn == null) return;

        ImageView slot = null;
        int size = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (!(c instanceof ImageView)) continue;
            Object t = c.getTag();
            if (TAG_ALL_APPS.equals(t) || (t instanceof String && ((String) t).startsWith(TAG))) slot = (ImageView) c;
            Drawable d = ((ImageView) c).getDrawable();
            if (d instanceof BitmapDrawable && ((BitmapDrawable) d).getBitmap() != null)
                size = Math.max(size, ((BitmapDrawable) d).getBitmap().getWidth());
        }
        if (slot == null) return;
        if (size <= 0) size = Math.max(slot.getWidth(), 96);

        Bitmap icon = iconFor(ctx, cn, size);
        if (icon == null) return; // app missing: leave stock button
        slot.setImageBitmap(icon);
        slot.setTag(TAG + ":" + target);
        slot.setContentDescription(cn.getPackageName());
        slot.setOnClickListener(v -> {
            try {
                Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(cn).setFlags(270532608);
                ActivityOptions o = ActivityOptions.makeScaleUpAnimation(v, 0, 0, v.getWidth(), v.getHeight());
                v.getContext().startActivity(i, o.toBundle());
            } catch (Throwable t) {
                XposedBridge.log(TAG + ": launch failed " + t);
            }
        });
    }

    private static Bitmap iconFor(Context ctx, ComponentName cn, int size) {
        String key = cn.flattenToString() + "@" + size;
        if (key.equals(cachedFor) && cachedIcon != null) return cachedIcon;
        Drawable d;
        try {
            d = ctx.getPackageManager().getActivityIcon(cn);
        } catch (Throwable t) {
            return null;
        }
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Path circle = new Path();
        circle.addCircle(size / 2f, size / 2f, size / 2f, Path.Direction.CW);
        c.clipPath(circle);
        d.setBounds(0, 0, size, size);
        d.draw(c);
        cachedIcon = b;
        cachedFor = key;
        return b;
    }
}
