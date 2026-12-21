package com.appllp5.leftpaneltap;

import android.view.MotionEvent;

import java.lang.reflect.Field;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * Left panel (QuickCenter) taps never open apps with a real finger.
 *
 * QuickCenterView.getMoveDirection() only applies the touch-slop check when the screen is NOT round.
 * On the round APPLLP 5 Pro, the first ACTION_MOVE of a tap (a finger always produces one, even with
 * zero movement, because pressure/contact size changes) is treated as a horizontal swipe, so
 * onInterceptTouchEvent() steals the gesture and the icon only gets ACTION_CANCEL.
 *
 * Fix: while the finger is still inside the touch slop, do what the firmware does for square
 * screens: don't decide a direction and don't intercept. Real swipes beyond the slop are unchanged.
 */
public class Hook implements IXposedHookLoadPackage {
    private static final String TAG = "APPLLP5-LeftPanelTap";
    private static final String CLS = "com.android.launcher3.feature.quickcenter.QuickCenterView";

    private static Field fMoved, fIntercept, fLastX, fLastY, fSlop;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.launcher3".equals(lpparam.packageName)) return;
        try {
            Class<?> c = XposedHelpers.findClass(CLS, lpparam.classLoader);
            fMoved = field(c, "isMoved");
            fIntercept = field(c, "isInterceptTouchEvent");
            fLastX = field(c, "lastX");
            fLastY = field(c, "lastY");
            fSlop = field(c, "touchSlop");
            XposedBridge.hookAllMethods(c, "getMoveDirection", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        MotionEvent ev = (MotionEvent) param.args[0];
                        if (ev.getActionMasked() != MotionEvent.ACTION_MOVE) return;
                        Object v = param.thisObject;
                        if (fMoved.getBoolean(v)) return;
                        float dx = Math.abs(ev.getX() - fLastX.getFloat(v));
                        float dy = Math.abs(ev.getY() - fLastY.getFloat(v));
                        int slop = fSlop.getInt(v);
                        if (dx < slop && dy < slop) {
                            fIntercept.setBoolean(v, false);
                            param.setResult(null);
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(TAG + ": " + t);
                    }
                }
            });
            XposedBridge.log(TAG + ": hooked QuickCenterView.getMoveDirection");
        } catch (Throwable t) {
            XposedBridge.log(TAG + ": hook failed " + t);
        }
    }

    private static Field field(Class<?> c, String name) throws NoSuchFieldException {
        Field f = c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
}
