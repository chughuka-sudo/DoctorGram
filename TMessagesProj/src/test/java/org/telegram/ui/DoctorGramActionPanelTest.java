package org.telegram.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowChoreographer;
import org.robolectric.shadows.ShadowLooper;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, manifest = Config.NONE, sdk = 35, qualifiers = "w392dp-h780dp-xhdpi")
public class DoctorGramActionPanelTest {
    private ActivityController<Activity> activity;
    private FrameLayout host;
    private View anchor;
    private PopupWindow popup;
    private ViewGroup panel;
    private ViewGroup card;
    private ViewGroup rows;
    private int clicks;

    @Before
    public void setUp() {
        activity = Robolectric.buildActivity(Activity.class).setup().windowFocusChanged(true);
        ShadowChoreographer.setPaused(true);
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16));
        host = new FrameLayout(activity.get());
        activity.get().setContentView(host);
        anchor = new View(activity.get());
        host.addView(anchor, new FrameLayout.LayoutParams(96, 96, Gravity.BOTTOM | Gravity.END));
        idle(48);
    }

    private static void idle(int ms) {
        // Deliver each vsync. Jumping straight to the end would run only the first frame.
        for (int elapsed = 0; elapsed < ms; elapsed += 16) {
            ShadowLooper.shadowMainLooper().idleFor(Math.min(16, ms - elapsed), TimeUnit.MILLISECONDS);
        }
    }

    private void open(boolean animated) {
        DoctorGramMotion.Action[] actions = new DoctorGramMotion.Action[4];
        for (int i = 0; i < actions.length; i++) {
            actions[i] = new DoctorGramMotion.Action(android.R.drawable.ic_menu_search,
                    "Action " + i, () -> clicks++);
        }
        popup = DoctorGramActionPanel.open(anchor, Color.WHITE, Color.BLACK, animated, actions);
        idle(48);
        panel = (ViewGroup) popup.getContentView();
        card = (ViewGroup) panel.getChildAt(0);
        rows = (ViewGroup) card.getChildAt(0);
    }

    @After
    public void tearDown() {
        if (popup != null) popup.dismiss();
        activity.pause().stop().destroy();
    }

    @Test
    public void reducedMotionOpensImmediatelyAndOnlyDispatchesOnce() {
        open(false);
        assertEquals(1f, card.getAlpha(), 0f);
        assertEquals(1f, card.getScaleX(), 0f);
        assertEquals(4, rows.getChildCount());
        View row = rows.getChildAt(1);
        row.performClick();
        row.performClick();
        assertEquals(1, clicks);
        assertFalse(popup.isShowing());
    }

    @Test
    public void closingDuringEntryDoesNotTriggerAnActionOrReopen() {
        open(true);
        assertTrue(card.getScaleX() < 1f);
        panel.performClick();
        idle(500);
        assertFalse(popup.isShowing());
        assertEquals(0, clicks);
    }

    @Test
    public void animatedSelectionOnlyRunsOnceAfterDismissal() {
        open(true);
        idle(420);
        View row = rows.getChildAt(1);
        row.performClick();
        row.performClick();
        idle(250);
        assertFalse(popup.isShowing());
        assertEquals(1, clicks);
    }

    @Test
    public void ownerDismissalCancelsPendingNavigation() {
        open(true);
        idle(420);
        rows.getChildAt(0).performClick();
        popup.dismiss();
        idle(250);
        assertEquals(0, clicks);
    }

    @Test
    public void detachingAnchorRejectsStaleClicks() {
        open(true);
        View row = rows.getChildAt(0);
        host.removeView(anchor);
        row.performClick();
        idle(500);
        assertFalse(popup.isShowing());
        assertEquals(0, clicks);
    }

    @Test
    public void largeLabelsScrollWithinNarrowWindowInRtl() {
        anchor.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        open(false);
        for (int i = 0; i < rows.getChildCount(); i++) {
            ViewGroup row = (ViewGroup) rows.getChildAt(i);
            ((TextView) row.getChildAt(1)).setTextSize(32);
        }
        panel.measure(View.MeasureSpec.makeMeasureSpec(420, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(340, View.MeasureSpec.EXACTLY));
        panel.layout(0, 0, 420, 340);
        assertTrue(card.getLeft() >= 24 && card.getRight() <= 396);
        assertTrue(card.getTop() >= 24 && card.getBottom() <= 316);
        assertTrue(card.canScrollVertically(1));
    }
}
