package com.fitlife.app.pet;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

public class PetView extends View {
    int mood;
    String skin;
    float t, jump, scale = 1f;
    Bitmap custom;
    private ValueAnimator loop, jumpA;
    private final Runnable calm = () -> { mood = 0; invalidate(); };

    public PetView(Context c) {
        super(c);
        skin = Pet.skin(c);
        custom = Pet.custom(c);
    }

    public void setSkin(String s) { skin = s; custom = Pet.custom(getContext()); invalidate(); }

    public void setScale(float s) { scale = s; invalidate(); }

    public void setMood(int m, long ms) {
        mood = m;
        removeCallbacks(calm);
        if (ms > 0) postDelayed(calm, ms);
        invalidate();
    }

    public void jump() {
        if (jumpA != null) jumpA.cancel();
        jumpA = ValueAnimator.ofFloat(0f, 1f);
        jumpA.setDuration(520);
        jumpA.addUpdateListener(a -> { jump = (float) Math.sin(Math.PI * (float) a.getAnimatedValue()); invalidate(); });
        jumpA.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        loop = ValueAnimator.ofFloat(0f, 1f);
        loop.setDuration(2600);
        loop.setRepeatCount(ValueAnimator.INFINITE);
        loop.setInterpolator(null);
        loop.addUpdateListener(a -> { t = (float) a.getAnimatedValue(); invalidate(); });
        loop.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (loop != null) loop.cancel();
        if (jumpA != null) jumpA.cancel();
        removeCallbacks(calm);
    }

    @Override
    protected void onDraw(Canvas c) {
        PetArt.draw(c, getWidth() / 2f, getHeight() / 2f + getHeight() * 0.04f, Math.min(getWidth(), getHeight()) * scale, mood, t, skin, jump, custom);
    }
}
