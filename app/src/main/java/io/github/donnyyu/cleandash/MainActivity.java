package io.github.donnyyu.cleandash;

import android.app.Activity;
import io.github.chengboonrong.dashcove.Language;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ComponentName;
import android.os.Parcelable;
import android.view.Window;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Date;
import java.util.List;
import java.util.TimeZone;

public class MainActivity extends Activity {
    interface ExpandedHome {
        void bind(HomeTheme theme, java.util.function.BiConsumer<Tiles.Tile, Boolean> open, Runnable blackout);
    }

    private ClockText clock;

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(Language.wrap(base));
    }

    private final AppList.Query query = new AppList.Query();
    private HomeTheme shown;
    private TextView time;
    private TextView date;
    private boolean resumed;
    private boolean blackout;
    private BroadcastReceiver headlightsChanged;
    private AlertDialog dialog;
    private AppDrawer drawer;

    private final BroadcastReceiver timeChanged = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateClock();
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        setTheme(HomeTheme.current(this).style);
        super.onCreate(state);
        setTitle(R.string.app_name); // The manifest label follows the system language, not the chosen one.
        clock = new ClockText(getResources().getConfiguration().getLocales().get(0));
        headlightsChanged = NightMode.register(this, this::refreshTheme);
        if (state != null && state.getBoolean("blackout")) showBlackout();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (dialog != null) dialog.dismiss();
        if (drawer != null) closeApps();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (drawer != null) drawer.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_DATE_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(timeChanged, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(timeChanged, filter);
        }
        refreshTheme();
        updateClock();
        immersive();
    }

    @Override
    protected void onPause() {
        resumed = false;
        unregisterReceiver(timeChanged);
        query.cancel();
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (dialog != null) dialog.dismiss();
        if (drawer != null) drawer.stop();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(headlightsChanged);
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("blackout", blackout);
    }

    @Override
    public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        refreshTheme();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) immersive();
    }

    private void immersive() {
        (shown == null ? HomeTheme.NIGHT : shown).immersive(this);
    }

    @Override
    public void onBackPressed() {
        if (drawer != null) closeApps();
        else if (blackout) exitBlackout();
        else if (!HomeRole.isHome(this)) super.onBackPressed();
    }

    private void updateClock() {
        Date now = new Date();
        TimeZone zone = TimeZone.getDefault();
        String minute = clock.time(now, zone);
        if (!minute.contentEquals(time.getText())) time.setText(minute);
        if (blackout) time.setContentDescription(getString(R.string.blackout_hint, minute));
        if (date != null) {
            String today = clock.date(now, zone);
            if (!today.contentEquals(date.getText())) date.setText(today);
        }
    }

    private void refreshTheme() {
        if (!resumed || blackout) return;
        HomeTheme theme = HomeTheme.current(this);
        if (theme == shown) return;
        boolean reopen = drawer != null;
        Parcelable scroll = reopen ? drawer.scrollState() : null;
        if (reopen) {
            drawer.stop();
            drawer = null;
        }
        shown = theme;
        Context context = theme.applyWindow(this);
        ViewGroup content = findViewById(android.R.id.content);
        View home = LayoutInflater.from(context).inflate(R.layout.home, content, false);
        setContentView(home);

        time = findViewById(R.id.clock);
        date = findViewById(R.id.date);
        updateClock();
        findViewById(R.id.glance).setOnLongClickListener(v -> {
            showOptions();
            return true;
        });
        TextView toggle = findViewById(R.id.toggle);
        if (!(home instanceof ExpandedHome)) {
            toggle.setText(theme.toggleLabel);
            toggle.setCompoundDrawablesWithIntrinsicBounds(0, theme.toggleIcon, 0, 0);
        }
        toggle.setContentDescription(getString(R.string.toggle_hint, getString(theme.toggleLabel)));
        toggle.setOnClickListener(v -> {
            boolean automatic = HomeTheme.automatic(this);
            chooseTheme(theme == HomeTheme.DAY ? HomeTheme.NIGHT : HomeTheme.DAY);
            if (automatic) Toast.makeText(this, R.string.manual_hint, Toast.LENGTH_SHORT).show();
        });
        toggle.setOnLongClickListener(v -> {
            showBlackout();
            return true;
        });
        findViewById(R.id.apps).setOnClickListener(v -> openApps(null));

        if (home instanceof ExpandedHome) {
            ((ExpandedHome) home).bind(theme, this::open, this::showBlackout);
        } else {
            fitTiles(theme);
        }
        for (Tiles.Tile tile : Tiles.ALL) bindTile(findViewById(tile.view), tile, this::open);
        if (reopen) openApps(scroll);
    }

    static void bindTile(View target, Tiles.Tile tile, java.util.function.BiConsumer<Tiles.Tile, Boolean> open) {
        target.setOnClickListener(v -> open.accept(tile, false));
        target.setOnLongClickListener(v -> {
            open.accept(tile, true);
            return true;
        });
    }

    private void fitTiles(HomeTheme theme) {
        TextView carplay = findViewById(R.id.carplay);
        carplay.setText(carPlayLabel(theme));
        float art = getResources().getFraction(R.fraction.illustration_width, 1, 1);
        if (art > 0) {
            // The vector backgrounds scale with the tile, independently of density and font scale.
            View.OnLayoutChangeListener fit = (view, l, t, r, b, oldL, oldT, oldR, oldB) -> {
                int side = Math.round((r - l) * art);
                int edge = (b - t) / 4;
                if (view.getPaddingEnd() == side && view.getPaddingTop() == edge) return;
                view.setPaddingRelative(view.getPaddingStart(), edge, side, edge);
                // Android 8 can discard a layout request from inside this callback before auto-sizing.
                view.post(view::requestLayout);
            };
            carplay.addOnLayoutChangeListener(fit);
            findViewById(R.id.radio).addOnLayoutChangeListener(fit);
        }
    }

    private void openApps(Parcelable scroll) {
        query.cancel();
        drawer = new AppDrawer(this, time.getContext(), this::closeApps, () -> {
            closeApps();
            showOptions();
        }, scroll);
        drawer.start();
    }

    private void closeApps() {
        drawer.close();
        drawer = null;
        refreshTheme();
    }

    private CharSequence carPlayLabel(HomeTheme theme) {
        String title = getString(R.string.tile_carplay);
        SpannableString label = new SpannableString(title + "\n" + getString(R.string.carplay_hint));
        int start = title.length() + 1;
        int flags = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
        label.setSpan(new StyleSpan(Typeface.BOLD), 0, title.length(), flags);
        label.setSpan(new RelativeSizeSpan(0.54f), start, label.length(), flags);
        label.setSpan(new ForegroundColorSpan(getColor(theme.subtitle)), start, label.length(), flags);
        return label;
    }

    private void showBlackout() {
        query.cancel();
        blackout = true;
        shown = null;
        date = null;
        HomeTheme.NIGHT.immersive(this);
        getWindow().setBackgroundDrawableResource(R.color.black);
        getWindow().setStatusBarColor(getColor(R.color.black));
        getWindow().setNavigationBarColor(getColor(R.color.black));
        // Replace the content so no tile is drawn, accessible or tappable behind the black screen.
        time = new TextView(this, null, 0, R.style.BlackoutClock);
        time.setOnClickListener(v -> exitBlackout());
        setContentView(time);
        updateClock();
    }

    private void exitBlackout() {
        blackout = false;
        refreshTheme();
    }

    private void chooseTheme(HomeTheme theme) {
        HomeTheme.save(this, theme);
        refreshTheme();
    }

    private void showOptions() {
        query.cancel();
        String[] themes = {getString(R.string.follow_lights), getString(R.string.day), getString(R.string.night),
                getString(R.string.language)};
        int selected = HomeTheme.automatic(this) ? 0 : shown == HomeTheme.DAY ? 1 : 2;
        AlertDialog.Builder options = new AlertDialog.Builder(time.getContext());
        options.setTitle(R.string.options_help);
        show(options.setSingleChoiceItems(themes, selected, (d, which) -> {
                    d.dismiss();
                    if (which == 3) {
                        show(Language.picker(this, time.getContext(), R.string.language, R.string.system_language,
                                R.string.cancel));
                        return;
                    }
                    chooseTheme(which == 0 ? null : which == 1 ? HomeTheme.DAY : HomeTheme.NIGHT);
                })
                .setNeutralButton(R.string.menu_home, (d, which) -> HomeRole.request(this))
                .setNegativeButton(R.string.menu_reset, (d, which) -> {
                    Tiles.clearPicks(this);
                    Toast.makeText(this, R.string.auto_restored, Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(R.string.close, null));
    }

    private void open(Tiles.Tile tile, boolean pick) {
        if (pick) {
            browse(tile, false);
            return;
        }
        query.start(this, apps -> {
            Tiles.Match match = Tiles.resolve(this, tile, apps);
            if (match != null && match.intent != null) return () -> launch(tile, match.intent);
            List<AppList.App> choices = match == null ? apps.forDisplay() : match.choices;
            return () -> choose(tile, choices, true, match != null);
        });
    }

    private void browse(Tiles.Tile tile, boolean launchAfterPick) {
        query.start(this, apps -> {
            List<AppList.App> choices = apps.forDisplay();
            return () -> choose(tile, choices, launchAfterPick, false);
        });
    }

    private void launch(Tiles.Tile tile, Intent intent) {
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, getString(R.string.cannot_open, getString(tile.label)), Toast.LENGTH_SHORT).show();
        }
    }

    /** A short list holds only the apps that fit, so it also offers the rest. */
    private void choose(Tiles.Tile tile, List<AppList.App> apps, boolean launchAfterPick, boolean shortList) {
        ComponentName current = Tiles.getPick(this, tile);
        String[] names = new String[apps.size()];
        int selected = -1;
        for (int i = 0; i < names.length; i++) {
            names[i] = apps.get(i).label;
            if (apps.get(i).component.equals(current)) selected = i;
        }
        AlertDialog.Builder list = new AlertDialog.Builder(time.getContext())
                .setTitle(getString(launchAfterPick ? R.string.pick_launch : R.string.choose_app,
                        getString(tile.label)))
                .setSingleChoiceItems(names, selected, (d, which) -> {
                    AppList.App app = apps.get(which);
                    d.dismiss();
                    Tiles.setPick(this, tile, app.component);
                    Toast.makeText(this, getString(R.string.bound_app, app.label), Toast.LENGTH_SHORT).show();
                    if (launchAfterPick) launch(tile, Intent.makeMainActivity(app.component));
                })
                .setNegativeButton(R.string.cancel, null);
        if (shortList) {
            list.setNeutralButton(R.string.all_apps, (d, which) -> browse(tile, launchAfterPick));
        } else if (!launchAfterPick) { // After a tap, the automatic choice has just found nothing.
            list.setNeutralButton(R.string.automatic, (d, which) -> {
                Tiles.setPick(this, tile, null);
                Toast.makeText(this, R.string.auto_restored, Toast.LENGTH_SHORT).show();
            });
        }
        show(list);
    }

    private void show(AlertDialog.Builder builder) {
        if (dialog != null) dialog.dismiss(); // A quick second tap must not leave a list underneath.
        dialog = builder.create();
        dialog.setOnDismissListener(d -> {
            if (dialog == d) dialog = null;
        });
        Window window = dialog.getWindow();
        // Keep immersive flags during the transfer of focus to the dialog.
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        window.getDecorView().setSystemUiVisibility(getWindow().getDecorView().getSystemUiVisibility());
        dialog.show();
        window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
        Configuration config = getResources().getConfiguration();
        if (config.screenWidthDp < 720 * config.fontScale) {
            dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }
}
