package io.github.donnyyu.cleandash;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;

/** Resolve on demand, in CleanDash order: user choice, vendor screen, package, label, generic intent. */
final class Tiles {
    static final class Tile {
        final String id;
        final int label;
        final int view;
        /** Exact screens, "package/class". For vendor screens with no launcher entry (EQ, car settings). */
        final String[] components;
        final String[] packages;
        /** Words looked for in installed apps' names, e.g. "carplay" finds "ZLink CarPlay". */
        final String[] keywords;
        /** Generic Android intent tried last, or null. */
        final Intent fallback;

        Tile(String id, int label, int view, String[] components, String[] packages, String[] keywords,
             Intent fallback) {
            this.id = id;
            this.label = label;
            this.view = view;
            this.components = components;
            this.packages = packages;
            this.keywords = keywords;
            this.fallback = fallback;
        }
    }

    private static final String[] NONE = {};

    // Topway TS10/TS18 (com.tw.*, DoFun) first, then FYT (com.syu.*) and Microntek. Topway names follow
    // cbkii's TS18 notes (github.com/cbkii/openlauncher-TW, ts18-nativeness-devkit); check them on the unit.
    static final Tile[] ALL = {
            new Tile("radio", R.string.tile_radio, R.id.radio,
                    NONE,
                    new String[]{"com.tw.radio", "com.syu.radio", "com.microntek.radio", "com.navimods.radio"},
                    new String[]{"radio", "fm"},
                    null),
            new Tile("carplay", R.string.tile_carplay, R.id.carplay,
                    NONE,
                    new String[]{"com.zjinnova.zlink"},
                    new String[]{"carplay", "zlink", "autokit", "carlink", "carbit", "android auto"},
                    null),
            new Tile("settings", R.string.tile_settings, R.id.settings,
                    new String[]{"com.dofun.carsetting/com.dofun.carsetting.ui.MainActivity"},
                    new String[]{"com.dofun.carsetting"},
                    NONE,
                    new Intent(Settings.ACTION_SETTINGS)),
            new Tile("eq", R.string.tile_eq, R.id.eq,
                    new String[]{"com.tw.eq/com.tw.eq.EQActivity"},
                    new String[]{"com.tw.eq", "com.syu.eq"},
                    new String[]{"eq", "equalizer", "dsp"},
                    null),
    };

    private Tiles() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("tiles", Context.MODE_PRIVATE);
    }

    static ComponentName getPick(Context context, Tile tile) {
        SharedPreferences store = prefs(context);
        // Older Portable builds stored uppercase enum names.
        String saved = store.getString(tile.id, store.getString(tile.id.toUpperCase(java.util.Locale.ROOT), null));
        return saved == null ? null : ComponentName.unflattenFromString(saved);
    }

    static void setPick(Context context, Tile tile, ComponentName component) {
        SharedPreferences.Editor editor = prefs(context).edit();
        editor.remove(tile.id.toUpperCase(java.util.Locale.ROOT));
        if (component == null) {
            editor.remove(tile.id);
        } else {
            editor.putString(tile.id, component.flattenToString());
        }
        editor.apply();
    }

    static void clearPicks(Context context) {
        prefs(context).edit().clear().apply();
    }

    /** The intent this tile opens right now, or null when nothing on the unit fits. */
    static Intent resolve(Context context, Tile tile, AppList apps) {
        PackageManager pm = context.getPackageManager();

        Intent picked = component(pm, getPick(context, tile));
        if (picked != null) return picked;
        for (String flat : tile.components) {
            Intent intent = component(pm, ComponentName.unflattenFromString(flat));
            if (intent != null) return intent;
        }
        for (String pkg : tile.packages) {
            Intent intent = pm.getLaunchIntentForPackage(pkg);
            if (intent != null) return intent;
        }
        // Loading every label is expensive. Only do it when a tap needs keyword matching.
        if (tile.keywords.length != 0) {
            for (AppList.App app : apps.forMatching()) {
                if (Keywords.matches(app.label, tile.keywords)) {
                    return Intent.makeMainActivity(app.component);
                }
            }
        }
        // Not checked for export: with several handlers this resolves to Android's own chooser.
        if (tile.fallback != null && pm.resolveActivity(tile.fallback, 0) != null) {
            return new Intent(tile.fallback);
        }
        return null;
    }

    private static Intent component(PackageManager pm, ComponentName component) {
        if (component == null) return null;
        Intent intent = new Intent(Intent.ACTION_MAIN).setComponent(component);
        // A vendor screen that is not exported throws SecurityException when started.
        ResolveInfo info = pm.resolveActivity(intent, 0);
        return info != null && info.activityInfo != null && info.activityInfo.exported ? intent : null;
    }
}
