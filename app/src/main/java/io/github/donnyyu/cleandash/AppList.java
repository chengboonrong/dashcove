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

    private AppList(Context context) {
        this.context = context;
    }

    /** Keep the firmware's original labels for keyword matching, even on an English head unit. */
    List<App> forMatching() {
        return load(null);
    }

    List<App> forDisplay() {
        Configuration language = new Configuration();
        Locale locale = context.getResources().getConfiguration().getLocales().get(0);
        language.setLocale("zh".equals(locale.getLanguage()) ? Locale.SIMPLIFIED_CHINESE : Locale.ENGLISH);
        return load(language);
    }

    private List<App> load(Configuration language) {
        PackageManager pm = context.getPackageManager();
        if (entries == null) {
            Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            entries = pm.queryIntentActivities(main, 0);
        }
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
