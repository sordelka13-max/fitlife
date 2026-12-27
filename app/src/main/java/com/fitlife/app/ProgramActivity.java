package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.fitlife.app.plan.Model;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Визуальный редактор программы зала: дни недели, тренировка на день, упражнения. Хранится в том же формате, что читают виджеты. */
public class ProgramActivity extends Activity {
    private static final String[] SHORT = {"ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ"};
    private static final String[] FULL = {"Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"};
    private static final int[] ORDER = {1, 2, 3, 4, 5, 6, 0};
    private static final String[] EMOJI = {"", "💪", "🔥", "🏆", "🦵", "⚡", "🎯", "🧘"};
    private static final int RED = 0xFFFF453A;

    private static class WDay {
        String name = "";
        String emoji = "";
        List<String> ex = new ArrayList<>();
    }

    private com.fitlife.app.plan.Store.Schedule sch;
    private String schName = "Зал";
    private final Map<Integer, WDay> days = new LinkedHashMap<>();
    private int sel;
    private boolean dirty;
    private ScrollView scroll;

    /** Открывает редактор для первого расписания зала (если его нет, создаст новое при сохранении). */
    public static void open(Context c) {
        String gid = null;
        for (com.fitlife.app.plan.Store.Schedule s : com.fitlife.app.plan.Store.all(c)) {
            if (com.fitlife.app.plan.Store.TYPE_GYM.equals(s.type)) { gid = s.id; break; }
        }
        Intent it = new Intent(c, ProgramActivity.class);
        if (gid != null) it.putExtra("id", gid);
        c.startActivity(it);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        String id = getIntent().getStringExtra("id");
        String text = "";
        if (id != null) sch = com.fitlife.app.plan.Store.get(this, id);
        if (sch != null) {
            schName = sch.name;
            text = sch.text;
        } else {
            schName = "Новый зал";
        }
        for (Map.Entry<Integer, Model.Workout> e : Model.parseGym(text).entrySet()) {
            WDay w = new WDay();
            w.name = e.getValue().subtitle == null ? "" : e.getValue().subtitle;
            w.emoji = e.getValue().emoji == null ? "" : e.getValue().emoji;
            w.ex.addAll(e.getValue().ex);
            days.put(e.getKey(), w);
        }
        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;
        sel = (days.isEmpty() || days.containsKey(today)) ? today : days.keySet().iterator().next();
        build();
    }

