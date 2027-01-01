package io.github.donnyyu.cleandash;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.util.SparseArray;

/** Static Home artwork in 1280 x 720 design coordinates. No timers or blur buffers. */
final class GlassArt extends Drawable {
    private static final Shader.TileMode CLAMP=Shader.TileMode.CLAMP;
    private static final Typeface MEDIUM=Typeface.create("sans-serif-medium",Typeface.NORMAL);
    private static final int[] WAVE={5,14,23,10,34,48,27,16,26,37,12,9,14,25,39,23,16,27,42,32,24,18,10,17,29,45,28,12,8,16,30,21,15,27,43,22,10,4,9,4};
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Context context;
    private final SparseArray<Drawable> icons=new SparseArray<>();
    private final boolean day, sedan;
    private final int ink,sub,blue,line,base,top,bottom;
    private final Drawable streets,car;
    private final Path deck=new Path(),lip=new Path();
    private final int[] dockIcons={R.drawable.g_nav,R.drawable.g_car,R.drawable.g_music,
            R.drawable.g_radio,R.drawable.g_apps,R.drawable.g_settings};
    private final int[] dockText={R.string.navigation,R.string.tile_carplay,R.string.music,
            R.string.tile_radio,R.string.tile_apps,R.string.tile_settings};
    private float sx,sy,unit;

    GlassArt(Context context, boolean day) {
        this.context=context;
        this.day=day;
        sedan=context.getResources().getBoolean(R.bool.glass_sedan);
        ink=day?0xff112942:0xfff5faff;
        sub=day?0xff425d73:0xffc5d6e9;
        blue=day?0xff125b90:0xff7ac9ff;
        line=day?0x30395a73:0x35d5eaff;
        base=day?0xffe7eff4:0xff101c30;
        top=day?0xffffffff:0xff374f6d;
        bottom=day?0xffe3edf7:0xff1e3049;
        streets=context.getDrawable(day?R.drawable.roads_day:R.drawable.roads_night);
        car=context.getDrawable(R.drawable.glass_vehicle);
        deck.moveTo(467,395);deck.lineTo(624,351);deck.lineTo(866,369);
        deck.quadTo(887,372,869,381);deck.lineTo(719,443);
        deck.quadTo(708,449,690,446);deck.lineTo(470,404);
        deck.quadTo(451,400,467,395);deck.close();
        lip.moveTo(461,399);lip.lineTo(880,374);lip.lineTo(880,385);
        lip.quadTo(880,390,867,395);lip.lineTo(722,455);
        lip.quadTo(705,461,690,458);lip.lineTo(471,416);
        lip.quadTo(461,414,461,408);lip.close();
    }

