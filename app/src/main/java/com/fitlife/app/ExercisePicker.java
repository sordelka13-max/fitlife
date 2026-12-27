package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/** Окно выбора упражнений из библиотеки: поиск, фильтр по группам, можно добавить несколько подряд. */
final class ExercisePicker {
    private ExercisePicker() { }

    static void show(final Activity a, final Set<String> have, final Consumer<String> onPick, final Runnable onDone) {
        final List<String[]> lib = com.fitlife.app.lift.Store.library(com.fitlife.app.lift.Store.db(a));
        LinearLayout box = Ui.sheet(a);
        box.addView(Ui.label(a, "Добавить упражнения", 18, Ui.WHITE, true));
        box.addView(Ui.label(a, "Нажимайте на упражнения, окно не закроется. В конце нажмите «Готово».", 12, Ui.DIM, false), Ui.lp(a, 4));
        final EditText q = Ui.edit(a, "", false);
        q.setHint("Поиск или своё название");
        box.addView(q, Ui.lp(a, 10));

        final String[] grp = {""};
        final LinearLayout frow = new LinearLayout(a);
        HorizontalScrollView fhs = new HorizontalScrollView(a);
        fhs.setHorizontalScrollBarEnabled(false);
        fhs.addView(frow);
        box.addView(fhs, Ui.lp(a, 8));

        final LinearLayout items = new LinearLayout(a);
        items.setOrientation(LinearLayout.VERTICAL);
        ScrollView sv = new ScrollView(a);
        sv.addView(items);
        box.addView(sv, new LinearLayout.LayoutParams(-1, Ui.dp(a, 330)));

        Button done = Ui.button(a, "Готово", Ui.ACCENT, Color.BLACK);
        box.addView(done, Ui.lp(a, 10));
        final Dialog d = Ui.dialog(a, box);
        d.setOnDismissListener(x -> onDone.run());
        done.setOnClickListener(x -> d.dismiss());

        final Runnable[] fill = new Runnable[1];
        fill[0] = () -> {
            items.removeAllViews();
            String f = q.getText().toString().trim().toLowerCase(Locale.ROOT);
            boolean exact = false;
            for (final String[] e : lib) {
                if (!f.isEmpty() && !e[0].toLowerCase(Locale.ROOT).contains(f)) continue;
                if (!grp[0].isEmpty() && !e[1].equals(grp[0])) continue;
                if (e[0].toLowerCase(Locale.ROOT).equals(f)) exact = true;
                LinearLayout r = new LinearLayout(a);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(0, Ui.dp(a, 10), 0, Ui.dp(a, 10));
                r.addView(Ui.label(a, e[0], 15, have.contains(e[0]) ? Ui.ACCENT : Ui.WHITE, false), new LinearLayout.LayoutParams(0, -2, 1));
                r.addView(Ui.label(a, have.contains(e[0]) ? "✓ добавлено" : e[1], 12, have.contains(e[0]) ? Ui.ACCENT : Ui.DIM, false));
                items.addView(r);
                r.setOnClickListener(x -> {
                    if (have.contains(e[0])) {
                        Toast.makeText(a, "Уже в этой тренировке", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    have.add(e[0]);
                    onPick.accept(e[0]);
                    fill[0].run();
                });
            }
            if (!f.isEmpty() && !exact) {
                final String own = q.getText().toString().trim().replace("|", " ");
                TextView c = Ui.chip(a, "+ Добавить «" + own + "»", true);
                items.addView(c, Ui.lp(a, 10));
                c.setOnClickListener(x -> {
                    if (!have.contains(own)) {
                        have.add(own);
                        onPick.accept(own);
                    }
                    q.setText("");
                });
            }
        };

        final String[] names = {"Все", "Грудь", "Спина", "Ноги", "Плечи", "Руки", "Пресс", "Другое"};
        final TextView[] chips = new TextView[names.length];
        for (int i = 0; i < names.length; i++) {
            final int k = i;
            chips[i] = Ui.chip(a, names[i], i == 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = Ui.dp(a, 6);
            frow.addView(chips[i], lp);
            chips[i].setOnClickListener(x -> {
                grp[0] = k == 0 ? "" : names[k];
                for (int j = 0; j < chips.length; j++) {
                    chips[j].setBackground(Ui.shape(a, j == k ? Ui.ACCENT : Ui.SOFT, 20));
                    chips[j].setTextColor(j == k ? 0xFF000000 : Ui.WHITE);
                }
                fill[0].run();
            });
        }
        q.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { fill[0].run(); }
            @Override public void afterTextChanged(Editable s) { }
        });
        fill[0].run();
    }
}
