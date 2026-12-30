package io.github.chengboonrong.dashcove;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import java.util.Locale;

/** Activity-scoped locale, independent of firmware settings and other packages. */
public final class Language {
    private static final String[] TAGS = {"", "en", "zh-CN"};
    private static SharedPreferences preferences(Context app) {
        return app.getSharedPreferences("language", Context.MODE_PRIVATE);
    }

    public static Context wrap(Context base) {
        String tag = preferences(base).getString("tag", "");
        if (tag.isEmpty()) return base;
        Configuration override = new Configuration();
        override.setLocale(Locale.forLanguageTag(tag));
        return base.createConfigurationContext(override);
    }

    public static AlertDialog.Builder picker(Activity owner, Context themed, int title, int system) {
        SharedPreferences prefs = preferences(owner);
        String tag = prefs.getString("tag", "");
        int current = java.util.Arrays.asList(TAGS).indexOf(tag);
        String[] choices = {owner.getString(system), "English", "简体中文"};
        return new AlertDialog.Builder(themed).setTitle(title)
                .setSingleChoiceItems(choices, current, (dialog, which) -> {
                    dialog.dismiss();
                    if (which == current) return;
                    prefs.edit().putString("tag", TAGS[which]).apply();
                    owner.recreate();
                }).setNegativeButton(android.R.string.cancel, null);
    }

    private Language() {}
}
