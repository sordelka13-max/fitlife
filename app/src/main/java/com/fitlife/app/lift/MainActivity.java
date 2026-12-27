package com.fitlife.app.lift;

import com.fitlife.app.R;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    @Override
    protected void onResume() {
        super.onResume();
        Ui.init(this);
        com.fitlife.app.FitWidget.update(this);
        build();
    }

    private void startWorkout(String name, String[] ex) {
        JSONObject d = Store.db(this);
        if (Store.active(d) == null) Store.start(this, d, name, ex);
        startActivity(new Intent(this, WorkoutActivity.class));
    }

    private void build() {
        final JSONObject d = Store.db(this);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        SimpleDateFormat df = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru"));
        root.addView(Ui.label(this, "Lift Log", 30, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));
        root.addView(Ui.label(this, df.format(new Date()), 13, Ui.DIM, false), Ui.lp(this, 8));
        int idx = 0;

        JSONObject act = Store.active(d);
        if (act != null) {
            Button cont = Ui.button(this, "▶ Продолжить: " + act.optString("name"), Ui.ACCENT, Color.BLACK);
            root.addView(cont, Ui.lp(this, 14));
            cont.setOnClickListener(v -> startActivity(new Intent(this, WorkoutActivity.class)));
            Ui.fadeIn(cont, idx++);
        }

        // неделя
        List<JSONObject> fin = Store.finished(d);
        long ws = Store.weekStart();
        int cnt = 0, sets = 0;
        double vol = 0;
        for (JSONObject s : fin) if (s.optLong("id") >= ws) { cnt++; sets += Store.sets(s); vol += Store.volume(s); }
        int goal = Store.p(this).getInt("goal", 3);
        LinearLayout wk = Ui.card(this);
        wk.setOrientation(LinearLayout.HORIZONTAL);
        wk.setGravity(Gravity.CENTER_VERTICAL);
        RingView ring = new RingView(this);
        wk.addView(ring, new LinearLayout.LayoutParams(Ui.dp(this, 100), Ui.dp(this, 100)));
        ring.set(cnt / (float) goal, cnt + "/" + goal, "тренировок");
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.setPadding(Ui.dp(this, 16), 0, 0, 0);
        tx.addView(Ui.label(this, "Эта неделя", 16, Ui.WHITE, true));
        tx.addView(Ui.label(this, "Объём: " + Store.fmt(Math.round(vol)) + " кг", 14, Ui.DIM, false), Ui.lp(this, 4));
        tx.addView(Ui.label(this, "Подходов: " + sets, 14, Ui.DIM, false), Ui.lp(this, 2));
        tx.addView(Ui.label(this, "Всего тренировок: " + fin.size(), 14, Ui.DIM, false), Ui.lp(this, 2));
        wk.addView(tx);
        root.addView(wk, Ui.lp(this, 14));
        Ui.fadeIn(wk, idx++);

        // быстрый старт: тренировки из программы зала
        LinearLayout qh = new LinearLayout(this);
        qh.setGravity(Gravity.CENTER_VERTICAL);
        qh.addView(Ui.label(this, "Начать тренировку", 16, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        TextView editProg = Ui.chip(this, "✎ Программа", false);
        qh.addView(editProg);
        root.addView(qh, Ui.lp(this, 20));
        editProg.setOnClickListener(v -> com.fitlife.app.ProgramActivity.open(this));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        hs.addView(chips);
        chips.addView(startCard("Без плана", "Свободная", "Добавляйте упражнения по ходу тренировки", new String[0]), cardLp());
        for (String[] t : program()) {
            String[] ex = t[2].split("\\|");
            StringBuilder pv = new StringBuilder();
            for (int i = 0; i < Math.min(3, ex.length); i++) pv.append(i > 0 ? " · " : "").append(ex[i]);
            chips.addView(startCard(t[0], t[1], ex.length + " упр.: " + pv + (ex.length > 3 ? "…" : ""), ex), cardLp());
        }
        root.addView(hs, Ui.lp(this, 8));

        // действия
        LinearLayout acts = new LinearLayout(this);
        Button pr = Ui.button(this, "Прогресс", Ui.SOFT, Ui.WHITE);
        Button st = Ui.button(this, "Настройки", Ui.SOFT, Ui.WHITE);
        acts.addView(pr, new LinearLayout.LayoutParams(0, -2, 1));
        acts.addView(st, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(acts, Ui.lp(this, 12));
        pr.setOnClickListener(v -> startActivity(new Intent(this, ProgressActivity.class)));
        st.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        Button ne = Ui.button(this, "＋ Своё упражнение", Ui.SOFT, Ui.WHITE);
        root.addView(ne, Ui.lp(this, 8));
        ne.setOnClickListener(v -> ExDialog.show(this, "", (nm, gr) -> {
            JSONObject d2 = Store.db(this);
            boolean has = false;
            for (String[] e : Store.library(d2)) if (e[0].equalsIgnoreCase(nm)) has = true;
            if (!has) Store.addCustom(this, d2, nm, gr);
            android.widget.Toast.makeText(this, "«" + nm + "» добавлено в список упражнений", android.widget.Toast.LENGTH_SHORT).show();
        }));

        // история
        root.addView(Ui.label(this, "История", 16, Ui.WHITE, true), Ui.lp(this, 20));
        if (fin.isEmpty()) root.addView(Ui.label(this, "Пока пусто. Начните первую тренировку: подходы, веса и повторения запишутся сами.", 13, Ui.DIM, false), Ui.lp(this, 8));
        SimpleDateFormat sd = new SimpleDateFormat("EEE, d MMM · HH:mm", new Locale("ru"));
        for (int i = 0; i < Math.min(30, fin.size()); i++) {
            final JSONObject s = fin.get(i);
            LinearLayout card = Ui.card(this);
            card.addView(Ui.label(this, s.optString("name"), 16, Ui.WHITE, true));
            long min = Math.max(1, (s.optLong("end") - s.optLong("id")) / 60000);
            card.addView(Ui.label(this, sd.format(new Date(s.optLong("id"))), 12, Ui.DIM, false), Ui.lp(this, 2));
            card.addView(Ui.label(this, Store.arr(s, "ex").length() + " упр. · " + Store.sets(s) + " подх. · " + Store.fmt(Math.round(Store.volume(s))) + " кг · " + min + " мин", 13, Ui.ACCENT, false), Ui.lp(this, 6));
            root.addView(card, Ui.lp(this, 10));
            Ui.fadeIn(card, idx++);
            card.setOnClickListener(v -> details(s));
            card.setOnLongClickListener(v -> {
                Ui.confirm(this, "Удалить тренировку?", "Удалить", () -> {
                    JSONArray a = Store.arr(d, "sessions");
                    for (int k = 0; k < a.length(); k++) if (a.optJSONObject(k) == s) { a.remove(k); break; }
                    Store.save(this, d);
                    build();
                });
                return true;
            });
        }
        setContentView(com.fitlife.app.Nav.wrap(this, sv, 2));
    }

    private static final String[] DOW = {"ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ"};

    /** Тренировки из программы зала, начиная с сегодняшнего дня: {день, название, упражнения через |}. */
    private List<String[]> program() {
        List<String[]> out = new java.util.ArrayList<>();
        String text = com.fitlife.app.plan.Store.textFor(this, 0, com.fitlife.app.plan.Store.TYPE_GYM);
        java.util.Map<Integer, com.fitlife.app.plan.Model.Workout> m = com.fitlife.app.plan.Model.parseGym(text);
        int today = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK) - 1;
        for (int k = 0; k < 7; k++) {
            int d = (today + k) % 7;
            com.fitlife.app.plan.Model.Workout w = m.get(d);
            if (w == null || w.ex.isEmpty()) continue;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < w.ex.size(); i++) sb.append(i > 0 ? "|" : "").append(w.ex.get(i));
            out.add(new String[]{DOW[d] + (k == 0 ? " · сегодня" : ""), w.subtitle, sb.toString()});
        }
        if (out.isEmpty()) for (String[] t : Store.TPL) out.add(new String[]{"Шаблон", t[0], t[1]});
        return out;
    }

    private LinearLayout startCard(String tag, final String name, String info, final String[] ex) {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.label(this, tag, 11, Ui.ACCENT, true));
        TextView nm = Ui.label(this, name, 16, Ui.WHITE, true);
        nm.setMaxLines(2);
        nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
        c.addView(nm, Ui.lp(this, 4));
        TextView inf = Ui.label(this, info, 12, Ui.DIM, false);
        inf.setMaxLines(3);
        inf.setEllipsize(android.text.TextUtils.TruncateAt.END);
        c.addView(inf, Ui.lp(this, 4));
        // пустое место прижимает кнопку к низу, поэтому все карточки одинаковые
        c.addView(new android.view.View(this), new LinearLayout.LayoutParams(-1, 0, 1));
        Button go = Ui.small(this, "Старт", Ui.ACCENT, Color.BLACK);
        c.addView(go, Ui.lp(this, 10));
        go.setOnClickListener(v -> startWorkout(name, ex));
        return c;
    }

    private LinearLayout.LayoutParams cardLp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(Ui.dp(this, 200), Ui.dp(this, 212));
        p.rightMargin = Ui.dp(this, 10);
        return p;
    }

    private LinearLayout.LayoutParams chipLp() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.rightMargin = Ui.dp(this, 8);
        return p;
    }

    private void details(JSONObject s) {
        ScrollView sv = new ScrollView(this);
        LinearLayout l = Ui.sheet(this);
        sv.addView(l);
        l.addView(Ui.label(this, s.optString("name"), 20, Ui.WHITE, true));
        JSONArray ea = Store.arr(s, "ex");
        for (int i = 0; i < ea.length(); i++) {
            JSONObject e = ea.optJSONObject(i);
            StringBuilder sb = new StringBuilder();
            JSONArray ss = Store.arr(e, "s");
            for (int j = 0; j < ss.length(); j++) {
                JSONObject t = ss.optJSONObject(j);
                sb.append(Store.fmt(t.optDouble("w"))).append("×").append(t.optInt("r")).append(t.optBoolean("pr") ? "" : "").append(j < ss.length() - 1 ? "   " : "");
            }
            l.addView(Ui.label(this, e.optString("n"), 15, Ui.WHITE, true), Ui.lp(this, 14));
            l.addView(Ui.label(this, sb.toString(), 14, Ui.ACCENT, false), Ui.lp(this, 2));
        }
        Ui.dialog(this, sv);
    }
}
