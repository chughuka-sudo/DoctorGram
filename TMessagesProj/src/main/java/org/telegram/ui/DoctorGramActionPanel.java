package org.telegram.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

/** A single short timeline drives the panel, staggered rows and light sweep. */
final class DoctorGramActionPanel extends FrameLayout implements View.OnAttachStateChangeListener {
    private static final int[] DARK = {0xff75e4ff, 0xffaa9aff, 0xffff94b6, 0xff6ce9bf};
    private static final int[] LIGHT = {0xff0078ae, 0xff7250d2, 0xffc33e6b, 0xff008663};
    private final View anchor;
    private final boolean animated;
    private final LinearLayout rows;
    private final ScrollView card;
    private final PopupWindow window;
    private final int[] location = new int[2];
    private final float density;
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweep = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final int[] palette;
    private ValueAnimator animator;
    private boolean closing;
    private boolean above;
    private float progress;
    private float originX;
    private float originY;

    static PopupWindow open(View anchor, int surface, int text, boolean animated, DoctorGramMotion.Action[] actions) {
        DoctorGramActionPanel panel = new DoctorGramActionPanel(anchor, surface, text, animated, actions);
        panel.window.showAtLocation(anchor, Gravity.NO_GRAVITY, 0, 0);
        anchor.addOnAttachStateChangeListener(panel);
        return panel.window;
    }

    private DoctorGramActionPanel(View anchor, int surface, int text, boolean animated, DoctorGramMotion.Action[] actions) {
        super(anchor.getContext());
        this.anchor = anchor;
        this.animated = animated;
        density = getResources().getDisplayMetrics().density;
        palette = Color.luminance(surface) < .35 ? DARK : LIGHT;
        setLayoutDirection(anchor.getLayoutDirection());
        setOnClickListener(v -> close(null));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        window = new PopupWindow(this, LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, true);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setAnimationStyle(0);
        window.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);

