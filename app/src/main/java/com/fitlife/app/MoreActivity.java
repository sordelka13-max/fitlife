package com.fitlife.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MoreActivity extends Activity {
    private LinearLayout root;
    private int idx;

    private void pin(Class<?> cls) {
        try {
            AppWidgetManager am = AppWidgetManager.getInstance(this);
            if (Build.VERSION.SDK_INT >= 26 && am.isRequestPinAppWidgetSupported()) { am.requestPinAppWidget(new ComponentName(this, cls), null, null); return; }
        } catch (Exception ignored) { }
        Toast.makeText(this, "Удерживайте пустое место на рабочем столе → Виджеты → FitLife", Toast.LENGTH_LONG).show();
    }

    private void row(String icon, String title, String sub, String btn, Runnable r) {
        LinearLayout c = Ui.card(this);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(Icons.view(this, icon, 30));
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        t.addView(Ui.label(this, title, 15, Ui.WHITE, true));
        if (!sub.isEmpty()) t.addView(Ui.label(this, sub, 12, Ui.DIM, false));
        c.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
        Button b = Ui.small(this, btn, Ui.ACCENT, Color.BLACK);
        c.addView(b);
        root.addView(c, Ui.lp(this, 10));
        Ui.fadeIn(c, idx++);
        b.setOnClickListener(v -> r.run());
        c.setOnClickListener(v -> r.run());
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Ещё", 28, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        root.addView(Ui.label(this, "Виджеты на рабочий стол", 17, Ui.WHITE, true), Ui.lp(this, 18));
        row("home", "Дашборд FitLife 4×2", "кольца, серия, кнопки: тренировка, еда, вода, сон", "Добавить", () -> pin(FitWidget.class));
        row("plate", "Калории и сон 4×2", "КБЖУ за день, сон, быстрые +100/+250/+500", "Добавить", () -> pin(com.fitlife.app.food.CalWidget.class));
        row("dumbbell", "План зала 3×5", "упражнения, отметки ✓, дни недели", "Добавить", () -> pin(com.fitlife.app.plan.GymWidget.class));
        row("grid", "Свой виджет (код)", "создайте собственный дизайн из шаблона", "Добавить", () -> pin(com.fitlife.app.plan.CustomWidget.class));

        root.addView(Ui.label(this, "Разделы", 17, Ui.WHITE, true), Ui.lp(this, 22));
        row("dumbbell", "Программа тренировок", "дни недели и упражнения, виджеты и старт тренировки берут её отсюда", "Изменить", () -> ProgramActivity.open(this));
        row("dumbbell", "Абонемент и шкафчик", Pass.summary(this) + (Pass.locker(this).isEmpty() ? "" : " · шкафчик " + Pass.locker(this)), "Открыть", () -> startActivity(new Intent(this, PassActivity.class)));
        row("paw", "Питомец и образы", "монеты за рекорды, покупка образов", "Открыть", () -> startActivity(new Intent(this, PetActivity.class)));
        row("users", "Друзья онлайн", "аккаунт, коды друзей и таблица лидеров", "Открыть", () -> startActivity(new Intent(this, LeaderboardActivity.class)));
        row("users", "Друзья без аккаунта", "обмен кодами вручную, работает без интернета", "Открыть", () -> startActivity(new Intent(this, FriendsActivity.class)));
        row("dumbbell", "План недели и шаблоны", "расписание тренировок, свои виджеты", "Открыть", () -> startActivity(new Intent(this, com.fitlife.app.plan.MainActivity.class)));
        row("scale", "Вес тела", "запись и график", "Открыть", () -> startActivity(new Intent(this, BodyActivity.class)));
        row("scale", "Замеры и фото", "грудь, талия, бёдра, бицепс и фото до/после", "Открыть", () -> startActivity(new Intent(this, MeasureActivity.class)));
        row("apple", "Профиль и цели питания", "расчёт КБЖУ, цель сна", "Открыть", () -> startActivity(new Intent(this, com.fitlife.app.food.SettingsActivity.class)));
        row("dumbbell", "Настройки тренировок", "отдых, шаг веса, цель недели", "Открыть", () -> startActivity(new Intent(this, com.fitlife.app.lift.SettingsActivity.class)));
        row("drop", "Цель воды", Store.waterGoal(this) + " мл в день", "Изменить", () -> Ui.input(this, "Цель воды, мл", String.valueOf(Store.waterGoal(this)), t -> {
            try { Store.p(this).edit().putInt("gw", (int) Double.parseDouble(t.replace(',', '.'))).apply(); } catch (Exception ignored) { }
            recreate();
        }));

        root.addView(Ui.label(this, "Оформление (для всего приложения и виджетов)", 17, Ui.WHITE, true), Ui.lp(this, 22));
        LinearLayout tr = new LinearLayout(this);
        Button d = Ui.button(this, "Тёмная", Ui.dark ? Ui.ACCENT : Ui.SOFT, Ui.dark ? Color.BLACK : Ui.WHITE);
        Button l = Ui.button(this, "Светлая", !Ui.dark ? Ui.ACCENT : Ui.SOFT, !Ui.dark ? Color.BLACK : Ui.WHITE);
        tr.addView(d, new LinearLayout.LayoutParams(0, -2, 1));
        tr.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(tr, Ui.lp(this, 10));
        d.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", true).apply(); FitWidget.update(this); recreate(); });
        l.setOnClickListener(v -> { Store.p(this).edit().putBoolean("dark", false).apply(); FitWidget.update(this); recreate(); });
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
            p.rightMargin = Ui.dp(this, 4);
            cr.addView(c, p);
            c.setOnClickListener(v -> { Store.p(this).edit().putInt("accent", k).apply(); FitWidget.update(this); recreate(); });
        }
        root.addView(cr, Ui.lp(this, 10));
        root.addView(Ui.label(this, "FitLife · питание, сон, тренировки и виджеты в одном приложении", 11, Ui.DIM, false), Ui.lp(this, 22));
        setContentView(Nav.wrap(this, sv, 4));
    }
}