    private void fill(int color) {
        p.setStyle(Paint.Style.FILL);
        p.setShader(null);
        p.setColor(color);
    }
    private void gradient(Shader shader) {
        fill(Color.WHITE);
        p.setShader(shader);
    }
    private void stroke(float w) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w);
        p.setStrokeCap(Paint.Cap.ROUND);
    }
    private void plate(Canvas c,float x,float y,float w,float h,float r) {
        for(int i=1;i<=5;i++) {
            fill(day?0x07507090:0x0e020919);
            c.drawRoundRect(x-i,y+i,x+w+i,y+h+i*3,r+i,r+i,p);
        }
        gradient(new LinearGradient(x,y,x+w*.46f,y+h,top,bottom,CLAMP));
        c.drawRoundRect(x,y,x+w,y+h,r,r,p);
        fill(day?0xeeffffff:0x54c6e1ff);stroke(1.5f);
        c.drawRoundRect(x,y,x+w,y+h,r,r,p);
    }
    private void icon(Canvas c,int id,int x,int y,int size,int color) {
        Drawable d=icons.get(id);
        if (d==null) {
            d=context.getDrawable(id).mutate();
            icons.put(id,d);
        }
        d.setTint(color);
        d.setBounds(x-size/2,y-size/2,x+size/2,y+size/2);
        d.draw(c);
    }
    private void label(Canvas c,String text,int x,int baseline,int size,int max,int color,boolean bold,boolean center) {
        fill(color);
        p.setTypeface(bold?MEDIUM:Typeface.DEFAULT);
        p.setTextAlign(center?Paint.Align.CENTER:Paint.Align.LEFT);
        p.setTextSize(size);
        float width=p.measureText(text);
        if(width>max)p.setTextSize(size*max/width);
        c.drawText(text,x,baseline,p);
    }
    private void title(Canvas c,int res,int x,int baseline,int size,int max) {
        label(c,context.getString(res),x,baseline,size,max,ink,true,false);
    }
    private void hint(Canvas c,int res,int x,int baseline,int size,int max) {
        label(c,context.getString(res),x,baseline,size,max,sub,false,false);
    }
    private void arrow(Canvas c,int x,int y) {
        icon(c,R.drawable.g_chev,x,y,26,(sub & 0xffffff)|0xb0000000);
    }
    private void map(Canvas c) {
        c.drawColor(base);
        streets.setBounds(0,0,717,720);
        streets.draw(c);
        gradient(new LinearGradient(488,0,717,0,base&0xffffff,base,CLAMP));
        c.drawRect(488,0,717,720,p);
        gradient(new RadialGradient(55,45,365,base,base&0xffffff,CLAMP));
        c.drawRect(0,0,440,420,p);
        gradient(new LinearGradient(0,550,0,720,base&0xffffff,base,CLAMP));
        c.drawRect(0,550,717,720,p);
        gradient(new RadialGradient(1014,64,535,day?0xfff7fbfd:0xff30455c,base&0xffffff,CLAMP));
        c.drawRect(475,0,1280,610,p);
        plate(c,47,230,245,99,21);
        icon(c,R.drawable.g_turn,87,280,40,blue);
        title(c,R.string.navigation,125,272,28,116);
        hint(c,R.string.map_hint,125,307,20,116);
        arrow(c,260,279);
    }
    private void vehicle(Canvas c) {
        plate(c,490,34,395,553,26);
        gradient(new RadialGradient(677,297,256,day?0xb0ffffff:0x7f93c8fb,0x0093c8fb,CLAMP));
        c.drawRoundRect(491,35,884,586,25,25,p);
        gradient(new LinearGradient(515,66,546,120,0xff09c8d4,0xff3ed981,CLAMP));
        c.drawRoundRect(514,66,569,121,15,15,p);
        icon(c,R.drawable.g_car,542,93,42,Color.WHITE);
        title(c,R.string.tile_carplay,583,87,29,240);
        hint(c,R.string.carplay_hint,583,120,20,240);
        arrow(c,850,94);
        for(int i=1;i<=7;i++) {
            c.save();
            c.translate(0,i*2);
            fill(0x08102135);
            c.drawPath(lip,p);
            c.restore();
        }
        gradient(new LinearGradient(461,0,880,0,new int[]{0xff36465a,0xff7896b4,0xff213752},null,CLAMP));
        c.drawPath(lip,p);
        gradient(new LinearGradient(661,354,680,447,new int[]{0xffb5d0eb,0xff384f68,0xff89a5c3},null,CLAMP));
        c.drawPath(deck,p);
        fill(0x99ebf7ff);stroke(1.2f);c.drawPath(deck,p);
        // Preserve vehicle proportions even when the OEM system bar takes vertical space.
        float width=Math.min(sedan ? 365f : 419f,445f*sy/sx);
        float height=width*sx/sy*car.getIntrinsicHeight()/car.getIntrinsicWidth();
        if (sedan) {
            // A shallow contact shadow follows the perspective of the display plinth.
            c.save();
            c.translate(680,394);
            c.rotate(-3);
            c.scale(width*.50f,23);
            gradient(new RadialGradient(0,0,1,0xa30b1729,0x000b1729,CLAMP));
            c.drawCircle(0,0,1,p);
            c.restore();
        }
        car.setBounds(Math.round(684-width/2),Math.round(423-height),Math.round(684+width/2),423);
        car.draw(c);
        fill(line);stroke(1.2f);c.drawLine(513,487,862,487,p);
        gradient(new LinearGradient(514,514,556,560,0xffff9d86,0xffb83779,CLAMP));
        c.drawRoundRect(513,513,561,561,13,13,p);
        icon(c,R.drawable.g_music,537,537,28,Color.WHITE);
        title(c,R.string.music,576,531,23,231);
        hint(c,R.string.music_hint,576,559,18,231);
        arrow(c,850,537);
    }
    private void tuner(Canvas c) {
        plate(c,906,34,340,379,26);
        title(c,R.string.tile_radio,929,84,28,225);
        arrow(c,1211,73);
        c.save();
        c.translate(1076,219);
        c.scale(unit/sx,unit/sy);
        gradient(new RadialGradient(0,0,146,day?0x88ffffff:0x7796cfff,0x0096cfff,CLAMP));
        c.drawCircle(0,0,146,p);
        Shader spectrum=new LinearGradient(-114,0,114,0,new int[]{0xff32bedb,0xff7bcefb,0xffefc590,0xfff1995a},null,CLAMP);
        gradient(spectrum);
        for(int i=0;i<=60;i++) {
            double rad=Math.toRadians(135+i*4.5);
            float x=(float)Math.cos(rad),y=(float)Math.sin(rad);
            int r=i%5==0?102:109;
            stroke(i%5==0?3.6f:2.4f);
            p.setAlpha(i%5==0?255:179);
            c.drawLine(x*r,y*r,x*115,y*115,p);
        }
        for(int i=3;i>=0;i--) {
            stroke(5+i*5);
            p.setAlpha(i==0?255:21);
            c.drawArc(-95,-95,95,95,135,270,false,p);
        }
        fill(day?0x1f355677:0x30111c30);c.drawCircle(0,6,84,p);
        gradient(new LinearGradient(-54,-82,30,76,day?Color.WHITE:0xff4d6887,bottom,CLAMP));
        c.drawCircle(0,0,81,p);
        fill(day?Color.WHITE:0x7bc6e1ff);stroke(1.5f);c.drawCircle(0,0,81,p);
        icon(c,R.drawable.g_radio,0,-27,46,blue);
        label(c,"FM",0,40,42,120,ink,true,true);
        c.restore();
        gradient(new LinearGradient(950,0,1202,0,new int[]{0xfff1995a,0xffefc590,0xff7bcefb,0xff32bedb},null,CLAMP));
        stroke(4.5f);p.setAlpha(190);
        for(int i=0;i<WAVE.length;i++){
            float x=950+i*6.3f;
            c.drawLine(x,364-WAVE[i]*.5f,x,364+WAVE[i]*.5f,p);
        }
    }
    private void key(Canvas c,int x,int y,int icon,int text,int color,boolean small) {
        icon(c,icon,x,y,small?30:34,color);
        label(c,context.getString(text),x,y+37,19,92,color,true,true);
    }
    private void controls(Canvas c) {
        plate(c,906,432,340,155,26);
        title(c,R.string.quick,925,471,22,155);
        hint(c,day?R.string.day_mode:R.string.night_mode,1138,470,17,94);
        for(int i=0;i<3;i++) {
            int x=925+105*i;
            fill(day?0x166689aa:0x12cce4ff);
            c.drawRoundRect(x,486,x+94,569,15,15,p);
            fill(line);stroke(1);
            c.drawRoundRect(x,486,x+94,569,15,15,p);
        }
        key(c,972,510,R.drawable.g_eq,R.string.tile_eq,ink,true);
        key(c,1077,510,day?R.drawable.g_moon:R.drawable.g_sun,day?R.string.night:R.string.day,ink,true);
        key(c,1182,510,R.drawable.g_dark,R.string.dim,ink,true);
        plate(c,307,612,666,85,27);
        for(int i=0;i<dockIcons.length;i++) {
            int color=i==1?(day?0xff006f60:0xff82f8cf):sub;
            key(c,370+108*i,641,dockIcons[i],dockText[i],color,false);
        }
    }
    @Override public void draw(Canvas c) {
        if (getBounds().isEmpty()) return;
        sx=getBounds().width()/1280f;
        sy=getBounds().height()/720f;
        unit=Math.min(sx,sy);
        c.save();
        c.translate(getBounds().left,getBounds().top);
        c.scale(sx,sy);
        map(c);
        vehicle(c);
        tuner(c);
        controls(c);
        c.restore();
    }
    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter filter) {}
    @Override public int getOpacity() {return PixelFormat.OPAQUE;}
}
