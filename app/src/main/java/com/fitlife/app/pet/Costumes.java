package com.fitlife.app.pet;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

final class Costumes {
    private static Paint f(int c) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(c); return p; }

    private static Paint l(int c, float w) {
        Paint p = f(c);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); p.setStrokeCap(Paint.Cap.ROUND);
        return p;
    }

    private static Paint g(float y0, float y1, int a, int b) {
        Paint p = f(0xFFFFFFFF);
        p.setShader(new LinearGradient(0, y0, 0, y1, a, b, Shader.TileMode.CLAMP));
        return p;
    }

    static void draw(Canvas c, String id, float cx, float cy, float u, float by, float r, int mood) {
        float ey = by - 0.02f * u, top = by - r;
        switch (id) {
            case "streamer": {
                c.drawRoundRect(new RectF(cx - 0.30f * u, top - 0.06f * u, cx + 0.30f * u, top + 0.10f * u), 0.06f * u, 0.06f * u, f(0xFF1E3A8A));
                c.drawRoundRect(new RectF(cx + 0.20f * u, top + 0.04f * u, cx + 0.42f * u, top + 0.10f * u), 0.03f * u, 0.03f * u, f(0xFF1E3A8A));
                c.drawRoundRect(new RectF(cx - 0.23f * u, ey - 0.05f * u, cx - 0.03f * u, ey + 0.05f * u), 0.03f * u, 0.03f * u, f(0xFF111111));
                c.drawRoundRect(new RectF(cx + 0.03f * u, ey - 0.05f * u, cx + 0.23f * u, ey + 0.05f * u), 0.03f * u, 0.03f * u, f(0xFF111111));
                c.drawLine(cx - 0.03f * u, ey, cx + 0.03f * u, ey, l(0xFF111111, 0.02f * u));
                c.drawArc(new RectF(cx - 0.20f * u, by + 0.10f * u, cx + 0.20f * u, by + 0.40f * u), 20, 140, false, l(0xFFFFC233, 0.025f * u));
                c.drawCircle(cx, by + 0.34f * u, 0.035f * u, f(0xFFFFC233));
                break;
            }
            case "cabbage": {
                c.drawOval(new RectF(cx - 0.34f * u, top - 0.14f * u, cx + 0.34f * u, top + 0.12f * u), g(top - 0.14f * u, top + 0.12f * u, 0xFFB6F27A, 0xFF4CAF3D));
                c.drawArc(new RectF(cx - 0.22f * u, top - 0.10f * u, cx + 0.22f * u, top + 0.08f * u), 190, 160, false, l(0xFF2E7D32, 0.018f * u));
                c.drawLine(cx, top - 0.12f * u, cx, top + 0.08f * u, l(0xFF2E7D32, 0.018f * u));
                break;
            }
            case "gym": {
                c.drawRoundRect(new RectF(cx - 0.31f * u, top + 0.02f * u, cx + 0.31f * u, top + 0.10f * u), 0.03f * u, 0.03f * u, f(0xFFE53935));
                c.drawOval(new RectF(cx + 0.28f * u, top - 0.02f * u, cx + 0.40f * u, top + 0.12f * u), f(0xFFE53935));
                c.drawRoundRect(new RectF(cx - 0.18f * u, by + 0.30f * u, cx + 0.18f * u, by + 0.34f * u), 0.02f * u, 0.02f * u, f(0xFF9CA3AF));
                c.drawCircle(cx - 0.20f * u, by + 0.32f * u, 0.05f * u, f(0xFF374151));
                c.drawCircle(cx + 0.20f * u, by + 0.32f * u, 0.05f * u, f(0xFF374151));
                break;
            }
            case "chef": {
                c.drawRoundRect(new RectF(cx - 0.20f * u, top - 0.02f * u, cx + 0.20f * u, top + 0.10f * u), 0.02f * u, 0.02f * u, f(0xFFFFFFFF));
                c.drawCircle(cx - 0.14f * u, top - 0.06f * u, 0.11f * u, f(0xFFFFFFFF));
                c.drawCircle(cx, top - 0.12f * u, 0.13f * u, f(0xFFFFFFFF));
                c.drawCircle(cx + 0.14f * u, top - 0.06f * u, 0.11f * u, f(0xFFFFFFFF));
                Path m = new Path();
                m.moveTo(cx, ey + 0.10f * u);
                m.cubicTo(cx - 0.05f * u, ey + 0.05f * u, cx - 0.14f * u, ey + 0.06f * u, cx - 0.17f * u, ey + 0.12f * u);
                m.cubicTo(cx - 0.10f * u, ey + 0.13f * u, cx - 0.04f * u, ey + 0.14f * u, cx, ey + 0.12f * u);
                m.cubicTo(cx + 0.04f * u, ey + 0.14f * u, cx + 0.10f * u, ey + 0.13f * u, cx + 0.17f * u, ey + 0.12f * u);
                m.cubicTo(cx + 0.14f * u, ey + 0.06f * u, cx + 0.05f * u, ey + 0.05f * u, cx, ey + 0.10f * u);
                c.drawPath(m, f(0xFF3B2A1A));
                break;
            }
            case "pirate": {
                c.drawRoundRect(new RectF(cx - 0.31f * u, top - 0.02f * u, cx + 0.31f * u, top + 0.12f * u), 0.05f * u, 0.05f * u, f(0xFFB71C1C));
                for (int i = -2; i <= 2; i++) c.drawCircle(cx + i * 0.11f * u, top + 0.05f * u, 0.014f * u, f(0xFFFFFFFF));
                c.drawLine(cx - 0.32f * u, ey - 0.10f * u, cx + 0.12f * u, ey - 0.02f * u, l(0xFF111111, 0.012f * u));
                c.drawOval(new RectF(cx - 0.21f * u, ey - 0.08f * u, cx - 0.05f * u, ey + 0.08f * u), f(0xFF111111));
                break;
            }
            case "astro": {
                c.drawCircle(cx, by - 0.02f * u, 0.46f * u, f(0x2266CCFF));
                c.drawCircle(cx, by - 0.02f * u, 0.46f * u, l(0xAAE0F2FE, 0.03f * u));
                c.drawArc(new RectF(cx - 0.32f * u, by - 0.34f * u, cx - 0.06f * u, by - 0.10f * u), 200, 60, false, l(0xBBFFFFFF, 0.025f * u));
                c.drawRoundRect(new RectF(cx - 0.30f * u, by + 0.40f * u, cx + 0.30f * u, by + 0.48f * u), 0.04f * u, 0.04f * u, f(0xFFE5E7EB));
                break;
            }
            case "ninja": {
                c.drawRoundRect(new RectF(cx - 0.31f * u, ey - 0.15f * u, cx + 0.31f * u, ey - 0.07f * u), 0.03f * u, 0.03f * u, f(0xFF1F2937));
                c.drawRoundRect(new RectF(cx - 0.07f * u, ey - 0.155f * u, cx + 0.07f * u, ey - 0.065f * u), 0.02f * u, 0.02f * u, f(0xFFCBD5E1));
                c.drawArc(new RectF(cx - 0.34f * u, ey + 0.04f * u, cx + 0.34f * u, ey + 0.52f * u), 20, 140, true, f(0xFF1F2937));
                break;
            }
            case "king": {
                Path k = new Path();
                k.moveTo(cx - 0.22f * u, top + 0.04f * u);
                k.lineTo(cx - 0.24f * u, top - 0.16f * u);
                k.lineTo(cx - 0.11f * u, top - 0.06f * u);
                k.lineTo(cx, top - 0.20f * u);
                k.lineTo(cx + 0.11f * u, top - 0.06f * u);
                k.lineTo(cx + 0.24f * u, top - 0.16f * u);
                k.lineTo(cx + 0.22f * u, top + 0.04f * u);
                k.close();
                c.drawPath(k, g(top - 0.2f * u, top + 0.04f * u, 0xFFFFE680, 0xFFE59A00));
                c.drawCircle(cx, top - 0.01f * u, 0.022f * u, f(0xFFE11D48));
                c.drawCircle(cx - 0.10f * u, top - 0.01f * u, 0.016f * u, f(0xFF2563EB));
                c.drawCircle(cx + 0.10f * u, top - 0.01f * u, 0.016f * u, f(0xFF16A34A));
                break;
            }
            default:
        }
    }
}
