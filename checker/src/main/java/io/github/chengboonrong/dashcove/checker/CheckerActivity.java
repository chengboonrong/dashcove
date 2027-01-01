package io.github.chengboonrong.dashcove.checker;

import android.app.Activity;
import android.content.Context;
import io.github.chengboonrong.dashcove.Language;
import android.app.ActivityManager;
import android.graphics.Point;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public final class CheckerActivity extends Activity {
    private static final int WHITE=0xfff6f9ff, GREY=0xffafc5d8, PEACH=0xffffa175, GREEN=0xff81efd0;
    private boolean wide;
    private int dp(int n) {return Math.round(n*getResources().getDisplayMetrics().density);}
    private LinearLayout box(boolean row) {
        LinearLayout view=new LinearLayout(this);
        view.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }
    private void panel(View view,int fill,int border,int pad) {
        GradientDrawable bg=new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(fill);
        bg.setStroke(dp(1),border);
        view.setBackground(bg);
        view.setPadding(dp(pad),dp(pad-3),dp(pad),dp(pad-3));
    }
    private TextView text(CharSequence s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }
    private void add(LinearLayout parent,View child,int gap){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.topMargin=dp(gap);
        parent.addView(child,p);
    }
    private void action(LinearLayout row,int label,View.OnClickListener click) {
        Button b=new Button(this);
        b.setText(label); b.setAllCaps(false); b.setTextSize(16); b.setTextColor(WHITE);
        b.setOnClickListener(click); b.setMinimumHeight(dp(48));
        // In a narrow row the buttons share the shortage, so long labels wrap instead of pushing Close off screen.
        row.addView(b,new LinearLayout.LayoutParams(-2,-2,wide?0:1));
    }
    private LinearLayout card(int label,String main,String detail) {
        LinearLayout tile=box(false);
        panel(tile,0xff122335,0xff233649,16);
        add(tile,text(getString(label),15,GREY,false),0);
        add(tile,text(main,wide?23:21,WHITE,true),3);
        add(tile,text(detail,15,GREY,false),1);
        return tile;
    }
    private void pair(LinearLayout root,LinearLayout first,LinearLayout second){
        if(!wide){ add(root,first,10); add(root,second,10); return; }
        LinearLayout row=box(true);
        row.addView(first,new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);
        p.setMarginStart(dp(12)); row.addView(second,p);
        add(root,row,12);
    }
    private static String gib(long value){return String.format(Locale.ROOT,"%.2f",value/1073741824.0);}
    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(Language.wrap(base));
    }
    @Override protected void onResume(){super.onResume();setTitle(R.string.app_name);refresh();}
    private void refresh(){
        int sdk=Build.VERSION.SDK_INT;
        String[] all=Build.SUPPORTED_ABIS, cpu64=Build.SUPPORTED_64_BIT_ABIS, cpu32=Build.SUPPORTED_32_BIT_ABIS;
        Support.Verdict verdict=Support.evaluate(sdk,all,cpu64,cpu32);
        int headline=R.string.ready, body;
        switch(verdict){
            case READY: body=R.string.good; break;
            case ARCH: body=R.string.arch; break;
            case VERSION: case BOTH: headline=R.string.classic; body=R.string.version; break;
            case LEGACY: headline=R.string.old; body=R.string.legacy; break;
            default: headline=R.string.classic; body=R.string.missing;
        }
        boolean ready=headline==R.string.ready;
        wide=getResources().getConfiguration().screenWidthDp>=620;
        ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();
        getSystemService(ActivityManager.class).getMemoryInfo(info);
        Point pixels=new Point();
        getWindowManager().getDefaultDisplay().getRealSize(pixels);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=box(false);
        int side=dp(wide?26:15);
        root.setPadding(side,dp(12),side,dp(14));
        scroll.addView(root);
        LinearLayout top=box(true);
        ImageView mark=new ImageView(this);
        mark.setImageResource(R.drawable.icon);
        top.addView(mark,dp(42),dp(42));
        LinearLayout brand=box(false);
        brand.setPaddingRelative(dp(10),0,0,0);
        add(brand,text("DashCove",21,WHITE,true),0);
        add(brand,text(getString(R.string.title),14,GREY,false),0);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout actions=wide?top:box(true);
        action(actions, R.string.language, v -> Language.picker(this, this,
                R.string.language, R.string.system_language, R.string.done).show());
        action(actions,R.string.refresh,v->refresh());
        action(actions,R.string.done,v->finish());
        add(root,top,0);
        if(!wide) add(root,actions,6);
        LinearLayout state=box(false);
        panel(state,ready?0xff0c302f:0xff35251f,ready?0xff22645c:0xff825035,17);
        add(state,text(getString(headline),wide?28:23,ready?GREEN:PEACH,true),0);
        add(state,text(getString(body),16,WHITE,false),4);
        add(root,state,12);
        int bits=cpu64.length>0?R.string.bits64:cpu32.length>0?R.string.bits32:R.string.na;
        if(verdict==Support.Verdict.UNKNOWN) bits=R.string.na;
        pair(root,card(R.string.system,"Android "+Build.VERSION.RELEASE+"  ·  API "+sdk,getString(bits)),
                card(R.string.abis,all.length==0?getString(R.string.na):all[0],
                        all.length>1?TextUtils.join("  ·  ",java.util.Arrays.copyOfRange(all,1,all.length)):getString(bits)));
        pair(root,card(R.string.ram,getString(R.string.memory,gib(info.availMem)),getString(R.string.total,gib(info.totalMem))),
                card(R.string.display,pixels.x+" × "+pixels.y+" px",getString(R.string.dpi,Integer.toString(getResources().getDisplayMetrics().densityDpi))));
        add(root,text(getString(R.string.privacy),14,GREY,false),12);
        setContentView(scroll);
    }
}
