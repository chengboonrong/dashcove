package io.github.donnyyu.cleandash;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.Window;

enum HomeTheme {
    DAY(R.style.Theme_CleanDash_Day, R.color.subtitle_day, R.string.night, R.drawable.ic_moon),
    NIGHT(R.style.Theme_CleanDash, R.color.muted, R.string.day, R.drawable.ic_sun);

    final int style;
    final int subtitle;
    final int toggleLabel;
    final int toggleIcon;

    HomeTheme(int style, int subtitle, int toggleLabel, int toggleIcon) {
        this.style = style;
        this.subtitle = subtitle;
        this.toggleLabel = toggleLabel;
        this.toggleIcon = toggleIcon;
    }

    private static SharedPreferences prefs(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("home", Context.MODE_PRIVATE);
        // Portable 0.2.2 stored the theme as the settings row number.
        if (prefs.contains("mode")) {
            int mode = prefs.getInt("mode", 0);
            SharedPreferences.Editor edit = prefs.edit().remove("mode");
            if (!prefs.contains("theme") && (mode == 1 || mode == 2)) {
                edit.putString("theme", (mode == 1 ? DAY : NIGHT).name());
            }
            edit.apply();
        }
        return prefs;
    }

    static boolean automatic(Context context) {
        return !prefs(context).contains("theme");
    }

    static HomeTheme current(Context context) {
        String saved = prefs(context).getString("theme", null);
        if (DAY.name().equals(saved)) return DAY;
        if (NIGHT.name().equals(saved)) return NIGHT;
        return NightMode.isNight(context) ? NIGHT : DAY;
    }

    /** A null choice restores the upstream headlight / Android night mode behavior. */
    static void save(Context context, HomeTheme choice) {
        prefs(context).edit().putString("theme", choice == null ? null : choice.name()).apply();
    }

    void immersive(Activity activity) {
        // No LAYOUT_FULLSCREEN or LAYOUT_HIDE_NAVIGATION. A pinned bar keeps its own space.
        int flags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        if (this == DAY) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        activity.getWindow().getDecorView().setSystemUiVisibility(flags);
    }

    Context applyWindow(Activity activity) {
        Context themed = new ContextThemeWrapper(activity, style);
        Window window = activity.getWindow();
        // After launch each page paints its own opaque background.
        window.setBackgroundDrawable(null);
        // Some head units keep the bars visible. Use the active resource overlay after a manual switch.
        TypedValue color = new TypedValue();
        if (themed.getTheme().resolveAttribute(android.R.attr.statusBarColor, color, true)) {
            window.setStatusBarColor(color.data);
        }
        if (themed.getTheme().resolveAttribute(android.R.attr.navigationBarColor, color, true)) {
            window.setNavigationBarColor(color.data);
        }
        immersive(activity);
        return themed;
    }
}
