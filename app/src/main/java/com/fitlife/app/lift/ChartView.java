package com.fitlife.app.lift;

import com.fitlife.app.R;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class ChartView extends View {
    private double[] ys = new double[0];
    private String[] xs = new String[0];
    private String unit = "";
    private double[][] sets;
    private float reveal = 1f;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ChartView(Context c) { super(c); }

    public void set(double[] y, String[] x, String u) {
        ys = y; xs = x; unit = u; sets = null; reveal = 0f;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(900);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(v -> { reveal = (float) v.getAnimatedValue(); invalidate(); });
        a.start();
    }

    public void setSets(double[][] s, String[] x, String u) {
        sets = s; xs = x; unit = u; reveal = 0f;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(1000);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(v -> { reveal = (float) v.getAnimatedValue(); invalidate(); });
        a.start();
    }

    /** Подписи значений над точками: справа налево, без наложений, с контуром для читаемости. */
    private void labelPoints(Canvas c, float[] x, float[] y, String[] t, float w, float dy) {
        Context cx = getContext();
        float gap = Ui.dp(cx, 3), edge = Ui.dp(cx, 2);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(Ui.dp(cx, 11));
        p.setTextAlign(Paint.Align.CENTER);
        p.setStrokeJoin(Paint.Join.ROUND);
        float limit = 1e9f;
        for (int i = x.length - 1; i >= 0; i--) {
            float tw = p.measureText(t[i]);
            float tx = Math.max(tw / 2 + edge, Math.min(w - tw / 2 - edge, x[i]));
            if (tx + tw / 2 > limit - gap) continue;
            limit = tx - tw / 2;
            float ty = y[i] - dy;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Ui.dp(cx, 3));
            p.setColor(Ui.CARD);
            c.drawText(t[i], tx, ty, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Ui.WHITE);
            c.drawText(t[i], tx, ty, p);
        }
        p.setStrokeJoin(Paint.Join.MITER);
    }

    private void drawSets(Canvas c) {
        Context cx = getContext();
        float w = getWidth(), h = getHeight(), pl = Ui.dp(cx, 12), pr = Ui.dp(cx, 20), pt = Ui.dp(cx, 30), pb = Ui.dp(cx, 30);
        int n = sets.length;
        int total = 0;
        for (double[] s : sets) total += s.length;
        p.setTextAlign(Paint.Align.CENTER);
        if (n == 0 || total == 0) { p.setColor(Ui.DIM); p.setTextSize(Ui.dp(cx, 14)); c.drawText("Пока нет данных", w / 2, h / 2, p); return; }
        double min = 1e18, max = -1e18;
        for (double[] s : sets) for (double v : s) { min = Math.min(min, v); max = Math.max(max, v); }
        if (max == min) { max += 1; min -= 1; }
        final double lo = min - (max - min) * 0.2, hi = max + (max - min) * 0.2;
        float ph = h - pt - pb, slot = (w - pl - pr) / n;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(cx, 1));
        p.setColor(Ui.STROKE);
        for (int i = 0; i < 4; i++) { float y = pt + ph * i / 3f; c.drawLine(pl, y, w - pr, y, p); }
        for (int i = 1; i < n; i++) { float x = pl + slot * i; c.drawLine(x, pt, x, h - pb, p); }

        // все подходы подряд: каждая тренировка занимает свой отрезок по горизонтали
        float[] px = new float[total], py = new float[total];
        String[] tx = new String[total];
        int m = 0;
        for (int i = 0; i < n; i++) {
            int k = sets[i].length;
            for (int j = 0; j < k; j++) {
                float f = k == 1 ? 0.5f : j / (float) (k - 1);
                px[m] = pl + slot * i + slot * (0.12f + 0.76f * f);
                py[m] = pt + ph * (float) (1 - (sets[i][j] - lo) / (hi - lo));
                tx[m] = Store.fmt(sets[i][j]);
                m++;
            }
        }

        c.save();
        c.clipRect(0, 0, w * reveal, h);
        Path line = new Path();
        for (int i = 0; i < total; i++) {
            if (i == 0) line.moveTo(px[i], py[i]);
            else { float mx = (px[i - 1] + px[i]) / 2f; line.cubicTo(mx, py[i - 1], mx, py[i], px[i], py[i]); }
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(cx, 3));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(Ui.ACCENT);
        if (total > 1) c.drawPath(line, p);
        p.setStrokeJoin(Paint.Join.MITER);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < total; i++) {
            p.setColor(Ui.CARD);
            c.drawCircle(px[i], py[i], Ui.dp(cx, 6), p);
            p.setColor(Ui.ACCENT);
            c.drawCircle(px[i], py[i], Ui.dp(cx, 4), p);
        }
        labelPoints(c, px, py, tx, w, Ui.dp(cx, 10));
        c.restore();

        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(Ui.dp(cx, 11));
        p.setColor(Ui.DIM);
        p.setStyle(Paint.Style.FILL);
        if (slot >= Ui.dp(cx, 48)) {
            p.setTextAlign(Paint.Align.CENTER);
            for (int i = 0; i < n && i < xs.length; i++) c.drawText(xs[i], pl + slot * (i + 0.5f), h - Ui.dp(cx, 8), p);
        } else {
            p.setTextAlign(Paint.Align.LEFT);
            if (xs.length > 0) c.drawText(xs[0], pl, h - Ui.dp(cx, 8), p);
            p.setTextAlign(Paint.Align.RIGHT);
            if (n > 1 && xs.length > 1) c.drawText(xs[n - 1], w - pr, h - Ui.dp(cx, 8), p);
        }
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText("каждая точка — подход, подпись — вес (кг)", pl, Ui.dp(cx, 14), p);
    }

    @Override
    protected void onDraw(Canvas c) {
        if (sets != null) { drawSets(c); return; }
        float w = getWidth(), h = getHeight();
        float pl = Ui.dp(getContext(), 12), pr = Ui.dp(getContext(), 20), pt = Ui.dp(getContext(), 28), pb = Ui.dp(getContext(), 28);
        p.setTextAlign(Paint.Align.CENTER);
        if (ys.length == 0) {
            p.setColor(Ui.DIM); p.setTextSize(Ui.dp(getContext(), 14));
            c.drawText("Пока нет данных", w / 2, h / 2, p);
            return;
        }
        double min = ys[0], max = ys[0];
        for (double v : ys) { min = Math.min(min, v); max = Math.max(max, v); }
        if (max == min) { max += 1; min -= 1; }
        double lo = min - (max - min) * 0.2, hi = max + (max - min) * 0.2;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(getContext(), 1));
        p.setColor(Ui.STROKE);
        for (int i = 0; i < 4; i++) { float y = pt + (h - pt - pb) * i / 3f; c.drawLine(pl, y, w - pr, y, p); }
        int n = ys.length;
        float[] px = new float[n], py = new float[n];
        for (int i = 0; i < n; i++) {
            px[i] = pl + (w - pl - pr) * (n == 1 ? 0.5f : i / (float) (n - 1));
            py[i] = pt + (h - pt - pb) * (float) (1 - (ys[i] - lo) / (hi - lo));
        }
        c.save();
        c.clipRect(0, 0, w * reveal, h);
        Path line = new Path(), fill = new Path();
        line.moveTo(px[0], py[0]);
        fill.moveTo(px[0], h - pb);
        fill.lineTo(px[0], py[0]);
        for (int i = 1; i < n; i++) {
            float mx = (px[i - 1] + px[i]) / 2f;
            line.cubicTo(mx, py[i - 1], mx, py[i], px[i], py[i]);
            fill.cubicTo(mx, py[i - 1], mx, py[i], px[i], py[i]);
        }
        fill.lineTo(px[n - 1], h - pb);
        fill.close();
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, pt, 0, h - pb, (Ui.ACCENT & 0x00FFFFFF) | 0x66000000, Ui.ACCENT & 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawPath(fill, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(getContext(), 3));
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Ui.ACCENT);
        c.drawPath(line, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) {
            boolean last = i == n - 1;
            p.setColor(Ui.CARD);
            c.drawCircle(px[i], py[i], Ui.dp(getContext(), last ? 7 : 5), p);
            p.setColor(Ui.ACCENT);
            c.drawCircle(px[i], py[i], Ui.dp(getContext(), last ? 4 : 3), p);
        }
        c.restore();
        if (reveal > 0.95f) {
            String[] tl = new String[n];
            for (int i = 0; i < n; i++) tl[i] = Store.fmt(ys[i]) + (i == n - 1 ? " " + unit : "");
            labelPoints(c, px, py, tl, w, Ui.dp(getContext(), 12));
        }
        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(Ui.dp(getContext(), 11));
        p.setColor(Ui.DIM);
        if (xs.length > 0) {
            p.setTextAlign(Paint.Align.LEFT);
            c.drawText(xs[0], pl, h - Ui.dp(getContext(), 8), p);
            p.setTextAlign(Paint.Align.RIGHT);
            if (n > 1) c.drawText(xs[n - 1], w - pr, h - Ui.dp(getContext(), 8), p);
        }
    }
}