    private void watch(EditText et, final Consumer<String> cb) {
        et.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int bf, int c) { cb.accept(s.toString()); dirty = true; }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void build() {
        final int keep = scroll == null ? 0 : scroll.getScrollY();
        scroll = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        scroll.addView(root);
        int idx = 0;
        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;

        root.addView(Ui.label(this, "Программа зала", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));
        root.addView(Ui.label(this, "Выберите день и соберите тренировку из упражнений. Виджеты и кнопки «Начать тренировку» берут данные отсюда.", 13, Ui.DIM, false), Ui.lp(this, 8));

        LinearLayout nc = Ui.card(this);
        nc.addView(Ui.label(this, "Название расписания", 12, Ui.DIM, true));
        EditText nameEt = Ui.edit(this, schName, false);
        nc.addView(nameEt, Ui.lp(this, 6));
        watch(nameEt, s1 -> schName = s1);
        root.addView(nc, Ui.lp(this, 14));

        // дни недели
        LinearLayout week = new LinearLayout(this);
        for (int i = 0; i < ORDER.length; i++) {
            final int d = ORDER[i];
            boolean has = days.containsKey(d), on = d == sel;
            TextView t = Ui.label(this, SHORT[d], 14, on ? Color.BLACK : has ? Ui.ACCENT : Ui.DIM, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
            t.setBackground(Ui.shape(this, on ? Ui.ACCENT : has ? Ui.SOFT : Ui.CARD, 14));
            Ui.press(t);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (i < ORDER.length - 1) lp.rightMargin = Ui.dp(this, 5);
            week.addView(t, lp);
            t.setOnClickListener(v -> { sel = d; build(); });
        }
        root.addView(week, Ui.lp(this, 16));

        // выбранный день
        root.addView(Ui.label(this, FULL[sel] + (sel == today ? " · сегодня" : ""), 18, Ui.WHITE, true), Ui.lp(this, 18));
        final WDay w = days.get(sel);
        if (w == null) {
            LinearLayout rc = Ui.card(this);
            rc.addView(Ui.label(this, "Выходной", 16, Ui.WHITE, true));
            rc.addView(Ui.label(this, "В этот день тренировки нет. Добавьте её, если хотите заниматься.", 13, Ui.DIM, false), Ui.lp(this, 4));
            Button addDay = Ui.button(this, "＋ Добавить тренировку", Ui.ACCENT, Color.BLACK);
            rc.addView(addDay, Ui.lp(this, 12));
            addDay.setOnClickListener(v -> { days.put(sel, new WDay()); dirty = true; build(); });
            root.addView(rc, Ui.lp(this, 10));
            Ui.fadeIn(rc, idx++);
        } else {
            LinearLayout dc = Ui.card(this);
            dc.addView(Ui.label(this, "Название тренировки", 12, Ui.DIM, true));
            EditText dn = Ui.edit(this, w.name, false);
            dn.setHint("Например: Грудь · Бицепс");
            dc.addView(dn, Ui.lp(this, 6));
            watch(dn, s1 -> w.name = s1.replace("|", " "));

            dc.addView(Ui.label(this, "Значок для виджета", 12, Ui.DIM, true), Ui.lp(this, 14));
            HorizontalScrollView eh = new HorizontalScrollView(this);
            eh.setHorizontalScrollBarEnabled(false);
            LinearLayout er = new LinearLayout(this);
            for (final String em : EMOJI) {
                boolean on = em.equals(w.emoji);
                TextView et = Ui.label(this, em.isEmpty() ? "нет" : em, 16, on ? Color.BLACK : Ui.WHITE, true);
                et.setGravity(Gravity.CENTER);
                et.setPadding(Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));
                et.setBackground(Ui.shape(this, on ? Ui.ACCENT : Ui.SOFT, 14));
                Ui.press(et);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.rightMargin = Ui.dp(this, 6);
                er.addView(et, lp);
                et.setOnClickListener(v -> { w.emoji = em; dirty = true; build(); });
            }
            eh.addView(er);
            dc.addView(eh, Ui.lp(this, 6));

            dc.addView(Ui.label(this, "Упражнения · " + w.ex.size(), 12, Ui.DIM, true), Ui.lp(this, 16));
            if (w.ex.isEmpty()) {
                dc.addView(Ui.label(this, "Пока пусто. Нажмите кнопку ниже и выберите упражнения из списка.", 13, Ui.DIM, false), Ui.lp(this, 6));
            }
            for (int i = 0; i < w.ex.size(); i++) dc.addView(exRow(w, i), Ui.lp(this, 6));
            Button add = Ui.button(this, "＋ Добавить упражнения", Ui.ACCENT, Color.BLACK);
            dc.addView(add, Ui.lp(this, 12));
            add.setOnClickListener(v -> ExercisePicker.show(this, new HashSet<>(w.ex), nm -> { w.ex.add(nm); dirty = true; }, this::build));
            root.addView(dc, Ui.lp(this, 10));
            Ui.fadeIn(dc, idx++);

            LinearLayout acts = new LinearLayout(this);
            Button copy = Ui.small(this, "Копировать на день", Ui.SOFT, Ui.WHITE);
            Button off = Ui.small(this, "Сделать выходным", Ui.SOFT, RED);
            LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1);
            l1.rightMargin = Ui.dp(this, 8);
            acts.addView(copy, l1);
            acts.addView(off, new LinearLayout.LayoutParams(0, -2, 1));
            root.addView(acts, Ui.lp(this, 10));
            copy.setOnClickListener(v -> copyDay(w));
            off.setOnClickListener(v -> Ui.confirm(this, "Убрать тренировку из дня «" + FULL[sel] + "»?", "Убрать", () -> {
                days.remove(sel);
                dirty = true;
                build();
            }));
        }