        Context context = getContext();
        rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setPadding(dp(7), dp(7), dp(7), dp(7));
        for (int i = 0; i < actions.length; i++) {
            addAction(actions[i], text, palette[i % palette.length]);
        }
        card = new ScrollView(context);
        card.setVerticalScrollBarEnabled(false);
        card.addView(rows);
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{tint(surface, palette[0], .10f), surface, tint(surface, palette[1], .07f)});
        background.setCornerRadius(dp(26));
        card.setBackground(background);
        card.setClipToOutline(true);
        card.setElevation(dp(10));
        addView(card, new LayoutParams(dp(262), LayoutParams.WRAP_CONTENT));
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, density));
        sweep.setStyle(Paint.Style.STROKE);
        sweep.setStrokeCap(Paint.Cap.ROUND);
        sweep.setStrokeWidth(dp(2));
        sweep.setColor(palette[0]);
    }

    private static int tint(int bg, int fg, float f) {
        return Color.rgb((int) (Color.red(bg) * (1-f) + Color.red(fg) * f),
                (int) (Color.green(bg) * (1-f) + Color.green(fg) * f),
                (int) (Color.blue(bg) * (1-f) + Color.blue(fg) * f));
    }

    private int dp(float value) {
        return Math.round(density * value);
    }

    private void addAction(DoctorGramMotion.Action action, int textColor, int accent) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(56));
        row.setPaddingRelative(dp(8), dp(6), dp(12), dp(6));
        row.setClipToPadding(false);
        row.setFocusable(true);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(19));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf((accent & 0xffffff) | 0x32000000), null, mask));
        ImageView icon = new ImageView(getContext());
        GradientDrawable chip = new GradientDrawable();
        chip.setCornerRadius(dp(13));
        chip.setColor((accent & 0xffffff) | 0x22000000);
        icon.setBackground(chip);
        icon.setImageResource(action.icon);
        icon.setColorFilter(accent);
        icon.setPadding(dp(7), dp(7), dp(7), dp(7));
        row.addView(icon, dp(38), dp(38));
        TextView label = new TextView(getContext());
        label.setText(action.label);
        label.setTextColor(textColor);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setPaddingRelative(dp(13), 0, 0, 0);
        row.addView(label, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        row.setOnClickListener(v -> close(action.callback));
        rows.addView(row, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        // The popup fills its window. Measure its only child just once, with the
        // actual available space after insets, even on a narrow split screen.
        setMeasuredDimension(MeasureSpec.getSize(widthSpec), MeasureSpec.getSize(heightSpec));
        int inset = dp(12);
        int w = Math.max(1, Math.min(dp(262), getMeasuredWidth() - 2*inset));
        card.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(Math.max(1, getMeasuredHeight() - 2*inset), MeasureSpec.AT_MOST));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        getLocationOnScreen(location);
        int left = location[0], top = location[1];
        anchor.getLocationOnScreen(location);
        int x = location[0] - left;
        int y = location[1] - top;
        int width = card.getMeasuredWidth(), height = card.getMeasuredHeight();
        int inset = dp(12);
        int start = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? x : x + anchor.getWidth() - width;
        int cx = Math.max(inset, Math.min(start, getWidth() - inset - width));
        above = y >= height + 2*inset || y > getHeight()/2;
        int end = above ? y - inset - height : y + anchor.getHeight() + inset;
        int cy = Math.max(inset, Math.min(end, getHeight() - inset - height));
        card.layout(cx, cy, cx+width, cy+height);
        originX = x + anchor.getWidth() / 2f;
        originY = y + anchor.getHeight() / 2f;
        card.setPivotX(originX - cx);
        card.setPivotY(originY - cy);
        if (changed || rim.getShader() == null) {
            rim.setShader(new LinearGradient(0, 0, width, height, palette[0], palette[1], Shader.TileMode.CLAMP));
        }
        if (animator == null && !closing && progress == 0) animateTo(true, null);
    }

    private void close(Runnable selection) {
        if (closing || !window.isShowing()) return;
        closing = true;
        animateTo(false, selection);
    }

    private void finishClose(Runnable selection) {
        if (!window.isShowing()) return;
        window.dismiss();
        if (selection != null && anchor.isAttachedToWindow() && anchor.isShown()) {
            selection.run();
        }
    }

    private void cancelAnimation() {
        if (animator == null) return;
        animator.removeAllListeners();
        animator.cancel();
        animator = null;
    }

    private void animateTo(boolean open, Runnable selection) {
        cancelAnimation();
        if (!animated) {
            if (open) setProgress(1);
            else finishClose(selection);
            return;
        }
        final float start = progress;
        final float change = (open ? 1f : 0f) - start;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(open ? 340 : selection != null ? 105 : 155);
        animator.setInterpolator(new PathInterpolator(.2f, .65f, .28f, 1f));
        animator.addUpdateListener(a -> setProgress(start + change * a.getAnimatedFraction()));
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                animator = null;
                if (!open) finishClose(selection);
            }
        });
        animator.start();
    }

    private void setProgress(float value) {
        progress = value;
        float scale = .42f + .58f * value + .09f * (float) Math.sin(Math.PI * value);
        card.setScaleX(scale);
        card.setScaleY(scale);
        card.setAlpha(Math.min(1, value * 2));
        int count = rows.getChildCount();
        for (int i = 0; i < count; i++) {
            ViewGroup row = (ViewGroup) rows.getChildAt(i);
            float delay = .32f * (above ? count - 1 - i : i) / count;
            float stage = Math.max(0, (value - delay) / (1 - delay));
            row.setAlpha(stage);
            row.setTranslationY((above ? 1 : -1) * dp(21) * (1-stage));
            row.getChildAt(0).setRotation((1-stage) * -36);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor((int) (progress * 82) << 24);
        if (progress <= 0 || progress >= 1) return;
        sweep.setAlpha((int) (200 * Math.sin(Math.PI * progress)));
        float radius = dp(20) + dp(22)*progress;
        rect.set(originX-radius, originY-radius, originX+radius, originY+radius);
        canvas.drawArc(rect, 220*progress, 260*(1-progress), false, sweep);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        int save = canvas.save();
        canvas.translate(card.getLeft(), card.getTop());
        canvas.concat(card.getMatrix());
        rim.setAlpha((int) (card.getAlpha() * (78 + 115 * Math.sin(Math.PI * progress))));
        canvas.drawRoundRect(0, 0, card.getWidth(), card.getHeight(), dp(26), dp(26), rim);
        canvas.restoreToCount(save);
    }

    @Override
    protected void onDetachedFromWindow() {
        closing = true;
        anchor.removeOnAttachStateChangeListener(this);
        cancelAnimation();
        super.onDetachedFromWindow();
    }

    @Override public void onViewAttachedToWindow(View view) {}
    @Override public void onViewDetachedFromWindow(View view) { window.dismiss(); }
}
