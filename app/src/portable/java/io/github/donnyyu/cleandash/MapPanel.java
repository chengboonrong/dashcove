package io.github.donnyyu.cleandash;

import android.content.Context;
import android.graphics.Outline;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;

/** Clip the static road vector to the same profile radius as the shortcut cards. */
public final class MapPanel extends LinearLayout {
    public MapPanel(Context context, AttributeSet attrs) {
        super(context, attrs);
        float radius = getResources().getDimension(R.dimen.panel_radius);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        setClipToOutline(true);
    }
}
