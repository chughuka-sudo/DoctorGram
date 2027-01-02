package org.telegram.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.PopupWindow;

import org.telegram.messenger.LiteMode;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.Theme;

/** Shared DoctorGram preferences and motion policy. Sample at gesture start, never per frame. */
public final class DoctorGramMotion {
    private static final String SHORTCUTS = "doctorgram_quick_actions";
    private static final String EFFECTS = "doctorgram_motion";

    private DoctorGramMotion() {}

    // The chat scroll listener consults this flag frequently. Only the settings
    // screen writes these preferences, and all access is on the UI thread.
    private static class Preferences {
        static boolean shortcuts = DoctorGramAppearance.settings().getBoolean(SHORTCUTS, true);
        static boolean effects = DoctorGramAppearance.settings().getBoolean(EFFECTS, true);
    }

    public static boolean shortcutsEnabled() {
        return Preferences.shortcuts;
    }

    public static void setShortcutsEnabled(boolean enabled) {
        DoctorGramAppearance.settings().edit().putBoolean(SHORTCUTS, enabled).apply();
        Preferences.shortcuts = enabled;
    }

    public static boolean effectsEnabled() {
        return Preferences.effects;
    }

    public static void setEffectsEnabled(boolean enabled) {
        DoctorGramAppearance.settings().edit().putBoolean(EFFECTS, enabled).apply();
        Preferences.effects = enabled;
    }

    public static boolean canAnimate(Context context) {
        if (context == null || !effectsEnabled() || !SharedConfig.animationsEnabled()
                || SharedConfig.getDevicePerformanceClass() == SharedConfig.PERFORMANCE_CLASS_LOW
                || LiteMode.isPowerSaverApplied()) {
            return false;
        }
        PowerManager power = context.getSystemService(PowerManager.class);
        if (power != null && power.isPowerSaveMode()) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return ValueAnimator.areAnimatorsEnabled();
        return Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0;
    }

    public static final class Action {
        final int icon;
        final CharSequence label;
        final Runnable callback;

        public Action(int icon, CharSequence label, Runnable callback) {
            this.icon = icon;
            this.label = label;
            this.callback = callback;
        }
    }

    static final class Menu {
        private PopupWindow window;

        boolean show(View anchor, Action... actions) {
            if (window != null || !shortcutsEnabled() || actions.length == 0 || !anchor.isShown()
                    || !anchor.isAttachedToWindow() || !anchor.hasWindowFocus()) return false;
            window = DoctorGramActionPanel.open(anchor, Theme.getColor(Theme.key_dialogBackground),
                    Theme.getColor(Theme.key_dialogTextBlack), canAnimate(anchor.getContext()), actions);
            window.setOnDismissListener(() -> window = null);
            return true;
        }

        void dismiss() {
            if (window != null) window.dismiss();
        }
    }
}
