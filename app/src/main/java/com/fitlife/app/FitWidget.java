package com.fitlife.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.util.Calendar;

public class FitWidget extends AppWidgetProvider {
    static final String ACTION_WATER = "com.fitlife.app.WATER";
    static final int[] BTN = {R.id.f_b0, R.id.f_b1, R.id.f_b2, R.id.f_b3};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { update(c); }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_WATER.equals(i.getAction())) { Store.addWater(c, 250); update(c); }
        else if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction())) update(c);
    }

    private static void ring(Canvas cv, Paint p, float cx, float cy, double frac, String big, String cap, boolean over) {
        RectF r = new RectF(cx - 62, cy - 62, cx + 62, cy + 62);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(15); p.setStrokeCap(Paint.Cap.ROUND);
        p.setColor(Ui.SOFT);
        cv.drawArc(r, 0, 360, false, p);
        p.setColor(over ? 0xFFFF6B6B : Ui.ACCENT);
        if (frac > 0) cv.drawArc(r, -90, (float) (360 * Math.min(1, frac)), false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(big.length() > 4 ? 30 : 38);
        cv.drawText(big, cx, cy + 13, p);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Ui.DIM);
        p.setTextSize(24);
        cv.drawText(cap, cx, 196, p);
    }

    static Bitmap button(String text, boolean primary) {
        Bitmap b = Bitmap.createBitmap(220, 64, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(primary ? Ui.ACCENT : Ui.SOFT);
        cv.drawRoundRect(new RectF(0, 0, 220, 64), 32, 32, p);
        p.setColor(primary ? 0xFF000000 : Ui.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(28);
        cv.drawText(text, 110, 41, p);
        return b;
    }

    static Bitmap top(Context c) {
        String key = Store.today();
        double[] t = com.fitlife.app.food.Store.totals(com.fitlife.app.food.Store.day(com.fitlife.app.food.Store.db(c), key)), g = com.fitlife.app.food.Store.goals(c);
        int w = Store.water(c, key), wg = Store.waterGoal(c), cnt = Store.weekWorkouts(c), goal = Store.p(c).getInt("goal", 3);
        Bitmap b = Bitmap.createBitmap(880, 210, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        double left = g[0] - t[0];
        ring(cv, p, 80, 88, t[0] / Math.max(1, g[0]), String.valueOf(Math.round(Math.abs(left))), left >= 0 ? "осталось" : "перебор", left < 0);
        ring(cv, p, 250, 88, w / (double) Math.max(1, wg), Store.fmtL(w) + "л", "вода", false);
        ring(cv, p, 420, 88, cnt / (double) Math.max(1, goal), cnt + "/" + goal, "трен.", false);
        p.setTextAlign(Paint.Align.CENTER);
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(52);
        Icons.draw(cv, "flame", 600, 22, 68);
        cv.drawText(String.valueOf(Store.streak(c)), 750, 78, p);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(Ui.DIM);
        p.setTextSize(24);
        cv.drawText("дней подряд", 700, 108, p);
        int sm = com.fitlife.app.food.Store.sleepMin(com.fitlife.app.food.Store.sleep(c, key));
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setColor(Ui.WHITE);
        p.setTextSize(34);
        Icons.draw(cv, "moon", 596, 130, 48);
        cv.drawText(sm > 0 ? com.fitlife.app.food.Store.dur(sm) : "—", 760, 168, p);
        return b;
    }

    public static void update(Context c) {
        try {
            Ui.load(c);
            RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.fit_widget);
            rv.setInt(R.id.f_root, "setBackgroundResource", Ui.dark ? R.drawable.bg_widget : R.drawable.bg_widget_light);
            rv.setImageViewBitmap(R.id.f_top, top(c));
            int fl = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
            rv.setOnClickPendingIntent(R.id.f_root, PendingIntent.getActivity(c, 1, new Intent(c, HomeActivity.class), fl));
            String[] names = {"▶ Трен.", "＋ Еда", "+250", "Сон"};
            for (int i = 0; i < 4; i++) rv.setImageViewBitmap(BTN[i], button(names[i], i == 0));
            rv.setOnClickPendingIntent(BTN[0], PendingIntent.getActivity(c, 2, new Intent(c, HomeActivity.class).putExtra("start", true).setData(Uri.parse("fitlife://start")), fl));
            rv.setOnClickPendingIntent(BTN[1], PendingIntent.getActivity(c, 3, new Intent(c, com.fitlife.app.food.AddFoodActivity.class)
                    .putExtra("meal", com.fitlife.app.food.Store.mealNow()).putExtra("key", Store.today()), fl));
            rv.setOnClickPendingIntent(BTN[2], PendingIntent.getBroadcast(c, 4, new Intent(c, FitWidget.class).setAction(ACTION_WATER).setData(Uri.parse("fitlife://water")), fl));
            rv.setOnClickPendingIntent(BTN[3], PendingIntent.getActivity(c, 5, new Intent(c, com.fitlife.app.food.SleepActivity.class), fl));
            AppWidgetManager am = AppWidgetManager.getInstance(c);
            for (int id : am.getAppWidgetIds(new ComponentName(c, FitWidget.class))) am.updateAppWidget(id, rv);
        } catch (Exception ignored) { }
    }
}
