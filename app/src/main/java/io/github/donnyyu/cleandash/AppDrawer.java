package io.github.donnyyu.cleandash;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcelable;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** Reuse the Home window. Only the active page is attached and only the open grid holds icons. */
final class AppDrawer {
    private final Activity owner;
    private final Runnable dismiss;
    private final View home;
    private final GridView grid;
    private final TextView loading;
    private final AppList.Query query = new AppList.Query();
    private AppAdapter adapter;
    private Parcelable pendingScroll;

    AppDrawer(Activity owner, Context theme, Runnable dismiss, Runnable options, Parcelable scroll) {
        this.owner = owner;
        pendingScroll = scroll;
        this.dismiss = dismiss;
        ViewGroup content = owner.findViewById(android.R.id.content);
        home = content.getChildAt(0);
        View page = LayoutInflater.from(theme).inflate(R.layout.app_drawer, content, false);
        grid = page.findViewById(R.id.grid);
        loading = page.findViewById(R.id.loading);
        page.findViewById(R.id.options).setOnClickListener(v -> options.run());
        page.findViewById(R.id.close).setOnClickListener(v -> dismiss.run());
        grid.setOnItemClickListener((parent, view, position, id) -> open(adapter.getItem(position)));
        grid.setOnItemLongClickListener((parent, view, position, id) -> {
            showInfo(adapter.getItem(position));
            return true;
        });
        owner.setContentView(page);
    }

    void start() {
        loading.setText(R.string.loading);
        loading.setVisibility(View.VISIBLE);
        query.start(owner, list -> {
            List<AppList.App> apps = list.forDisplay();
            return () -> {
                if (apps.isEmpty()) {
                    loading.setText(R.string.no_apps);
                    return;
                }
                loading.setVisibility(View.GONE);
                adapter = new AppAdapter(owner, apps);
                grid.setAdapter(adapter);
                if (pendingScroll != null) {
                    grid.onRestoreInstanceState(pendingScroll);
                    pendingScroll = null;
                }
            };
        });
    }

    Parcelable scrollState() {
        return adapter == null ? pendingScroll : grid.onSaveInstanceState();
    }

    void stop() {
        pendingScroll = scrollState();
        query.cancel();
        grid.setAdapter(null);
        if (adapter != null) adapter.close();
        adapter = null;
    }

    void close() {
        stop();
        owner.setContentView(home);
    }

    private void open(AppList.App app) {
        try {
            owner.startActivity(Intent.makeMainActivity(app.component)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            dismiss.run();
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(owner, owner.getString(R.string.cannot_open, app.label), Toast.LENGTH_SHORT).show();
        }
    }

    private void showInfo(AppList.App app) {
        try {
            owner.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", app.component.getPackageName(), null)));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Some firmware has no App info screen.
        }
    }
}
