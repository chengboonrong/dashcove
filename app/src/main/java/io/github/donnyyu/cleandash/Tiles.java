package io.github.donnyyu.cleandash;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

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

        /** CarPlay and Android Auto can be separate icons, so this card asks once instead of guessing. */
        boolean asks() {
            return view == R.id.carplay;
        }
    }

    /** What a tap does: open one app, or ask which of several to open from now on. */
    static final class Match {
        final Intent intent;
        final List<AppList.App> choices;

        private Match(Intent intent, List<AppList.App> choices) {
            this.intent = intent;
            this.choices = choices;
        }
    }

    private static final String[] NONE = {};
    /** Google's Android Auto app is the phone's half. It cannot show a phone on a head unit. */
    private static final String PHONE_SIDE = "com.google.android.projection.gearhead";

    // Topway TS10/TS18 (com.tw.*, DoFun) first, then FYT (com.syu.*) and Microntek. Topway names follow
    // cbkii's TS18 notes (github.com/cbkii/openlauncher-TW, ts18-nativeness-devkit); check them on the unit.
    static final Tile[] ALL = {
            new Tile("radio", R.string.tile_radio, R.id.radio,
                    NONE,
                    new String[]{"com.tw.radio", "com.syu.radio", "com.microntek.radio", "com.navimods.radio"},
                    Keywords.RADIO,
                    null),
            new Tile("carplay", R.string.phone_apps, R.id.carplay,
                    NONE,
                    new String[]{"com.zjinnova.zlink"},
                    Keywords.PHONE,
                    null),
            new Tile("settings", R.string.tile_settings, R.id.settings,
                    new String[]{"com.dofun.carsetting/com.dofun.carsetting.ui.MainActivity"},
                    new String[]{"com.dofun.carsetting"},
                    NONE,
                    new Intent(Settings.ACTION_SETTINGS)),
            new Tile("eq", R.string.tile_eq, R.id.eq,
                    new String[]{"com.tw.eq/com.tw.eq.EQActivity"},
                    new String[]{"com.tw.eq", "com.syu.eq"},
                    Keywords.SOUND,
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

    /** What this tile opens right now, or null when nothing on the unit fits. */
    static Match resolve(Context context, Tile tile, AppList apps) {
        PackageManager pm = context.getPackageManager();

        ComponentName pick = getPick(context, tile);
        if (component(pm, pick) != null) return open(pick);
        // If ZLink swaps the screen behind an icon, the driver's choice still stands.
        AppList.App same = apps.sameIcon(pick);
        if (same != null) return open(same.component);
        for (String flat : tile.components) {
            Intent intent = component(pm, ComponentName.unflattenFromString(flat));
            if (intent != null) return new Match(intent, null);
        }
        List<AppList.App> unsure = null;
        for (String pkg : tile.packages) {
            Intent intent = pm.getLaunchIntentForPackage(pkg);
            if (intent == null) continue;
            List<AppList.App> icons = tile.asks() ? apps.severalIn(pkg) : null;
            // Without the package this is the intent the Apps grid uses, so both return to the same running copy.
            if (icons == null) return new Match(intent.setPackage(null), null);
            // ZLink can also show HiCar, CarLife or DLNA icons. Ask only when several fit this card.
            List<AppList.App> fit = find(icons, tile);
            if (fit.size() == 1) return open(fit.get(0).component);
            if (!fit.isEmpty()) return new Match(null, fit);
            unsure = icons;
        }
        // Loading every label is expensive. Only do it when a tap needs keyword matching.
        if (tile.keywords.length != 0) {
            List<AppList.App> found = find(apps.forMatching(), tile);
            // Firmware in another language often has English names too.
            if (found.isEmpty()) found = find(apps.forDisplay(), tile);
            if (tile.asks() && found.size() > 1) return new Match(null, named(found, apps.forDisplay()));
            if (!found.isEmpty()) return open(found.get(0).component);
        }
        // ZLink under names this card does not know, and no other phone app.
        if (unsure != null) return new Match(null, unsure);
        // Not checked for export: with several handlers this resolves to Android's own chooser.
        if (tile.fallback != null && pm.resolveActivity(tile.fallback, 0) != null) {
            return new Match(new Intent(tile.fallback), null);
        }
        return null;
    }

    /** The intent a launcher icon sends. Any other makes Android start a second copy of a running app. */
    private static Match open(ComponentName component) {
        return new Match(Intent.makeMainActivity(component), null);
    }

    private static List<AppList.App> find(List<AppList.App> apps, Tile tile) {
        return Keywords.find(apps, app -> PHONE_SIDE.equals(app.component.getPackageName()) ? null : app.label,
                tile.keywords);
    }

    /** The same apps, under the names shown in the chosen language. */
    private static List<AppList.App> named(List<AppList.App> found, List<AppList.App> display) {
        List<AppList.App> result = new ArrayList<>();
        for (AppList.App shown : display) {
            for (AppList.App app : found) {
                if (app.component.equals(shown.component)) result.add(shown);
            }
        }
        return result;
    }

    private static Intent component(PackageManager pm, ComponentName component) {
        if (component == null) return null;
        Intent intent = new Intent(Intent.ACTION_MAIN).setComponent(component);
        // A vendor screen that is not exported throws SecurityException when started.
        ResolveInfo info = pm.resolveActivity(intent, 0);
        return info != null && info.activityInfo != null && info.activityInfo.exported ? intent : null;
    }
}
