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

    private void drawSets(Canvas c) {
        float w = getWidth(), h = getHeight(), pl = Ui.dp(getContext(), 12), pr = Ui.dp(getContext(), 20), pt = Ui.dp(getContext(), 30), pb = Ui.dp(getContext(), 30);
        int n = sets.length;
        p.setTextAlign(Paint.Align.CENTER);
        if (n == 0) { p.setColor(Ui.DIM); p.setTextSize(Ui.dp(getContext(), 14)); c.drawText("Пока нет данных", w / 2, h / 2, p); return; }
        double min = 1e18, max = -1e18;
        for (double[] s : sets) for (double v : s) { min = Math.min(min, v); max = Math.max(max, v); }
        if (max == min) { max += 1; min -= 1; }
        final double lo = min - (max - min) * 0.15, hi = max + (max - min) * 0.15;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Ui.dp(getContext(), 1));
        p.setColor(Ui.STROKE);
        for (int i = 0; i < 4; i++) { float y = pt + (h - pt - pb) * i / 3f; c.drawLine(pl, y, w - pr, y, p); }
        float[] px = new float[n], ym = new float[n];
        c.save();
        c.clipRect(0, 0, w * reveal, h);
        Path line = new Path();
        int acc = Ui.ACCENT & 0x00FFFFFF;
        for (int i = 0; i < n; i++) {
            px[i] = pl + (w - pl - pr) * (n == 1 ? 0.5f : i / (float) (n - 1));
            double mx = -1e18, mn = 1e18;
            for (double v : sets[i]) { mx = Math.max(mx, v); mn = Math.min(mn, v); }
            ym[i] = pt + (h - pt - pb) * (float) (1 - (mx - lo) / (hi - lo));
            float yMin = pt + (h - pt - pb) * (float) (1 - (mn - lo) / (hi - lo));
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Ui.dp(getContext(), 3)); p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(0x44000000 | acc);
            c.drawLine(px[i], ym[i], px[i], yMin, p);
            p.setStyle(Paint.Style.FILL);
            for (double v : sets[i]) {
                p.setColor(0xAA000000 | acc);
                c.drawCircle(px[i], pt + (h - pt - pb) * (float) (1 - (v - lo) / (hi - lo)), Ui.dp(getContext(), 4), p);
            }
            if (i == 0) line.moveTo(px[i], ym[i]);
            else { float mxp = (px[i - 1] + px[i]) / 2f; line.cubicTo(mxp, ym[i - 1], mxp, ym[i], px[i], ym[i]); }
        }
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Ui.dp(getContext(), 2)); p.setColor(Ui.ACCENT);
        c.drawPath(line, p);
        p.setStyle(Paint.Style.FILL);
        for (int i = 0; i < n; i++) { p.setColor(Ui.CARD); c.drawCircle(px[i], ym[i], Ui.dp(getContext(), 6), p); p.setColor(Ui.ACCENT); c.drawCircle(px[i], ym[i], Ui.dp(getContext(), 4), p); }
        c.restore();
        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(Ui.dp(getContext(), 11));
        p.setColor(Ui.DIM);
        p.setTextAlign(Paint.Align.LEFT);
        if (xs.length > 0) c.drawText(xs[0], pl, h - Ui.dp(getContext(), 8), p);
        p.setTextAlign(Paint.Align.RIGHT);
        if (n > 1 && xs.length > 1) c.drawText(xs[n - 1], w - pr, h - Ui.dp(getContext(), 8), p);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText("точки: все подходы · линия: максимум", pl, Ui.dp(getContext(), 14), p);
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
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(Ui.dp(getContext(), 13));
        p.setColor(Ui.WHITE);
        if (reveal > 0.95f) c.drawText(Store.fmt(ys[n - 1]) + " " + unit, Math.min(w - pr - Ui.dp(getContext(), 30), Math.max(pl + Ui.dp(getContext(), 30), px[n - 1])), py[n - 1] - Ui.dp(getContext(), 12), p);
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
