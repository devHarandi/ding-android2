package com.myappsun.ding.View;

import android.content.Context;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.core.view.ViewCompat;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;

import com.myappsun.ding.R;

/**
 * Created by APPSUN101 on 2017-04-16.
 */
public class ScrollAwareFABBehavior extends FloatingActionButton.Behavior {
    public ScrollAwareFABBehavior(Context context, AttributeSet attrs) {
        super();
    }

    @Override
    public boolean onStartNestedScroll(final CoordinatorLayout coordinatorLayout, final FloatingActionButton child,
                                       final View directTargetChild, final View target, final int nestedScrollAxes) {
        // Ensure we react to vertical scrolling
        return nestedScrollAxes == ViewCompat.SCROLL_AXIS_VERTICAL
                || super.onStartNestedScroll(coordinatorLayout, child, directTargetChild, target, nestedScrollAxes);
    }

    @Override
    public void onNestedScroll(final CoordinatorLayout coordinatorLayout, final FloatingActionButton child,
                               final View target, final int dxConsumed, final int dyConsumed,
                               final int dxUnconsumed, final int dyUnconsumed) {
        super.onNestedScroll(coordinatorLayout, child, target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed);
        Log.d("RRRRRRRRRR",String.valueOf(dyConsumed));
        Log.d("XXXXXXXXXX",String.valueOf(dxConsumed));
        Log.d("dyUnconsumed",String.valueOf(dyUnconsumed));
        Log.d("dxUnconsumed",String.valueOf(dxUnconsumed));
        final CoordinatorLayout.LayoutParams p = (CoordinatorLayout.LayoutParams)child.getLayoutParams();
        if (dyConsumed > 0 && child.getVisibility() == View.VISIBLE) {
            p.setAnchorId(View.NO_ID);
            p.width = 0;
            p.height = 0;
            child.setLayoutParams(p);
            // User scrolled down and the FAB is currently visible -> hide the FAB
            child.hide();
        } else if (dyConsumed < 0 && child.getVisibility() != View.VISIBLE) {
            p.setAnchorId(R.id.shift_list);
            p.width = CoordinatorLayout.LayoutParams.WRAP_CONTENT;
            p.height = CoordinatorLayout.LayoutParams.WRAP_CONTENT;
            child.setLayoutParams(p);
            // User scrolled up and the FAB is currently not visible -> show the FAB
            child.show();
        }
    }
}
