package com.fitlife.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;

public final class Nav {
    static final String[] IC = {"home", "plate", "dumbbell", "moon", "grid"}, LB = {"Сегодня", "Питание", "Тренировки", "Сон", "Ещё"};

    public static View wrap(final Activity a, View content, final int tab) {
        Ui.load(a);
        com.fitlife.app.pet.PetHost.attach(a);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout bar = new LinearLayout(a);
        bar.setBackground(Ui.shape(a, Ui.CARD, 0, Ui.STROKE));
        bar.setPadding(Ui.dp(a, 6), Ui.dp(a, 8), Ui.dp(a, 6), Ui.dp(a, 10));
        bar.setElevation(Ui.dp(a, 8));
        for (int i = 0; i < 5; i++) {
            final int k = i;
            boolean on = i == tab;
            LinearLayout it = new LinearLayout(a);
            it.setOrientation(LinearLayout.VERTICAL);
            it.setGravity(Gravity.CENTER);
            LinearLayout pill = new LinearLayout(a);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(Ui.dp(a, 16), Ui.dp(a, 4), Ui.dp(a, 16), Ui.dp(a, 4));
            pill.setBackground(on ? Ui.shape(a, (Ui.ACCENT & 0x00FFFFFF) | 0x33000000, 16) : new ColorDrawable(0));
            pill.addView(Icons.view(a, IC[i], 24));
            it.addView(pill);
            it.addView(Ui.label(a, LB[i], 10, on ? Ui.ACCENT : Ui.DIM, true));
            if (on) {
                pill.setScaleX(0.5f); pill.setScaleY(0.5f);
                pill.animate().scaleX(1f).scaleY(1f).setDuration(420).setInterpolator(new OvershootInterpolator(2.4f)).start();
            }
            Ui.press(it);
            bar.addView(it, new LinearLayout.LayoutParams(0, -2, 1));
            it.setOnClickListener(v -> go(a, k, tab));
        }
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        return root;
    }

    static void go(Activity a, int i, int cur) {
        if (i == cur) return;
        Class<?> c = i == 0 ? HomeActivity.class : i == 1 ? com.fitlife.app.food.MainActivity.class : i == 2 ? com.fitlife.app.lift.MainActivity.class
                : i == 3 ? com.fitlife.app.food.SleepActivity.class : MoreActivity.class;
        a.startActivity(new Intent(a, c).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        a.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
