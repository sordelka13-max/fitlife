package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.fitlife.app.pet.PetView;
import java.util.List;
import org.json.JSONObject;

/** Таблица лидеров среди вас и друзей: неделя тренировок, объём, рекорды и серия. */
public class LeaderboardActivity extends Activity {
    private static final String[] KEYS = {"w", "v", "r", "s"};
    private static final String[] NAMES = {"Тренировки", "Объём", "Рекорды", "Серия"};
    private static final String[] UNITS = {"", " кг", "", " дн."};
    private static final String[] HINTS = {"тренировок за эту неделю", "объём за эту неделю", "рекордов за всё время", "дней подряд"};

    private int metric = 0;
    private List<JSONObject> data;
    private String error = "";
    private boolean loading;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        Cloud.load(this);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Cloud.configured() && Cloud.signedIn(this)) load();
        else render();
    }

    private void load() {
        if (loading) return;
        loading = true;
        error = "";
        render();
        final Context app = getApplicationContext();
        Cloud.async(this, () -> {
            Cloud.ensureProfile(app, null);
            Cloud.pushStats(app);
            return Cloud.board(app);
        }, list -> { data = list; loading = false; render(); },
                err -> { error = err; loading = false; render(); });
    }

    private void render() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Таблица лидеров", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        if (!Cloud.configured() || !Cloud.signedIn(this)) {
            LinearLayout c = Ui.card(this);
            c.addView(Ui.label(this, Cloud.configured() ? "Нужен аккаунт" : "Облако не подключено", 16, Ui.WHITE, true));
            c.addView(Ui.label(this, Cloud.configured()
                    ? "Войдите, чтобы добавлять друзей по коду и соревноваться: тренировки недели, объём, рекорды и серия."
                    : "Один раз настройте бесплатный Firebase по инструкции CLOUD_SETUP_RU.md, и здесь появится таблица.", 13, Ui.DIM, false), Ui.lp(this, 6));
            Button go = Ui.button(this, Cloud.configured() ? "Войти или создать аккаунт" : "Подробнее", Ui.ACCENT, Color.BLACK);
            c.addView(go, Ui.lp(this, 12));
            go.setOnClickListener(v -> startActivity(new Intent(this, AccountActivity.class)));
            root.addView(c, Ui.lp(this, 16));
            setContentView(sv);
            return;
        }

        // кнопки
        LinearLayout acts = new LinearLayout(this);
        Button refresh = Ui.small(this, loading ? "Загрузка…" : "Обновить", Ui.SOFT, Ui.WHITE);
        Button add = Ui.small(this, "＋ Друг по коду", Ui.ACCENT, Color.BLACK);
        Button acc = Ui.small(this, "Аккаунт", Ui.SOFT, Ui.WHITE);
        refresh.setEnabled(!loading);
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(0, -2, 1);
        p1.rightMargin = Ui.dp(this, 6);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(0, -2, 1.4f);
        p2.rightMargin = Ui.dp(this, 6);
        acts.addView(refresh, p1);
        acts.addView(add, p2);
        acts.addView(acc, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(acts, Ui.lp(this, 14));
        refresh.setOnClickListener(v -> load());
        add.setOnClickListener(v -> addDialog());
        acc.setOnClickListener(v -> startActivity(new Intent(this, AccountActivity.class)));

        // что сравниваем
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        for (int i = 0; i < NAMES.length; i++) {
            final int k = i;
            TextView ch = Ui.chip(this, NAMES[i], i == metric);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = Ui.dp(this, 8);
            chips.addView(ch, lp);
            ch.setOnClickListener(v -> { metric = k; render(); });
        }
        hs.addView(chips);
        root.addView(hs, Ui.lp(this, 14));
        root.addView(Ui.label(this, HINTS[metric], 12, Ui.DIM, false), Ui.lp(this, 6));

        if (!error.isEmpty()) {
            root.addView(Ui.label(this, error, 13, 0xFFFF453A, true), Ui.lp(this, 12));
        }
        if (data == null) {
            if (error.isEmpty()) root.addView(Ui.label(this, "Загружаю таблицу…", 14, Ui.DIM, false), Ui.lp(this, 16));
            setContentView(sv);
            return;
        }

        Cloud.sortBy(data, KEYS[metric]);
        for (int i = 0; i < data.size(); i++) {
            final JSONObject o = data.get(i);
            LinearLayout r = Ui.card(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            if (o.optBoolean("me")) r.setBackground(Ui.shape(this, (Ui.ACCENT & 0x00FFFFFF) | 0x22000000, 22, Ui.ACCENT));
            int medal = i == 0 ? 0xFFFFC233 : i == 1 ? 0xFFC0C6D6 : i == 2 ? 0xFFCD7F32 : Ui.DIM;
            r.addView(Ui.label(this, String.valueOf(i + 1), 20, medal, true), new LinearLayout.LayoutParams(Ui.dp(this, 28), -2));
            PetView pv = new PetView(this);
            pv.setSkin(o.optString("k", "classic"));
            r.addView(pv, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 56)));
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 6), 0);
            t.addView(Ui.label(this, o.optString("n") + (o.optBoolean("me") ? " (вы)" : ""), 16, Ui.WHITE, true));
            t.addView(Ui.label(this, "неделя: " + o.optLong("w") + " трен. · серия: " + o.optLong("s") + " дн.", 12, Ui.DIM, false), Ui.lp(this, 2));
            t.addView(Ui.label(this, "рекордов: " + o.optLong("r") + " · объём: " + o.optLong("v") + " кг", 12, Ui.DIM, false));
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            r.addView(Ui.label(this, o.optLong(KEYS[metric]) + UNITS[metric], 18, Ui.ACCENT, true));
            root.addView(r, Ui.lp(this, 10));
            Ui.fadeIn(r, i);
            if (!o.optBoolean("me")) r.setOnLongClickListener(v -> {
                Ui.confirm(this, "Убрать «" + o.optString("n") + "» из друзей?", "Убрать", () -> removeFriend(o.optString("id")));
                return true;
            });
        }
        if (data.size() <= 1) {
            LinearLayout e = Ui.card(this);
            e.addView(Ui.label(this, "Пока вы одни", 15, Ui.WHITE, true));
            e.addView(Ui.label(this, "Отправьте свой код другу или введите его код кнопкой «＋ Друг по коду». Ваш код: " + Cloud.code(this), 13, Ui.DIM, false), Ui.lp(this, 4));
            root.addView(e, Ui.lp(this, 12));
        } else {
            root.addView(Ui.label(this, "Удерживайте друга в списке, чтобы убрать его.", 11, Ui.DIM, false), Ui.lp(this, 10));
        }
        setContentView(sv);
    }

    private void removeFriend(final String id) {
        final Context app = getApplicationContext();
        Cloud.async(this, () -> { Cloud.removeFriend(app, id); return Boolean.TRUE; },
                r -> load(), err -> Toast.makeText(this, err, Toast.LENGTH_LONG).show());
    }

    private void addDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Код друга", 18, Ui.WHITE, true));
        l.addView(Ui.label(this, "Попросите друга открыть «Аккаунт» и прислать вам 6 символов.", 12, Ui.DIM, false), Ui.lp(this, 4));
        final EditText code = Ui.edit(this, "", false);
        code.setHint("Например, K7M2QX");
        code.setFilters(new InputFilter[]{new InputFilter.AllCaps(), new InputFilter.LengthFilter(6)});
        l.addView(code, Ui.lp(this, 10));
        final Button ok = Ui.button(this, "Добавить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 12));
        final Dialog d = Ui.dialog(this, l);
        ok.setOnClickListener(v -> {
            final String c = code.getText().toString();
            ok.setEnabled(false);
            ok.setText("Ищу…");
            final Context app = getApplicationContext();
            Cloud.async(this, () -> Cloud.addFriend(app, c), name -> {
                d.dismiss();
                Toast.makeText(this, "Друг «" + name + "» добавлен", Toast.LENGTH_SHORT).show();
                load();
            }, err -> {
                ok.setEnabled(true);
                ok.setText("Добавить");
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            });
        });
    }
}
