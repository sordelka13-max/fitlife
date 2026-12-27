package com.fitlife.app.plan;

import com.fitlife.app.Icons;
import com.fitlife.app.Pass;
import com.fitlife.app.Ui;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int RED = 0xFFFF453A;
    private int placedCount;
    private int idx;

    @Override
    protected void onResume() {
        super.onResume();
        Store.ensureInit(this);
        Ui.init(this);
        buildUi();
    }

    /** Заголовок раздела с необязательным пояснением. */
    private void header(LinearLayout root, String title, String sub) {
        root.addView(Ui.label(this, title, 17, Ui.WHITE, true), Ui.lp(this, 26));
        if (sub != null) root.addView(Ui.label(this, sub, 12, Ui.DIM, false), Ui.lp(this, 4));
    }

    /** Карточка-строка: иконка, название и пояснение слева; кнопки добавляет вызывающий код справа. */
    private LinearLayout item(LinearLayout root, String icon, String title, String sub) {
        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(Icons.view(this, icon, 28));
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 8), 0);
        info.addView(Ui.label(this, title, 15, Ui.WHITE, true));
        info.addView(Ui.label(this, sub, 12, Ui.DIM, false), Ui.lp(this, 2));
        card.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(card, Ui.lp(this, 10));
        Ui.fadeIn(card, idx++);
        return card;
    }

    private LinearLayout.LayoutParams gapLeft() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = Ui.dp(this, 6);
        return p;
    }

    private void buildUi() {
        idx = 0;
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);

        root.addView(Ui.label(this, "План недели", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));
        root.addView(Ui.label(this, "Расписания, виджеты и оформление в одном месте.", 13, Ui.DIM, false), Ui.lp(this, 8));

        // ---------- расписания ----------
        header(root, "Расписания", "Программа зала и школьные уроки. Виджеты берут данные отсюда.");
        for (final Store.Schedule s : Store.all(this)) {
            boolean gym = Store.TYPE_GYM.equals(s.type);
            String sub;
            if (gym) {
                int n = Model.parseGym(s.text).size();
                sub = "Зал · " + n + " " + Pass.plural(n, "тренировка", "тренировки", "тренировок");
            } else {
                int n = Model.parseSchool(s.text).size();
                sub = "Школа · " + n + " " + Pass.daysWord(n);
            }
            LinearLayout card = item(root, gym ? "dumbbell" : "grid", s.name, sub);
            Button edit = Ui.small(this, "Править", Ui.SOFT, Ui.ACCENT);
            Button del = Ui.small(this, "✕", Ui.SOFT, RED);
            card.addView(edit);
            card.addView(del, gapLeft());
            edit.setOnClickListener(v -> startActivity(new Intent(this, EditScheduleActivity.class).putExtra("id", s.id)));
            del.setOnClickListener(v -> Ui.confirm(this, "Удалить «" + s.name + "»?", "Удалить", () -> {
                Store.delete(this, s.id);
                Widgets.updateAll(this);
                buildUi();
            }));
        }
        Button newGym = Ui.button(this, "＋ Новое расписание зала", Ui.ACCENT, Color.BLACK);
        root.addView(newGym, Ui.lp(this, 12));
        newGym.setOnClickListener(v -> startActivity(new Intent(this, EditScheduleActivity.class).putExtra("new_type", Store.TYPE_GYM)));

        // ---------- шаблоны виджетов (код) ----------
        header(root, "Свои виджеты (код)", "Вставляйте код шаблона, смотрите предпросмотр и создавайте любые виджеты. Справка и примеры внутри редактора.");
        for (final Store.Template t : Store.templates(this)) {
            String kind = Store.TYPE_SCHOOL.equals(ScriptEngine.dataType(t.code)) ? "данные уроков" : "данные зала";
            LinearLayout card = item(root, "grid", t.name, "Шаблон · " + kind);
            Button tedit = Ui.small(this, "Править", Ui.SOFT, Ui.ACCENT);
            Button tdel = Ui.small(this, "✕", Ui.SOFT, RED);
            card.addView(tedit);
            card.addView(tdel, gapLeft());
            tedit.setOnClickListener(v -> startActivity(new Intent(this, TemplateEditActivity.class).putExtra("id", t.id)));
            tdel.setOnClickListener(v -> Ui.confirm(this, "Удалить шаблон «" + t.name + "»?", "Удалить", () -> {
                Store.deleteTemplate(this, t.id);
                Widgets.updateAll(this);
                buildUi();
            }));
        }
        Button newTpl = Ui.button(this, "＋ Новый шаблон (код)", Ui.SOFT, Ui.ACCENT);
        root.addView(newTpl, Ui.lp(this, 12));
        newTpl.setOnClickListener(v -> startActivity(new Intent(this, TemplateEditActivity.class)));

        // ---------- новые виджеты ----------
        header(root, "Добавить виджет", "Телефон попросит подтвердить добавление на рабочий стол, затем откроется настройка виджета.");
        pinCard(root, "dumbbell", "Зал: тренировки", "упражнения и отметки ✓ на рабочем столе", GymWidget.class);
        pinCard(root, "grid", "Свой (код)", "любой дизайн из вашего шаблона", CustomWidget.class);

        // ---------- уже на рабочем столе ----------
        header(root, "Виджеты на рабочем столе", null);
        placedCount = 0;
        AppWidgetManager am = AppWidgetManager.getInstance(this);
        addPlaced(root, am, GymWidget.class, "Зал", Store.TYPE_GYM, "dumbbell");
        addPlaced(root, am, CustomWidget.class, "Свой (код)", "custom", "grid");
        if (placedCount == 0) {
            root.addView(Ui.label(this, "Пока нет ни одного виджета.", 13, Ui.DIM, false), Ui.lp(this, 8));
        }

        // ---------- оформление по умолчанию ----------
        header(root, "Оформление по умолчанию", "Применяется к виджетам, у которых выбрано «как в приложении».");
        LinearLayout look = Ui.card(this);
        look.setOrientation(LinearLayout.VERTICAL);
        LinearLayout themeRow = new LinearLayout(this);
        TextView dk = Ui.chip(this, "Тёмная", Ui.dark), lt = Ui.chip(this, "Светлая", !Ui.dark);
        themeRow.addView(dk, gapLeftRight());
        themeRow.addView(lt);
        look.addView(themeRow);
        dk.setOnClickListener(v -> setDark(true));
        lt.setOnClickListener(v -> setDark(false));

        LinearLayout colorRow = new LinearLayout(this);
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
            colorRow.addView(c, p);
            c.setOnClickListener(v -> {
                Store.p(this).edit().putInt("accent", k).apply();
                Widgets.updateAll(this);
                Toast.makeText(this, "Цвет применён", Toast.LENGTH_SHORT).show();
                recreate();
            });
        }
        look.addView(colorRow, Ui.lp(this, 12));
        root.addView(look, Ui.lp(this, 10));

        setContentView(com.fitlife.app.Nav.wrap(this, sv, 4));
    }

    private LinearLayout.LayoutParams gapLeftRight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.rightMargin = Ui.dp(this, 6);
        return p;
    }

    private void pinCard(LinearLayout root, String icon, String title, String sub, final Class<?> cls) {
        LinearLayout card = item(root, icon, title, sub);
        Button add = Ui.small(this, "Добавить", Ui.ACCENT, Color.BLACK);
        card.addView(add);
        add.setOnClickListener(v -> pin(cls));
    }

    private void pin(Class<?> cls) {
        try {
            AppWidgetManager am = AppWidgetManager.getInstance(this);
            if (Build.VERSION.SDK_INT >= 26 && am.isRequestPinAppWidgetSupported()) {
                am.requestPinAppWidget(new ComponentName(this, cls), null, null);
                return;
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(this, "Лаунчер не умеет добавлять сам. Удерживайте пустое место на рабочем столе → «Виджеты» → Gym Schedule.",
                Toast.LENGTH_LONG).show();
    }

    private void addPlaced(LinearLayout root, AppWidgetManager am, Class<?> cls, String kind, String type, String icon) {
        for (final int id : am.getAppWidgetIds(new ComponentName(this, cls))) {
            placedCount++;
            LinearLayout card = item(root, icon, kind, "custom".equals(type) ? "Шаблон: " + Store.templateNameFor(this, id)
                    : "Расписание: " + Store.nameFor(this, id, type));
            Button cfg = Ui.small(this, "Настроить", Ui.SOFT, Ui.ACCENT);
            card.addView(cfg);
            cfg.setOnClickListener(v -> startActivity(new Intent(this, WidgetConfigActivity.class)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)));
        }
    }

    private void setDark(boolean dark) {
        Store.p(this).edit().putBoolean("dark", dark).apply();
        Widgets.updateAll(this);
        Toast.makeText(this, dark ? "Тёмная тема" : "Светлая тема", Toast.LENGTH_SHORT).show();
        recreate();
    }
}
