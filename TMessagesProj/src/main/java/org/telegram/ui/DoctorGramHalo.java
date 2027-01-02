package org.telegram.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** A single light pass on the avatar. Does not change the header's gesture transforms. */
final class DoctorGramHalo extends Drawable implements View.OnAttachStateChangeListener {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
    private final float density;
    private float progress;

    static void play(View avatar) {
        if (avatar == null || !avatar.isShown() || !avatar.isAttachedToWindow()
                || avatar.getWidth() == 0 || !DoctorGramMotion.canAnimate(avatar.getContext())) return;
        new DoctorGramHalo(avatar).animation.start();
    }

    private DoctorGramHalo(View avatar) {
        setBounds(0, 0, avatar.getWidth(), avatar.getHeight());
        density = avatar.getResources().getDisplayMetrics().density;
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setShader(new LinearGradient(0, 0, avatar.getWidth(), avatar.getHeight(),
                0xff5feaff, 0xffb693ff, Shader.TileMode.CLAMP));
        avatar.getOverlay().add(this);
        avatar.addOnAttachStateChangeListener(this);
        animation.setDuration(520);
        animation.setInterpolator(new LinearInterpolator());
        animation.addUpdateListener(a -> {
            progress = a.getAnimatedFraction();
            invalidateSelf();
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                avatar.getOverlay().remove(DoctorGramHalo.this);
                avatar.removeOnAttachStateChangeListener(DoctorGramHalo.this);
            }
        });
    }

    @Override public void draw(Canvas canvas) {
        final float strength = 4f * progress * (1f - progress);
        float radius = Math.min(getBounds().width(), getBounds().height()) * .5f - density * 1.5f;
        if (radius <= 0) return;
        int save = canvas.save();
        canvas.translate(getBounds().exactCenterX(), getBounds().exactCenterY());
        canvas.rotate(-110 + 270 * progress * (2 - progress));
        stroke.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < 2; i++) {
            stroke.setAlpha((int) ((i == 0 ? 52 : 240) * strength));
            stroke.setStrokeWidth(density * (i == 0 ? 5 : 1.6f));
            canvas.drawArc(-radius, -radius, radius, radius, -118 * strength, 118 * strength, false, stroke);
            canvas.drawArc(-radius, -radius, radius, radius, 180 - 52 * strength, 52 * strength, false, stroke);
        }
        stroke.setStyle(Paint.Style.FILL);
        canvas.drawCircle(radius, 0, 2.4f * density * strength, stroke);
        canvas.restoreToCount(save);
    }

    @Override public void onViewAttachedToWindow(View v) {}
    @Override public void onViewDetachedFromWindow(View v) { animation.cancel(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    @Override public void setAlpha(int alpha) { stroke.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { stroke.setColorFilter(filter); }
}
