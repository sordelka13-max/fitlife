package com.fitlife.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** Иконки, нарисованные кодом: градиенты и блики вместо эмодзи. */
public final class Icons {
    private static Paint g(float y0, float y1, int a, int b) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, y0, 0, y1, a, b, Shader.TileMode.CLAMP));
        return p;
    }

    private static Paint s(int c) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(c); return p; }

    private static Paint st(int c, float w) {
        Paint p = s(c);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); p.setStrokeCap(Paint.Cap.ROUND);
        return p;
    }

    public static void draw(Canvas c, String n, float x, float y, float w) {
        switch (n) {
            case "flame": {
                Path p = new Path();
                p.moveTo(x + .52f * w, y + .03f * w);
                p.cubicTo(x + .66f * w, y + .26f * w, x + .90f * w, y + .38f * w, x + .86f * w, y + .66f * w);
                p.cubicTo(x + .82f * w, y + .92f * w, x + .18f * w, y + .92f * w, x + .14f * w, y + .64f * w);
                p.cubicTo(x + .12f * w, y + .46f * w, x + .28f * w, y + .36f * w, x + .34f * w, y + .18f * w);
                p.cubicTo(x + .42f * w, y + .30f * w, x + .46f * w, y + .12f * w, x + .52f * w, y + .03f * w);
                c.drawPath(p, g(y, y + w, 0xFFFFE066, 0xFFFF5A1F));
                c.drawOval(new RectF(x + .34f * w, y + .56f * w, x + .66f * w, y + .88f * w), s(0xAAFFF3B0));
                break;
            }
            case "drop": {
                Path p = new Path();
                p.moveTo(x + .5f * w, y + .04f * w);
                p.cubicTo(x + .74f * w, y + .34f * w, x + .86f * w, y + .50f * w, x + .86f * w, y + .64f * w);
                p.cubicTo(x + .86f * w, y + .88f * w, x + .14f * w, y + .88f * w, x + .14f * w, y + .64f * w);
                p.cubicTo(x + .14f * w, y + .50f * w, x + .26f * w, y + .34f * w, x + .5f * w, y + .04f * w);
                c.drawPath(p, g(y, y + w, 0xFF8EE0FF, 0xFF2563EB));
                c.drawOval(new RectF(x + .28f * w, y + .52f * w, x + .40f * w, y + .72f * w), s(0x88FFFFFF));
                break;
            }
            case "moon": {
                Path a = new Path(), b = new Path();
                a.addCircle(x + .5f * w, y + .5f * w, .40f * w, Path.Direction.CW);
                b.addCircle(x + .68f * w, y + .38f * w, .34f * w, Path.Direction.CW);
                a.op(b, Path.Op.DIFFERENCE);
                c.drawPath(a, g(y, y + w, 0xFFFFF1A8, 0xFFF5A623));
                c.drawCircle(x + .78f * w, y + .68f * w, .05f * w, s(0xFFFFF1A8));
                c.drawCircle(x + .64f * w, y + .18f * w, .035f * w, s(0xFFFFF1A8));
                break;
            }
            case "dumbbell": {
                Paint m = g(y, y + w, 0xFFE5E7EB, 0xFF6B7280), d = g(y, y + w, 0xFF9CA3AF, 0xFF374151);
                c.drawRoundRect(new RectF(x + .22f * w, y + .44f * w, x + .78f * w, y + .56f * w), w * .05f, w * .05f, m);
                c.drawRoundRect(new RectF(x + .08f * w, y + .26f * w, x + .26f * w, y + .74f * w), w * .06f, w * .06f, d);
                c.drawRoundRect(new RectF(x + .74f * w, y + .26f * w, x + .92f * w, y + .74f * w), w * .06f, w * .06f, d);
                c.drawRoundRect(new RectF(x + .0f * w, y + .36f * w, x + .10f * w, y + .64f * w), w * .04f, w * .04f, m);
                c.drawRoundRect(new RectF(x + .90f * w, y + .36f * w, x + 1f * w, y + .64f * w), w * .04f, w * .04f, m);
                break;
            }
            case "plate": {
                c.drawCircle(x + .5f * w, y + .5f * w, .42f * w, g(y, y + w, 0xFFFFFFFF, 0xFFB8C0CC));
                c.drawCircle(x + .5f * w, y + .5f * w, .28f * w, g(y, y + w, 0xFFE9EDF3, 0xFFFFFFFF));
                c.drawRoundRect(new RectF(x + .02f * w, y + .18f * w, x + .08f * w, y + .84f * w), w * .03f, w * .03f, s(0xFF9CA3AF));
                c.drawRoundRect(new RectF(x + .92f * w, y + .18f * w, x + .98f * w, y + .84f * w), w * .03f, w * .03f, s(0xFF9CA3AF));
                break;
            }
            case "bowl": {
                Path p = new Path();
                p.moveTo(x + .08f * w, y + .45f * w);
                p.lineTo(x + .92f * w, y + .45f * w);
                p.cubicTo(x + .90f * w, y + .80f * w, x + .70f * w, y + .90f * w, x + .5f * w, y + .90f * w);
                p.cubicTo(x + .30f * w, y + .90f * w, x + .10f * w, y + .80f * w, x + .08f * w, y + .45f * w);
                c.drawPath(p, g(y, y + w, 0xFFFF9F68, 0xFFE0532B));
                c.drawLine(x + .3f * w, y + .12f * w, x + .3f * w, y + .34f * w, st(0x88FFFFFF, w * .05f));
                c.drawLine(x + .5f * w, y + .08f * w, x + .5f * w, y + .34f * w, st(0x88FFFFFF, w * .05f));
                c.drawLine(x + .7f * w, y + .12f * w, x + .7f * w, y + .34f * w, st(0x88FFFFFF, w * .05f));
                break;
            }
            case "apple": {
                c.drawCircle(x + .5f * w, y + .56f * w, .36f * w, g(y, y + w, 0xFFFF7A7A, 0xFFD62828));
                c.drawOval(new RectF(x + .5f * w, y + .08f * w, x + .76f * w, y + .26f * w), g(y, y + w, 0xFF8BE36B, 0xFF2E9B3F));
                c.drawOval(new RectF(x + .24f * w, y + .40f * w, x + .36f * w, y + .56f * w), s(0x66FFFFFF));
                break;
            }
            case "sun": {
                for (int i = 0; i < 8; i++) {
                    c.save();
                    c.rotate(i * 45, x + .5f * w, y + .5f * w);
                    c.drawLine(x + .5f * w, y + .04f * w, x + .5f * w, y + .16f * w, st(0xFFFFC233, w * .07f));
                    c.restore();
                }
                c.drawCircle(x + .5f * w, y + .5f * w, .26f * w, g(y, y + w, 0xFFFFE680, 0xFFFF9F1A));
                break;
            }
            case "home": {
                Path p = new Path();
                p.moveTo(x + .5f * w, y + .08f * w);
                p.lineTo(x + .94f * w, y + .48f * w);
                p.lineTo(x + .82f * w, y + .48f * w);
                p.lineTo(x + .82f * w, y + .90f * w);
                p.lineTo(x + .18f * w, y + .90f * w);
                p.lineTo(x + .18f * w, y + .48f * w);
                p.lineTo(x + .06f * w, y + .48f * w);
                p.close();
                c.drawPath(p, g(y, y + w, 0xFF8AF0FF, 0xFF2A9DF4));
                c.drawRoundRect(new RectF(x + .42f * w, y + .60f * w, x + .58f * w, y + .90f * w), w * .03f, w * .03f, s(0xFF0E3A5C));
                break;
            }
            case "grid": {
                Paint m = g(y, y + w, 0xFFB9A8FF, 0xFF6C4DF5);
                c.drawRoundRect(new RectF(x + .08f * w, y + .08f * w, x + .46f * w, y + .46f * w), w * .1f, w * .1f, m);
                c.drawRoundRect(new RectF(x + .54f * w, y + .08f * w, x + .92f * w, y + .46f * w), w * .1f, w * .1f, m);
                c.drawRoundRect(new RectF(x + .08f * w, y + .54f * w, x + .46f * w, y + .92f * w), w * .1f, w * .1f, m);
                c.drawRoundRect(new RectF(x + .54f * w, y + .54f * w, x + .92f * w, y + .92f * w), w * .1f, w * .1f, m);
                break;
            }
            case "scale": {
                c.drawRoundRect(new RectF(x + .10f * w, y + .10f * w, x + .90f * w, y + .90f * w), w * .18f, w * .18f, g(y, y + w, 0xFFF1F5F9, 0xFF94A3B8));
                RectF r = new RectF(x + .28f * w, y + .22f * w, x + .72f * w, y + .66f * w);
                c.drawArc(r, 200, 140, false, st(0xFFEF4444, w * .08f));
                c.drawLine(x + .5f * w, y + .46f * w, x + .62f * w, y + .30f * w, st(0xFF1E293B, w * .05f));
                break;
            }
            case "chart": {
                c.drawRoundRect(new RectF(x + .08f * w, y + .52f * w, x + .30f * w, y + .92f * w), w * .06f, w * .06f, g(y, y + w, 0xFF7CF7A8, 0xFF16A34A));
                c.drawRoundRect(new RectF(x + .39f * w, y + .30f * w, x + .61f * w, y + .92f * w), w * .06f, w * .06f, g(y, y + w, 0xFF7CF7A8, 0xFF16A34A));
                c.drawRoundRect(new RectF(x + .70f * w, y + .08f * w, x + .92f * w, y + .92f * w), w * .06f, w * .06f, g(y, y + w, 0xFF7CF7A8, 0xFF16A34A));
                break;
            }
            case "trophy": {
                Path p = new Path();
                p.moveTo(x + .24f * w, y + .10f * w);
                p.lineTo(x + .76f * w, y + .10f * w);
                p.cubicTo(x + .76f * w, y + .50f * w, x + .66f * w, y + .62f * w, x + .5f * w, y + .64f * w);
                p.cubicTo(x + .34f * w, y + .62f * w, x + .24f * w, y + .50f * w, x + .24f * w, y + .10f * w);
                c.drawPath(p, g(y, y + w, 0xFFFFE680, 0xFFE59A00));
                c.drawArc(new RectF(x + .04f * w, y + .14f * w, x + .30f * w, y + .44f * w), 90, 180, false, st(0xFFE59A00, w * .06f));
                c.drawArc(new RectF(x + .70f * w, y + .14f * w, x + .96f * w, y + .44f * w), -90, 180, false, st(0xFFE59A00, w * .06f));
                c.drawRect(x + .45f * w, y + .64f * w, x + .55f * w, y + .78f * w, s(0xFFE59A00));
                c.drawRoundRect(new RectF(x + .28f * w, y + .78f * w, x + .72f * w, y + .90f * w), w * .04f, w * .04f, g(y, y + w, 0xFFFFD25E, 0xFFB87400));
                break;
            }
            case "coin": {
                c.drawCircle(x + .5f * w, y + .5f * w, .44f * w, g(y, y + w, 0xFFFFE680, 0xFFE59A00));
                c.drawCircle(x + .5f * w, y + .5f * w, .32f * w, st(0xFFB87400, w * .05f));
                Path p = new Path();
                for (int i = 0; i < 5; i++) {
                    double a1 = -Math.PI / 2 + i * 2 * Math.PI / 5, a2 = a1 + Math.PI / 5;
                    float cx = x + .5f * w, cy = y + .52f * w;
                    if (i == 0) p.moveTo(cx + (float) Math.cos(a1) * .18f * w, cy + (float) Math.sin(a1) * .18f * w);
                    else p.lineTo(cx + (float) Math.cos(a1) * .18f * w, cy + (float) Math.sin(a1) * .18f * w);
                    p.lineTo(cx + (float) Math.cos(a2) * .08f * w, cy + (float) Math.sin(a2) * .08f * w);
                }
                p.close();
                c.drawPath(p, s(0xFFB87400));
                break;
            }
            case "users": {
                c.drawCircle(x + .35f * w, y + .32f * w, .16f * w, g(y, y + w, 0xFF9CE7FF, 0xFF3B82F6));
                c.drawCircle(x + .68f * w, y + .36f * w, .14f * w, g(y, y + w, 0xFFFFC6E0, 0xFFEC4899));
                c.drawArc(new RectF(x + .08f * w, y + .52f * w, x + .62f * w, y + 1.1f * w), 180, 180, true, g(y, y + w, 0xFF9CE7FF, 0xFF3B82F6));
                c.drawArc(new RectF(x + .50f * w, y + .56f * w, x + .98f * w, y + 1.1f * w), 180, 180, true, g(y, y + w, 0xFFFFC6E0, 0xFFEC4899));
                break;
            }
            default: {
                Paint pw = g(y, y + w, 0xFFFFB066, 0xFFE0532B);
                c.drawOval(new RectF(x + .26f * w, y + .50f * w, x + .74f * w, y + .90f * w), pw);
                c.drawOval(new RectF(x + .08f * w, y + .34f * w, x + .30f * w, y + .58f * w), pw);
                c.drawOval(new RectF(x + .30f * w, y + .12f * w, x + .50f * w, y + .38f * w), pw);
                c.drawOval(new RectF(x + .50f * w, y + .12f * w, x + .70f * w, y + .38f * w), pw);
                c.drawOval(new RectF(x + .70f * w, y + .34f * w, x + .92f * w, y + .58f * w), pw);
            }
        }
    }

    public static Bitmap bitmap(String n, int px) {
        Bitmap b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
        draw(new Canvas(b), n, 0, 0, px);
        return b;
    }

    public static View view(Context ctx, final String name, int dp) {
        final int px = Ui.dp(ctx, dp);
        View v = new View(ctx) {
            @Override protected void onDraw(Canvas c) { Icons.draw(c, name, 0, 0, Math.min(getWidth(), getHeight())); }
        };
        v.setLayoutParams(new android.widget.LinearLayout.LayoutParams(px, px));
        return v;
    }
}
