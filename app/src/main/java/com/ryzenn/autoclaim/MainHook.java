package com.ryzenn.autoclaim;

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

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }

        XposedBridge.log("DonghiveAutoClaim: hooked " + TARGET_PKG);

        XposedHelpers.findAndHookMethod(
            TextView.class,
            "setText",
            CharSequence.class,
            TextView.BufferType.class,
            new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    CharSequence text = (CharSequence) param.args[0];
                    if (text == null) return;

                    String value = text.toString().toLowerCase();
                    if (value.contains(KEYWORD)) {
                        TextView tv = (TextView) param.thisObject;
                        tv.post(() -> triggerClick(tv));
                    }
                }
            }
        );
    }

    private void triggerClick(View startView) {
        View current = startView;
        int depth = 0;

        while (current != null && depth < 5) {
            if (current.isClickable() && current.performClick()) {
                return;
            }
            ViewParent parent = current.getParent();
            current = (parent instanceof View) ? (View) parent : null;
            depth++;
        }
    }
}
