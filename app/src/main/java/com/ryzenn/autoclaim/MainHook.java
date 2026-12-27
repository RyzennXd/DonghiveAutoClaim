package com.ryzenn.autoclaim;
import android.app.Notification;
import android.os.Bundle;
import android.widget.TextView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
public class MainHook implements IXposedHookLoadPackage {
  private static final String TARGET_PKG = "com.anichin.donghub";
  private static final String TAG = "DonghiveLog";
  @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
    if (!TARGET_PKG.equals(lpparam.packageName)) return;
    XposedBridge.log(TAG + ": hooked " + TARGET_PKG);
    try {
      XposedHelpers.findAndHookMethod(TextView.class, "setText", CharSequence.class, TextView.BufferType.class, new XC_MethodHook() {
        @Override protected void afterHookedMethod(MethodHookParam param) {
          try {
            Object a = (param.args != null && param.args.length > 0) ? param.args[0] : null;
            if (!(a instanceof CharSequence)) return;
            String t = a.toString().trim();
            if (!t.isEmpty() && t.length() <= 120) XposedBridge.log(TAG + " [UI]: " + t.replace('\n', ' '));
          } catch (Throwable ignored) {}
        }
      });
    } catch (Throwable t) { XposedBridge.log(TAG + ": setText err: " + t); }
    try {
      XposedHelpers.findAndHookMethod(Notification.Builder.class, "build", new XC_MethodHook() {
        @Override protected void afterHookedMethod(MethodHookParam param) {
          try {
            Notification n = (Notification) param.getResult();
            if (n == null || n.extras == null) return;
            Bundle b = n.extras;
            XposedBridge.log(TAG + " [NOTIF]: title=" + b.getCharSequence(Notification.EXTRA_TITLE) + " | text=" + b.getCharSequence(Notification.EXTRA_TEXT));
          } catch (Throwable ignored) {}
        }
      });
    } catch (Throwable t) { XposedBridge.log(TAG + ": notif err: " + t); }
  }
}