        Button save = Ui.button(this, "Сохранить программу", Ui.ACCENT, Color.BLACK);
        root.addView(save, Ui.lp(this, 24));
        save.setOnClickListener(v -> { persist(); Toast.makeText(this, "Программа сохранена", Toast.LENGTH_SHORT).show(); finish(); });
        Button raw = Ui.small(this, "Редактировать текстом (для опытных)", Ui.SOFT, Ui.DIM);
        root.addView(raw, Ui.lp(this, 8));
        raw.setOnClickListener(v -> {
            persist();
            startActivity(new Intent(this, com.fitlife.app.plan.EditScheduleActivity.class)
                    .putExtra("id", sch.id).putExtra("text_mode", true));
            finish();
        });

        setContentView(scroll);
        final ScrollView sc = scroll;
        sc.post(() -> sc.scrollTo(0, keep));
    }

    private View exRow(final WDay w, final int i) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setBackground(Ui.shape(this, Ui.SOFT, 14));
        r.setPadding(Ui.dp(this, 12), Ui.dp(this, 2), Ui.dp(this, 2), Ui.dp(this, 2));
        r.addView(Ui.label(this, String.valueOf(i + 1), 13, Ui.ACCENT, true), new LinearLayout.LayoutParams(Ui.dp(this, 22), -2));
        r.addView(Ui.label(this, w.ex.get(i), 15, Ui.WHITE, false), new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(tool("▲", i > 0, () -> { Collections.swap(w.ex, i, i - 1); dirty = true; build(); }));
        r.addView(tool("▼", i < w.ex.size() - 1, () -> { Collections.swap(w.ex, i, i + 1); dirty = true; build(); }));
        r.addView(tool("✕", true, () -> { w.ex.remove(i); dirty = true; build(); }));
        return r;
    }

    private TextView tool(String s, boolean enabled, final Runnable act) {
        TextView t = Ui.label(this, s, 16, Ui.DIM, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        t.setAlpha(enabled ? 1f : 0.25f);
        if (enabled) {
            Ui.press(t);
            t.setOnClickListener(v -> act.run());
        }
        return t;
    }

    private void copyDay(final WDay w) {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Скопировать тренировку на день", 18, Ui.WHITE, true));
        l.addView(Ui.label(this, "Если в выбранном дне уже есть тренировка, она будет заменена.", 12, Ui.DIM, false), Ui.lp(this, 4));
        LinearLayout row = new LinearLayout(this);
        final Dialog[] dd = new Dialog[1];
        for (final int d : ORDER) {
            if (d == sel) continue;
            TextView c = Ui.chip(this, SHORT[d], days.containsKey(d));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = Ui.dp(this, 6);
            row.addView(c, lp);
            c.setOnClickListener(v -> {
                WDay n = new WDay();
                n.name = w.name;
                n.emoji = w.emoji;
                n.ex.addAll(w.ex);
                days.put(d, n);
                dirty = true;
                sel = d;
                dd[0].dismiss();
                build();
            });
        }
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.addView(row);
        l.addView(hs, Ui.lp(this, 12));
        dd[0] = Ui.dialog(this, l);
    }

    private String serialize() {
        StringBuilder sb = new StringBuilder();
        for (int d : ORDER) {
            WDay w = days.get(d);
            if (w == null) continue;
            sb.append(SHORT[d]).append(" | ").append(w.name.trim().replace("|", " ")).append(" | ").append(w.emoji).append('\n');
            for (String e : w.ex) {
                String line = e.replace("|", " ").trim();
                while (line.startsWith("#")) line = line.substring(1).trim();
                if (!line.isEmpty()) sb.append(line).append('\n');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private void persist() {
        String name = schName.trim().isEmpty() ? "Зал" : schName.trim();
        String text = serialize();
        if (sch == null) {
            sch = com.fitlife.app.plan.Store.create(this, name, com.fitlife.app.plan.Store.TYPE_GYM, text);
        } else {
            sch.name = name;
            sch.text = text;
        }
        com.fitlife.app.plan.Store.saveAndRefresh(this, sch);
        dirty = false;
    }

    @Override
    public void onBackPressed() {
        if (dirty) {
            Ui.confirm(this, "Выйти без сохранения? Изменения пропадут.", "Выйти", () -> { dirty = false; finish(); });
        } else {
            super.onBackPressed();
        }
    }
}
