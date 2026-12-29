package io.github.donnyyu.cleandash;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Only visible grid cells need icons. Recycled cells discard results from their previous bindings. */
final class AppAdapter extends BaseAdapter {
    private final Activity activity;
    private final List<AppList.App> apps;
    private final int iconSize;
    // Up to 7 columns and 6 rows at 1280×720 mdpi. Cancel obsolete jobs as cells are recycled.
    private final ThreadPoolExecutor icons = new ThreadPoolExecutor(1, 1, 2, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(48), new ThreadPoolExecutor.DiscardOldestPolicy());

    AppAdapter(Activity activity, List<AppList.App> apps) {
        this.activity = activity;
        this.apps = apps;
        iconSize = activity.getResources().getDimensionPixelSize(R.dimen.app_icon);
        icons.allowCoreThreadTimeOut(true);
    }

    void close() {
        icons.shutdownNow();
    }

    @Override
    public int getCount() {
        return apps.size();
    }

    @Override
    public AppList.App getItem(int position) {
        return apps.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        if (view == null) view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
        TextView cell = (TextView) view;
        AppList.App app = apps.get(position);
        IconLoad previous = (IconLoad) cell.getTag();
        if (previous != null) {
            if (previous.app == app) return cell;
            icons.remove(previous);
        }
        IconLoad load = new IconLoad(cell, app);
        cell.setText(app.label);
        cell.setTag(load);
        load.bind(new ColorDrawable()); // Reserve the icon's space while its APK is being read.
        icons.execute(load);
        return cell;
    }

    private final class IconLoad implements Runnable {
        final TextView cell;
        final AppList.App app;

        IconLoad(TextView cell, AppList.App app) {
            this.cell = cell;
            this.app = app;
        }

        void bind(Drawable drawable) {
            drawable.setBounds(0, 0, iconSize, iconSize);
            cell.setCompoundDrawables(null, drawable, null, null);
        }

        @Override
        public void run() {
            try {
                Drawable icon = activity.getPackageManager().getActivityIcon(app.component);
                activity.runOnUiThread(() -> {
                    if (!icons.isShutdown() && cell.getTag() == this) bind(icon);
                });
            } catch (PackageManager.NameNotFoundException | SecurityException ignored) {
                // Removed or disabled while the drawer was open.
            }
        }
    }
}
