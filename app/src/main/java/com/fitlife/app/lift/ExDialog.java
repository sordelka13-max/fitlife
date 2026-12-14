package com.fitlife.app.lift;

import com.fitlife.app.R;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.BiConsumer;

final class ExDialog {
    static final String[] GROUPS = {"Грудь", "Спина", "Ноги", "Плечи", "Руки", "Пресс", "Другое"};

    static void show(final Activity a, String prefill, final BiConsumer<String, String> cb) {
        LinearLayout l = Ui.sheet(a);
        l.addView(Ui.label(a, "Новое упражнение", 18, Ui.WHITE, true));
        final EditText n = Ui.edit(a, prefill, false);
        n.setHint("Название, например «Жим Смита»");
        l.addView(n, Ui.lp(a, 10));
        l.addView(Ui.label(a, "Группа мышц", 13, Ui.DIM, false), Ui.lp(a, 12));
        final String[] sel = {"Другое"};
        final TextView[] chips = new TextView[GROUPS.length];
        HorizontalScrollView hs = new HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(a);
        hs.addView(row);
        for (int i = 0; i < GROUPS.length; i++) {
            final int k = i;
            chips[i] = Ui.chip(a, GROUPS[i], GROUPS[i].equals(sel[0]));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.rightMargin = Ui.dp(a, 6);
            row.addView(chips[i], p);
            chips[i].setOnClickListener(v -> {
                sel[0] = GROUPS[k];
                for (int j = 0; j < chips.length; j++) {
                    chips[j].setBackground(Ui.shape(a, j == k ? Ui.ACCENT : Ui.SOFT, 20));
                    chips[j].setTextColor(j == k ? 0xFF000000 : Ui.WHITE);
                }
            });
        }
        l.addView(hs, Ui.lp(a, 6));
        Button ok = Ui.button(a, "Создать и добавить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(a, 16));
        final Dialog d = Ui.dialog(a, l);
        ok.setOnClickListener(v -> {
            String name = n.getText().toString().trim();
            if (name.isEmpty()) return;
            d.dismiss();
            cb.accept(name, sel[0]);
        });
    }
}
