package com.fitlife.app.pet;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.fitlife.app.PetActivity;
import com.fitlife.app.Store;
import com.fitlife.app.Ui;
import java.util.Random;

/** Питомец поверх любого экрана: можно перетаскивать, нажать — пошутит, удерживать — открыть шкаф. */
public final class PetHost {
    static class Box extends LinearLayout {
        final PetView pet;
        final TextView bubble;
        final Activity act;
        private final Runnable hide = new Runnable() {
            @Override public void run() { hideBubble(); }
        };
        private void hideBubble() {
            bubble.animate().alpha(0f).scaleX(0.8f).scaleY(0.8f).setDuration(220).withEndAction(() -> bubble.setVisibility(View.GONE)).start();
        }
        private final Runnable idle = new Runnable() {
            @Override public void run() {
                if (!act.isFinishing()) Pet.react(act, "idle");
                postDelayed(this, 70000 + new Random().nextInt(70000));
            }
        };

        Box(final Activity a) {
            super(a);
            act = a;
            setOrientation(VERTICAL);
            setGravity(Gravity.END);
            bubble = Ui.label(a, "", 13, Ui.WHITE, true);
            bubble.setBackground(Ui.shape(a, Ui.CARD, 16, Ui.ACCENT));
            bubble.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
            bubble.setMaxWidth(Ui.dp(a, 220));
            bubble.setVisibility(View.GONE);
            bubble.setElevation(Ui.dp(a, 6));
            addView(bubble, new LayoutParams(-2, -2));
            pet = new PetView(a);
            pet.setScale(Pet.stageScale(a));
            addView(pet, new LayoutParams(Ui.dp(a, 92), Ui.dp(a, 92)));
            setTranslationX(Store.p(a).getFloat("pet_dx", 0f));
            setTranslationY(Store.p(a).getFloat("pet_dy", 0f));
            final float[] d = new float[4];
            final boolean[] moved = {false};
            final Runnable longPress = () -> { moved[0] = true; a.startActivity(new Intent(a, PetActivity.class)); };
            pet.setOnTouchListener((v, e) -> {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        d[0] = e.getRawX(); d[1] = e.getRawY(); d[2] = getTranslationX(); d[3] = getTranslationY();
                        moved[0] = false;
                        postDelayed(longPress, 700);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(e.getRawX() - d[0]) + Math.abs(e.getRawY() - d[1]) > Ui.dp(a, 10)) { moved[0] = true; removeCallbacks(longPress); }
                        if (moved[0]) {
                            ViewGroup p = (ViewGroup) getParent();
                            float nx = d[2] + e.getRawX() - d[0], ny = d[3] + e.getRawY() - d[1];
                            setTranslationX(Math.max(-(p.getWidth() - getWidth()), Math.min(0, nx)));
                            setTranslationY(Math.max(-(p.getHeight() - getHeight() - Ui.dp(a, 140)), Math.min(Ui.dp(a, 60), ny)));
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        removeCallbacks(longPress);
                        if (moved[0]) Store.p(a).edit().putFloat("pet_dx", getTranslationX()).putFloat("pet_dy", getTranslationY()).apply();
                        else { pet.jump(); Pet.react(a, "tap"); }
                        return true;
                    default:
                        removeCallbacks(longPress);
                        return true;
                }
            });
            postDelayed(idle, 60000);
            setVisibility(Pet.enabled(a) ? View.VISIBLE : View.GONE);
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            if (visibility == View.VISIBLE) setVisibility(Pet.enabled(act) ? View.VISIBLE : View.GONE);
        }

        void say(String text, int mood) {
            if (!Pet.enabled(act)) return;
            bubble.setText(text);
            bubble.setVisibility(View.VISIBLE);
            bubble.setAlpha(0f);
            bubble.setScaleX(0.6f);
            bubble.setScaleY(0.6f);
            bubble.setPivotX(bubble.getWidth());
            bubble.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320).setInterpolator(new OvershootInterpolator(2f)).start();
            pet.setMood(mood, 2800);
            pet.jump();
            removeCallbacks(hide);
            postDelayed(hide, Math.max(3200, text.length() * 75L));
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            removeCallbacks(hide);
            removeCallbacks(idle);
        }
    }

    public static void attach(Activity a) {
        Ui.load(a);
        ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
        if (decor.findViewWithTag("pet_host") != null) return;
        FrameLayout host = new FrameLayout(a);
        host.setTag("pet_host");
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        lp.setMargins(0, 0, Ui.dp(a, 10), Ui.dp(a, 96));
        host.addView(new Box(a), lp);
        decor.addView(host, new FrameLayout.LayoutParams(-1, -1));
    }

    public static void say(Activity a, String text, int mood) {
        View h = a.getWindow().getDecorView().findViewWithTag("pet_host");
        if (h instanceof FrameLayout && ((FrameLayout) h).getChildCount() > 0 && ((FrameLayout) h).getChildAt(0) instanceof Box) ((Box) ((FrameLayout) h).getChildAt(0)).say(text, mood);
    }
}
