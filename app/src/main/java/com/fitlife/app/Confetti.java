package com.fitlife.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;
import java.util.Random;

/** Салют из конфетти поверх экрана: на рекорде и в конце тренировки. Касания пропускает насквозь. */
public final class Confetti {
    private Confetti() { }

    public static void burst(Activity a, int count) {
        if (a == null || a.isFinishing()) return;
        final ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
        final Particles p = new Particles(a, count);
        decor.addView(p, new ViewGroup.LayoutParams(-1, -1));
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(2400);
        va.addUpdateListener(an -> {
            p.t = (float) an.getAnimatedValue();
            p.invalidate();
        });
        va.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator an) { decor.removeView(p); }
        });
        va.start();
    }

    private static final class Particles extends View {
        private final float[] x0, vx, vy, rot, vr, w, h;
        private final int[] color;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float t;

        Particles(Context c, int n) {
            super(c);
            x0 = new float[n]; vx = new float[n]; vy = new float[n]; rot = new float[n]; vr = new float[n];
            w = new float[n]; h = new float[n]; color = new int[n];
            Random r = new Random();
            float d = c.getResources().getDisplayMetrics().density;
            int[] palette = {Ui.ACCENTS[0], Ui.ACCENTS[2], Ui.ACCENTS[3], Ui.ACCENTS[4], Ui.ACCENTS[5], Ui.ACCENTS[6], 0xFFFFFFFF};
            for (int i = 0; i < n; i++) {
                x0[i] = 0.5f + (r.nextFloat() - 0.5f) * 0.3f;
                vx[i] = (r.nextFloat() - 0.5f) * 1.7f;
                vy[i] = -(1.1f + r.nextFloat() * 0.8f);
                rot[i] = r.nextFloat() * 360f;
                vr[i] = (r.nextFloat() - 0.5f) * 900f;
                w[i] = (6f + r.nextFloat() * 5f) * d;
                h[i] = (3f + r.nextFloat() * 3f) * d;
                color[i] = palette[r.nextInt(palette.length)];
            }
        }

        @Override
        protected void onDraw(Canvas c) {
            float W = getWidth(), H = getHeight();
            float fade = t < 0.75f ? 1f : Math.max(0f, (1f - t) / 0.25f);
            for (int i = 0; i < x0.length; i++) {
                float x = (x0[i] + vx[i] * t) * W;
                float y = (0.62f + vy[i] * t + 2f * t * t) * H;
                paint.setColor(color[i]);
                paint.setAlpha((int) (255 * fade));
                c.save();
                c.rotate(rot[i] + vr[i] * t, x, y);
                c.drawRect(x - w[i] / 2, y - h[i] / 2, x + w[i] / 2, y + h[i] / 2, paint);
                c.restore();
            }
        }
    }
}
