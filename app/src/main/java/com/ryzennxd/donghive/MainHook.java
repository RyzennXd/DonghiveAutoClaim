package com.ryzennxd.donghive;

import android.app.Notification;
import android.app.NotificationManager;
import android.widget.EditText;
import android.widget.TextView;

import java.util.HashSet;
import java.util.regex.Pattern;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static final Pattern KEY =
        Pattern.compile("klaim|giveaway|redeem|voucher|hadiah", Pattern.CASE_INSENSITIVE);
    private final HashSet<String> seen = new HashSet<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) {
        if (!"com.anichin.donghub".equals(lp.packageName)) return;
        try {
            XposedBridge.hookAllMethods(TextView.class, "setText", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam p) {
                    try {
                        if (p.thisObject instanceof EditText) return;
                        log("TEKS", ((TextView) p.thisObject).getText());
                    } catch (Throwable t) {
                        XposedBridge.log(t);
                    }
                }
            });
            XposedBridge.hookAllMethods(NotificationManager.class, "notify", new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam p) {
                    try {
                        for (Object a : p.args) {
                            if (!(a instanceof Notification)) continue;
                            Notification n = (Notification) a;
                            log("NOTIF-JUDUL", n.extras.getCharSequence(Notification.EXTRA_TITLE));
                            log("NOTIF-ISI", n.extras.getCharSequence(Notification.EXTRA_TEXT));
                        }
                    } catch (Throwable t) {
                        XposedBridge.log(t);
                    }
                }
            });
            XposedBridge.log("DonghiveLogger aktif");
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private synchronized void log(String tag, CharSequence s) {
        if (s == null || !KEY.matcher(s).find()) return;
        String line = tag + ": " + s;
        if (seen.size() > 500) seen.clear();
        if (seen.add(line)) XposedBridge.log("DonghiveLogger " + line);
    }
}
