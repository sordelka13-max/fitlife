package com.fitlife.app;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.HapticFeedbackConstants;
import android.view.View;

/** Вибро-отклик приложения: лёгкий «тик» при нажатиях и более заметный при успехах. Выключается в настройках. */
public final class Haptics {
    private Haptics() { }

    public static boolean enabled(Context c) {
        return Store.p(c).getBoolean("haptic", true);
    }

    /** Лёгкий тик на настоящем нажатии (когда палец отпущен на кнопке). */
    public static void tick(View v) {
        if (enabled(v.getContext())) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    /** Праздничная вибрация: рекорд, конец тренировки. */
    public static void success(Context c) {
        if (!enabled(c)) return;
        try {
            Vibrator vb = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (vb == null || !vb.hasVibrator()) return;
            long[] t = {0, 40, 70, 40, 70, 90};
            if (Build.VERSION.SDK_INT >= 26) vb.vibrate(VibrationEffect.createWaveform(t, new int[]{0, 120, 0, 170, 0, 255}, -1));
            else vb.vibrate(t, -1);
        } catch (Exception ignored) { }
    }
}
