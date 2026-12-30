package io.github.donnyyu.cleandash;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.function.BiConsumer;

/** Native, independently focusable hit targets above a static illustrated background. */
public final class GlassDashboard extends FrameLayout implements MainActivity.ExpandedHome {
    private static final Tiles.Tile NAV = new Tiles.Tile("nav", R.string.navigation, R.id.nav,
            new String[0], new String[]{"com.waze","com.google.android.apps.maps","com.autonavi.amapauto","com.baidu.BaiduMap"},
            new String[]{"waze","maps","navigation","导航","高德地图","百度地图"}, null);
    private static final Tiles.Tile MUSIC = new Tiles.Tile("music", R.string.music, R.id.music,
            new String[0], new String[]{"com.tw.music","com.syu.music","com.android.music","com.spotify.music","com.google.android.apps.youtube.music"},
            new String[]{"music","spotify","音乐","酷狗音乐","网易云音乐"}, null);

    private TextView clock, date;

    public GlassDashboard(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override protected void onFinishInflate() {
        super.onFinishInflate();
        clock=findViewById(R.id.clock);
        date=findViewById(R.id.date);
    }

    @Override public void bind(HomeTheme theme, BiConsumer<Tiles.Tile,Boolean> open, Runnable blackout) {
        boolean day = theme == HomeTheme.DAY;
        int color = day ? 0xff112942 : 0xfff5faff;
        clock.setTextColor(color);
        date.setTextColor(color);
        setBackground(new GlassArt(getContext(), day));
        for (Tiles.Tile tile : Tiles.ALL) {
            if (tile.view == R.id.radio) MainActivity.bindTile(findViewById(R.id.dock_radio),tile,open);
            if (tile.view == R.id.carplay) MainActivity.bindTile(findViewById(R.id.dock_car),tile,open);
        }
        MainActivity.bindTile(findViewById(R.id.nav),NAV,open);
        MainActivity.bindTile(findViewById(R.id.dock_nav),NAV,open);
        MainActivity.bindTile(findViewById(R.id.music),MUSIC,open);
        MainActivity.bindTile(findViewById(R.id.dock_music),MUSIC,open);
        findViewById(R.id.dim).setOnClickListener(v->blackout.run());
    }

    private static final int[] DOCK = {R.id.dock_nav,R.id.dock_car,R.id.dock_music,
            R.id.dock_radio,R.id.apps,R.id.settings};
    private void place(int id, int x,int y,int w,int h,float sx,float sy) {
        LayoutParams lp=(LayoutParams)findViewById(id).getLayoutParams();
        lp.leftMargin=Math.round(x*sx);
        lp.topMargin=Math.round(y*sy);
        lp.width=Math.round((x+w)*sx)-lp.leftMargin;
        lp.height=Math.round((y+h)*sy)-lp.topMargin;
        lp.gravity=Gravity.TOP|Gravity.LEFT;
    }

    @Override protected void onMeasure(int w,int h) {
        float sx=MeasureSpec.getSize(w)/1280f, sy=MeasureSpec.getSize(h)/720f;
        float unit=Math.min(sx,sy);
        if (unit>0) {
            clock.setTextSize(TypedValue.COMPLEX_UNIT_PX,106*unit);
            date.setTextSize(TypedValue.COMPLEX_UNIT_PX,25*unit);
        }
        place(R.id.glance,32,22,370,170,sx,sy);
        place(R.id.clock,11,8,355,118,sx,sy);
        place(R.id.date,16,125,350,41,sx,sy);
        place(R.id.nav,47,230,245,99,sx,sy);
        place(R.id.carplay,490,34,395,453,sx,sy);
        place(R.id.music,490,487,395,100,sx,sy);
        place(R.id.radio,906,34,340,379,sx,sy);
        place(R.id.eq,919,483,104,94,sx,sy);
        place(R.id.toggle,1024,483,104,94,sx,sy);
        place(R.id.dim,1129,483,104,94,sx,sy);
        for (int i=0;i<DOCK.length;i++) place(DOCK[i],316+108*i,610,108,90,sx,sy);
        super.onMeasure(w,h);
    }
}
