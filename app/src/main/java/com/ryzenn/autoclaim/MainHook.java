package com.ryzenn.autoclaim;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TARGET_PKG = "com.anichin.donghub";
    private static final String KEYWORD = "klaim";
    private static final long COOLDOWN_MS = 2000L;

    private volatile long lastClickTime = 0L;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }

        XposedBridge.log("DonghiveAutoClaim: hooked " + TARGET_PKG);

        try {
            XposedHelpers.findAndHookMethod(
                TextView.class,
                "setText",
                CharSequence.class,
                TextView.BufferType.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object arg0 = param.args != null && param.args.length > 0 ? param.args[0] : null;
                            if (!(arg0 instanceof CharSequence)) {
                                return;
                            }

                            String value = arg0.toString().trim().toLowerCase();
                            if (value.isEmpty() || !value.contains(KEYWORD)) {
                                return;
                            }

                            if (!(param.thisObject instanceof TextView)) {
                                return;
                            }

                            final TextView tv = (TextView) param.thisObject;
                            if (!tv.isAttachedToWindow() || !tv.isShown()) {
                                return;
                            }

                            long now = SystemClock.elapsedRealtime();
                            if (now - lastClickTime < COOLDOWN_MS) {
                                return;
                            }

                            tv.post(() -> {
                                try {
                                    long current = SystemClock.elapsedRealtime();
                                    if (current - lastClickTime < COOLDOWN_MS) {
                                        return;
                                    }
                                    if (!tv.isAttachedToWindow() || !tv.isShown()) {
                                        return;
                                    }
                                    if (triggerClick(tv)) {
                                        lastClickTime = current;
                                        XposedBridge.log("DonghiveAutoClaim: clicked target for text=" + value);
                                    }
                                } catch (Throwable inner) {
                                    XposedBridge.log("DonghiveAutoClaim: post error: " + inner);
                                }
                            });
                        } catch (Throwable hookErr) {
                            XposedBridge.log("DonghiveAutoClaim: hook error: " + hookErr);
                        }
                    }
                }
            );
        } catch (Throwable t) {
            XposedBridge.log("DonghiveAutoClaim: failed to hook setText: " + t);
        }
    }

    private boolean triggerClick(View startView) {
        View current = startView;
        int depth = 0;

        while (current != null && depth < 6) {
            if (current.isClickable() && current.isEnabled() && current.performClick()) {
                return true;
            }
            ViewParent parent = current.getParent();
            current = (parent instanceof View) ? (View) parent : null;
            depth++;
        }
        return false;
    }
}
