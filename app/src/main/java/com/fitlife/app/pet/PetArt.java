package com.fitlife.app.pet;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/** Огненный питомец: рисуется кодом, настроение и образ меняют внешний вид. */
public final class PetArt {
    // настроения: 0 обычный, 1 радость, 2 грусть, 3 сон, 4 удивление, 5 силач, 6 любовь
    private static Paint fill(int c) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(c); return p; }

    private static Paint line(int c, float w) {
        Paint p = fill(c);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); p.setStrokeCap(Paint.Cap.ROUND);
        return p;
    }

    public static void draw(Canvas c, float cx, float cy, float u, int mood, float t, String skin, float jump, Bitmap custom) {
        cy += (float) Math.sin(t * 2 * Math.PI) * 0.015f * u - jump * 0.18f * u;
        if ("custom".equals(skin) && custom != null) {
            float s = u * 0.95f;
            c.drawBitmap(custom, null, new RectF(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2), null);
            return;
        }
        Paint p = fill(0xFFFFFFFF);
        float sway = (float) Math.sin(t * 4 * Math.PI) * 0.035f * u, r = 0.36f * u, by = cy + 0.08f * u, tip = cy - 0.52f * u;
        p.setShader(new RadialGradient(cx, by, u * 0.7f, mood == 2 ? 0x555B6EE1 : 0x55FF8A00, 0x00FF8A00, Shader.TileMode.CLAMP));
        c.drawCircle(cx, by, u * 0.7f, p);
        // руки
        Paint arm = fill(mood == 2 ? 0xFF7C8CF0 : 0xFFFF8A1F);
        if (mood == 5) {
            c.drawOval(new RectF(cx - r - 0.12f * u, by - 0.28f * u, cx - r + 0.06f * u, by - 0.04f * u), arm);
            c.drawOval(new RectF(cx + r - 0.06f * u, by - 0.28f * u, cx + r + 0.12f * u, by - 0.04f * u), arm);
        } else {
            c.drawOval(new RectF(cx - r - 0.10f * u, by + 0.02f * u, cx - r + 0.06f * u, by + 0.20f * u), arm);
            c.drawOval(new RectF(cx + r - 0.06f * u, by + 0.02f * u, cx + r + 0.10f * u, by + 0.20f * u), arm);
        }
        // тело-пламя
        Path b = new Path();
        b.moveTo(cx + sway, tip);
        b.cubicTo(cx + 0.10f * u + sway, cy - 0.30f * u, cx + r, by - 0.22f * u, cx + r, by);
        b.cubicTo(cx + r, by + r * 1.05f, cx - r, by + r * 1.05f, cx - r, by);
        b.cubicTo(cx - r, by - 0.22f * u, cx - 0.10f * u + sway, cy - 0.30f * u, cx + sway, tip);
        b.close();
        p = fill(0xFFFFFFFF);
        p.setShader(new LinearGradient(cx, tip, cx, by + r, mood == 2 ? 0xFFB8C6FF : 0xFFFFE066, mood == 2 ? 0xFF5B6EE1 : 0xFFFF6A00, Shader.TileMode.CLAMP));
        c.drawPath(b, p);
        c.drawOval(new RectF(cx - 0.2f * u, by + 0.04f * u, cx + 0.2f * u, by + 0.3f * u), fill(0x55FFFFFF));
        // лицо
        float ex = 0.13f * u, ey = by - 0.02f * u, er = 0.07f * u;
        boolean blink = (t * 3) % 1f > 0.95f;
        Paint ink = line(0xFF3B1D0A, 0.028f * u), dark = fill(0xFF2B1408), white = fill(0xFFFFFFFF);
        for (int i = -1; i <= 1; i += 2) {
            float x = cx + i * ex;
            if (mood == 3 || blink) {
                c.drawArc(new RectF(x - er, ey - er * 0.5f, x + er, ey + er * 0.7f), 20, 140, false, ink);
            } else if (mood == 1 || mood == 5) {
                c.drawArc(new RectF(x - er, ey - er * 0.3f, x + er, ey + er * 1.1f), 200, 140, false, ink);
            } else if (mood == 6) {
                c.drawCircle(x - er * 0.3f, ey, er * 0.55f, fill(0xFFE11D48));
                c.drawCircle(x + er * 0.3f, ey, er * 0.55f, fill(0xFFE11D48));
                c.drawCircle(x, ey + er * 0.4f, er * 0.5f, fill(0xFFE11D48));
            } else {
                float rr = mood == 4 ? er * 1.25f : er;
                c.drawCircle(x, ey, rr, white);
                c.drawCircle(x + (mood == 2 ? 0 : 0.01f * u), ey + (mood == 2 ? 0.02f * u : 0), rr * 0.5f, dark);
                if (mood == 2) c.drawLine(x - er, ey - er * 1.5f + i * 0.0f, x + er, ey - er * 1.1f, ink);
            }
        }
        c.drawOval(new RectF(cx - 0.27f * u, ey + 0.05f * u, cx - 0.19f * u, ey + 0.10f * u), fill(0x66FF5C8A));
        c.drawOval(new RectF(cx + 0.19f * u, ey + 0.05f * u, cx + 0.27f * u, ey + 0.10f * u), fill(0x66FF5C8A));
        float my = ey + 0.13f * u;
        if (mood == 4) c.drawOval(new RectF(cx - 0.035f * u, my, cx + 0.035f * u, my + 0.07f * u), dark);
        else if (mood == 2) c.drawArc(new RectF(cx - 0.06f * u, my, cx + 0.06f * u, my + 0.07f * u), 200, 140, false, ink);
        else if (mood == 1 || mood == 5 || mood == 6) c.drawArc(new RectF(cx - 0.08f * u, my - 0.05f * u, cx + 0.08f * u, my + 0.08f * u), 0, 180, true, dark);
        else if (mood == 3) c.drawLine(cx - 0.03f * u, my + 0.02f * u, cx + 0.03f * u, my + 0.02f * u, ink);
        else c.drawArc(new RectF(cx - 0.06f * u, my - 0.04f * u, cx + 0.06f * u, my + 0.06f * u), 20, 140, false, ink);
        Costumes.draw(c, skin, cx, cy, u, by, r, mood);
    }
}
