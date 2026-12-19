package com.fitlife.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.fitlife.app.lift.RingView;
import com.fitlife.app.plan.Model;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class HomeActivity extends Activity {
    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Ui.init(this);
        build();
        FitWidget.update(this);
        if (getIntent().getBooleanExtra("start", false)) { getIntent().removeExtra("start"); startToday(); }
    }

    private Model.Workout todayPlan() {
        Map<Integer, Model.Workout> m = Model.parseGym(com.fitlife.app.plan.Store.textFor(this, -1, com.fitlife.app.plan.Store.TYPE_GYM));
        return m.get(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1);
    }

    private void open(Class<?> c) { startActivity(new Intent(this, c)); }

    private void startToday() {
        JSONObject db = com.fitlife.app.lift.Store.db(this);
        if (com.fitlife.app.lift.Store.active(db) == null) {
            Model.Workout w = todayPlan();
            com.fitlife.app.lift.Store.start(this, db, w == null ? "Тренировка" : w.subtitle, w == null ? new String[0] : w.ex.toArray(new String[0]));
        }
        open(com.fitlife.app.lift.WorkoutActivity.class);
    }

    private LinearLayout ringCol(double frac, String big, String small, String cap) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        RingView r = new RingView(this);
        c.addView(r, new LinearLayout.LayoutParams(Ui.dp(this, 92), Ui.dp(this, 92)));
        r.set((float) frac, big, small);
        c.addView(Ui.label(this, cap, 12, Ui.DIM, true), Ui.lp(this, 4));
        return c;
    }

    private TextView tile(String icon, String text) {
        TextView t = Ui.label(this, icon + "\n" + text, 12, Ui.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.shape(this, Ui.CARD, 18, Ui.STROKE));
        t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        Ui.press(t);
        return t;
    }

    private void build() {
        final String key = Store.today();
        double[] t = com.fitlife.app.food.Store.totals(com.fitlife.app.food.Store.day(com.fitlife.app.food.Store.db(this), key)), g = com.fitlife.app.food.Store.goals(this);
        int w = Store.water(this, key), wg = Store.waterGoal(this), cnt = Store.weekWorkouts(this), goal = Store.p(this).getInt("goal", 3);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        int idx = 0;

        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        LinearLayout hd = new LinearLayout(this);
        hd.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout hl = new LinearLayout(this);
        hl.setOrientation(LinearLayout.VERTICAL);
        hl.addView(Ui.label(this, h < 5 ? "Доброй ночи" : h < 12 ? "Доброе утро" : h < 18 ? "Добрый день" : "Добрый вечер", 28, Ui.WHITE, true));
        hl.addView(Ui.label(this, new SimpleDateFormat("EEEE, d MMMM", new Locale("ru")).format(new Date()), 13, Ui.DIM, false));
        hd.addView(hl, new LinearLayout.LayoutParams(0, -2, 1));
        TextView st = Ui.chip(this, "🔥 " + Store.streak(this), true);
        hd.addView(st);
        root.addView(hd);

        LinearLayout rings = Ui.card(this);
        rings.setOrientation(LinearLayout.HORIZONTAL);
        double left = g[0] - t[0];
        rings.addView(ringCol(t[0] / Math.max(1, g[0]), String.valueOf(Math.round(Math.abs(left))), left >= 0 ? "ккал ост." : "перебор", "Питание"), new LinearLayout.LayoutParams(0, -2, 1));
        rings.addView(ringCol(w / (double) Math.max(1, wg), Store.fmtL(w), "литра", "Вода"), new LinearLayout.LayoutParams(0, -2, 1));
        rings.addView(ringCol(cnt / (double) Math.max(1, goal), cnt + "/" + goal, "за неделю", "Тренировки"), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(rings, Ui.lp(this, 16));
        Ui.fadeIn(rings, idx++);
        rings.setOnClickListener(v -> open(com.fitlife.app.food.SettingsActivity.class));

        LinearLayout wc = Ui.card(this);
        wc.setOrientation(LinearLayout.HORIZONTAL);
        wc.setGravity(Gravity.CENTER_VERTICAL);
        wc.addView(Ui.label(this, "💧 " + w + " / " + wg + " мл", 15, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        final int[] add = {-250, 250, 500};
        for (final int a : add) {
            TextView c = Ui.chip(this, (a > 0 ? "+" : "−") + Math.abs(a), a > 0);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.leftMargin = Ui.dp(this, 6);
            wc.addView(c, p);
            c.setOnClickListener(v -> { Store.addWater(this, a); Ui.pop(c); build(); FitWidget.update(this); });
        }
        root.addView(wc, Ui.lp(this, 12));
        Ui.fadeIn(wc, idx++);

        // тренировка дня
        JSONObject db = com.fitlife.app.lift.Store.db(this);
        JSONObject act = com.fitlife.app.lift.Store.active(db);
        Model.Workout pw = todayPlan();
        LinearLayout pc = Ui.card(this);
        if (act != null) {
            pc.addView(Ui.label(this, "▶ Идёт тренировка", 13, Ui.ACCENT, true));
            pc.addView(Ui.label(this, act.optString("name"), 20, Ui.WHITE, true), Ui.lp(this, 4));
        } else if (pw != null) {
            pc.addView(Ui.label(this, "Сегодня по плану", 13, Ui.ACCENT, true));
            pc.addView(Ui.label(this, pw.emoji + " " + pw.subtitle, 20, Ui.WHITE, true), Ui.lp(this, 4));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < pw.ex.size(); i++) sb.append(i + 1).append(". ").append(pw.ex.get(i)).append(i < pw.ex.size() - 1 ? "\n" : "");
            pc.addView(Ui.label(this, sb.toString(), 13, Ui.DIM, false), Ui.lp(this, 6));
        } else {
            pc.addView(Ui.label(this, "🌿 Сегодня день отдыха", 18, Ui.WHITE, true));
            pc.addView(Ui.label(this, "Можно просто размяться или записать свободную тренировку.", 13, Ui.DIM, false), Ui.lp(this, 4));
        }
        Button go = Ui.button(this, act != null ? "Продолжить" : pw != null ? "▶ Начать тренировку" : "⚡ Свободная тренировка", Ui.ACCENT, Color.BLACK);
        pc.addView(go, Ui.lp(this, 12));
        go.setOnClickListener(v -> startToday());
        root.addView(pc, Ui.lp(this, 12));
        Ui.fadeIn(pc, idx++);

        // быстрые действия
        LinearLayout q = new LinearLayout(this);
        TextView[] tiles = {tile("🍽", "Еда"), tile("😴", "Сон"), tile("⚖", "Вес"), tile("📈", "Прогресс")};
        for (TextView tv : tiles) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.rightMargin = Ui.dp(this, 6);
            q.addView(tv, p);
        }
        root.addView(q, Ui.lp(this, 12));
        Ui.fadeIn(q, idx++);
        tiles[0].setOnClickListener(v -> startActivity(new Intent(this, com.fitlife.app.food.AddFoodActivity.class).putExtra("meal", com.fitlife.app.food.Store.mealNow()).putExtra("key", key)));
        tiles[1].setOnClickListener(v -> open(com.fitlife.app.food.SleepActivity.class));
        tiles[2].setOnClickListener(v -> open(BodyActivity.class));
        tiles[3].setOnClickListener(v -> open(com.fitlife.app.lift.ProgressActivity.class));

        JSONObject sl = com.fitlife.app.food.Store.sleep(this, key);
        LinearLayout sc = Ui.card(this);
        sc.setOrientation(LinearLayout.HORIZONTAL);
        sc.setGravity(Gravity.CENTER_VERTICAL);
        sc.addView(Ui.label(this, "😴  " + (sl == null ? "Сон не записан — нажмите" : "Сон: " + com.fitlife.app.food.Store.dur(com.fitlife.app.food.Store.sleepMin(sl))), 15, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        sc.addView(Ui.label(this, "›", 22, Ui.ACCENT, true));
        root.addView(sc, Ui.lp(this, 12));
        Ui.fadeIn(sc, idx++);
        sc.setOnClickListener(v -> open(com.fitlife.app.food.SleepActivity.class));
        setContentView(Nav.wrap(this, sv, 0));
    }
}
