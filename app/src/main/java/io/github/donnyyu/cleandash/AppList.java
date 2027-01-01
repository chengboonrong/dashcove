package io.github.donnyyu.cleandash;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** One on-demand lookup. A missing tile can reuse its label search for the picker, without loading icons. */
final class AppList {
    static final class App {
        final ComponentName component;
        final String label;

        App(ComponentName component, String label) {
            this.component = component;
            this.label = label;
        }
    }

    private final Context context;
    private List<ResolveInfo> entries;
    private List<App> display;

    private AppList(Context context) {
        this.context = context;
    }

    /** Keep the firmware's original labels for keyword matching, even on an English head unit. */
    List<App> forMatching() {
        return load(entries(), null);
    }

    List<App> forDisplay() {
        if (display == null) display = load(entries(), language());
        return display;
    }

    /** A package's own launcher icons when it has several, otherwise null. */
    List<App> severalIn(String pkg) {
        List<ResolveInfo> icons = query(pkg, 0);
        List<App> apps = icons.size() > 1 ? load(icons, language()) : null;
        return apps != null && apps.size() > 1 ? apps : null;
    }

    /** The same app's icon with the name of one it has since turned off, or null. */
    App sameIcon(ComponentName off) {
        if (off == null) return null;
        String pkg = off.getPackageName();
        for (App old : load(query(pkg, PackageManager.MATCH_DISABLED_COMPONENTS), language())) {
            if (!old.component.equals(off)) continue;
            for (App app : load(query(pkg, 0), language())) {
                if (app.label.equals(old.label)) return app;
            }
        }
        return null;
    }

    /** Chinese names in the script of the chosen language, or English. */
    private Configuration language() {
        Configuration language = new Configuration();
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        language.setLocale("zh".equals(locale.getLanguage()) ? locale : Locale.ENGLISH);
        return language;
    }

    private List<ResolveInfo> entries() {
        if (entries == null) entries = query(null, 0);
        return entries;
    }

    private List<ResolveInfo> query(String pkg, int flags) {
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg);
        return context.getPackageManager().queryIntentActivities(main, flags);
    }

    private List<App> load(List<ResolveInfo> entries, Configuration language) {
        PackageManager pm = context.getPackageManager();
        List<App> apps = new ArrayList<>(entries.size());
        for (ResolveInfo info : entries) {
            if (Thread.currentThread().isInterrupted()) return apps;
            ActivityInfo activity = info.activityInfo;
            if (context.getPackageName().equals(activity.packageName) || !activity.exported) continue;
            ComponentName component = new ComponentName(activity.packageName, activity.name);
            apps.add(new App(component, label(pm, info, language)));
        }
        Collator collator = language == null ? Collator.getInstance() : Collator.getInstance(language.getLocales().get(0));
        apps.sort((a, b) -> collator.compare(a.label, b.label));
        return apps;
    }

    /** Ask an app for its own translation of the display label. Literal names and brand names stay intact. */
    private String label(PackageManager pm, ResolveInfo info, Configuration language) {
        ActivityInfo a = info.activityInfo;
        if (language != null && info.nonLocalizedLabel == null && a.nonLocalizedLabel == null) {
            int id = info.labelRes != 0 ? info.labelRes : a.labelRes;
            if (id == 0) id = a.applicationInfo.labelRes;
            if (id != 0) {
                try {
                    Resources res = Build.VERSION.SDK_INT >= 31
                            ? pm.getResourcesForApplication(a.applicationInfo, language)
                            : context.createPackageContext(a.packageName, 0)
                                    .createConfigurationContext(language).getResources();
                    return res.getString(id);
                } catch (PackageManager.NameNotFoundException | Resources.NotFoundException | SecurityException e) {
                    // The package changed during the query. Let Android supply its fallback.
                }
            }
        }
        return String.valueOf(info.loadLabel(pm));
    }

    /** At most one request per screen. A late result can never launch an app after leaving Home. */
    static final class Query {
        private Thread pending;

        void start(Activity owner, Function<AppList, Runnable> lookup) {
            if (pending != null) return;
            pending = new Thread(() -> {
                Thread worker = Thread.currentThread();
                Runnable result = lookup.apply(new AppList(owner));
                owner.runOnUiThread(() -> {
                    if (pending != worker) return;
                    pending = null;
                    if (!owner.isFinishing()) result.run();
                });
            }, "app-lookup");
            pending.start();
        }

        void cancel() {
            if (pending != null) pending.interrupt();
            pending = null;
        }
    }
}
