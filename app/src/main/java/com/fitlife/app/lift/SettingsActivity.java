package com.fitlife.app.lift;

import com.fitlife.app.R;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

public class SettingsActivity extends Activity {
    private static final float[] STEPS = {1f, 2f, 2.5f, 5f};

    private void apply() { recreate(); }

    /** Раздел настроек: заголовок и карточка, в которую добавляются строки. */
    private LinearLayout section(LinearLayout root, String title) {
        root.addView(Ui.label(this, title.toUpperCase(new Locale("ru")), 12, Ui.DIM, true), Ui.lp(this, 24));
        LinearLayout card = Ui.card(this);
        root.addView(card, Ui.lp(this, 8));
        return card;
    }

    private void divider(LinearLayout card) {
        if (card.getChildCount() == 0) return;
        View v = new View(this);
        v.setBackgroundColor(Ui.STROKE);
        card.addView(v, new LinearLayout.LayoutParams(-1, Math.max(1, Ui.dp(this, 1))));
    }

    /** Строка «название + пояснение слева, элемент управления справа». */
    private LinearLayout addRow(LinearLayout card, String title, String sub, View right) {
        divider(card);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 12));
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(Ui.label(this, title, 15, Ui.WHITE, true));
        if (sub != null) left.addView(Ui.label(this, sub, 12, Ui.DIM, false), Ui.lp(this, 2));
        r.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        if (right != null) r.addView(right);
        card.addView(r);
        return r;
    }

    private TextView stepBtn(String t) {
        TextView v = Ui.label(this, t, 22, Ui.ACCENT, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4));
        v.setBackground(Ui.shape(this, Ui.SOFT, 14));
        Ui.press(v);
        return v;
    }

    private View stepper(final String key, final int def, final int step, final int min, final int max, final String unit) {
        LinearLayout s = new LinearLayout(this);
        s.setGravity(Gravity.CENTER_VERTICAL);
        TextView m = stepBtn("−"), p = stepBtn("+");
        final TextView v = Ui.label(this, Store.p(this).getInt(key, def) + (unit.isEmpty() ? "" : " " + unit), 15, Ui.WHITE, true);
        v.setGravity(Gravity.CENTER);
        s.addView(m);
        s.addView(v, new LinearLayout.LayoutParams(Ui.dp(this, 76), -2));
        s.addView(p);
        m.setOnClickListener(x -> { int n = Math.max(min, Store.p(this).getInt(key, def) - step); Store.p(this).edit().putInt(key, n).apply(); v.setText(n + (unit.isEmpty() ? "" : " " + unit)); });
        p.setOnClickListener(x -> { int n = Math.min(max, Store.p(this).getInt(key, def) + step); Store.p(this).edit().putInt(key, n).apply(); v.setText(n + (unit.isEmpty() ? "" : " " + unit)); });
        return s;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Настройки", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        // ---- Оформление ----
        LinearLayout look = section(root, "Оформление");
        LinearLayout themeBox = new LinearLayout(this);
        TextView dk = Ui.chip(this, "Тёмная", Ui.dark), lt = Ui.chip(this, "Светлая", !Ui.dark);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(-2, -2);
        gap.rightMargin = Ui.dp(this, 6);
        themeBox.addView(dk, gap);
        themeBox.addView(lt);
        addRow(look, "Тема", "Тёмная или светлая", themeBox);
        dk.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", true).apply(); apply(); });
        lt.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", false).apply(); apply(); });

        LinearLayout cr = new LinearLayout(this);
        int cur = Store.p(this).getInt("accent", 0);
        for (int i = 0; i < Ui.ACCENTS.length; i++) {
            final int k = i;
            Button c = new Button(this);
            c.setBackground(Ui.shape(this, Ui.ACCENTS[i], 14));
            c.setStateListAnimator(null);
            c.setText(i == cur ? "✓" : "");
            c.setTextColor(Color.BLACK);
            Ui.press(c);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Ui.dp(this, 44), 1);
            p.rightMargin = Ui.dp(this, 5);
            cr.addView(c, p);
            c.setOnClickListener(v -> { Store.p(this).edit().putInt("accent", k).apply(); apply(); });
        }
        divider(look);
        look.addView(Ui.label(this, "Цвет акцента", 15, Ui.WHITE, true), Ui.lp(this, 12));
        look.addView(cr, Ui.lp(this, 10));

        // ---- Тренировка ----
        LinearLayout train = section(root, "Тренировка");
        TextView prog = Ui.label(this, "›", 24, Ui.ACCENT, true);
        LinearLayout progRow = addRow(train, "Программа тренировок", "Дни недели и упражнения", prog);
        Ui.press(progRow);
        progRow.setOnClickListener(v -> com.fitlife.app.ProgramActivity.open(this));
        addRow(train, "Отдых между подходами", "Таймер включается после подхода", stepper("rest", 90, 15, 15, 300, "сек"));
        addRow(train, "Цель на неделю", "Сколько тренировок в неделю", stepper("goal", 3, 1, 1, 7, ""));
        final TextView sv2 = Ui.chip(this, Store.fmt(Store.p(this).getFloat("wstep", 2.5f)) + " кг", true);
        addRow(train, "Шаг веса", "На сколько меняют кнопки − и +", sv2);
        sv2.setOnClickListener(v -> {
            float c = Store.p(this).getFloat("wstep", 2.5f);
            int i = 0;
            for (int k = 0; k < STEPS.length; k++) if (STEPS[k] == c) i = k;
            float n = STEPS[(i + 1) % STEPS.length];
            Store.p(this).edit().putFloat("wstep", n).apply();
            sv2.setText(Store.fmt(n) + " кг");
        });

        final TextView hp = Ui.chip(this, com.fitlife.app.Haptics.enabled(this) ? "Вкл" : "Выкл", com.fitlife.app.Haptics.enabled(this));
        addRow(train, "Вибро-отклик", "Лёгкая вибрация при нажатиях, рекордах и конце тренировки", hp);
        hp.setOnClickListener(v -> {
            boolean on = !com.fitlife.app.Haptics.enabled(this);
            Store.p(this).edit().putBoolean("haptic", on).apply();
            hp.setText(on ? "Вкл" : "Выкл");
            hp.setBackground(Ui.shape(this, on ? Ui.ACCENT : Ui.SOFT, 20));
            hp.setTextColor(on ? 0xFF000000 : Ui.WHITE);
            if (on) com.fitlife.app.Haptics.success(this);
        });

        // ---- Данные ----
        LinearLayout data = section(root, "Данные");
        data.addView(Ui.label(this, "Удалит историю тренировок и добавленные упражнения. Программа и замеры останутся.", 12, Ui.DIM, false));
        Button clear = Ui.button(this, "Удалить все тренировки", 0xFF4A2B2B, 0xFFFFFFFF);
        data.addView(clear, Ui.lp(this, 12));
        clear.setOnClickListener(v -> Ui.confirm(this, "Удалить все тренировки и упражнения?", "Удалить", () -> { Store.p(this).edit().remove("lift_db").apply(); finish(); }));
        setContentView(sv);
    }
}
