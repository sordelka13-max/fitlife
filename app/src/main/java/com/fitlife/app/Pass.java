package com.fitlife.app;

import android.content.Context;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import org.json.JSONObject;

/** Абонемент: проходки (1 проходка = 1 завершённая тренировка), срок действия и номер шкафчика. */
public final class Pass {
    private static final long DAY = 86400000L;

    public static long dayStart(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static int total(Context c) { return Store.p(c).getInt("pass_total", 0); }

    public static long start(Context c) { return Store.p(c).getLong("pass_start", 0L); }

    /** Последний день действия абонемента (начало суток), 0 — срок не задан. */
    public static long end(Context c) { return Store.p(c).getLong("pass_end", 0L); }

    /** Ручная поправка к числу использованных проходок. */
    public static int adj(Context c) { return Store.p(c).getInt("pass_adj", 0); }

    public static boolean hasVisits(Context c) { return total(c) > 0; }

    public static boolean hasTerm(Context c) { return end(c) > 0; }

    public static boolean configured(Context c) { return hasVisits(c) || hasTerm(c); }

    public static void save(Context c, int total, long start, long end) {
        boolean newStart = start != start(c);
        android.content.SharedPreferences.Editor e = Store.p(c).edit();
        e.putInt("pass_total", Math.max(0, total));
        e.putLong("pass_start", start);
        e.putLong("pass_end", end);
        if (newStart) e.putInt("pass_adj", 0);
        e.apply();
    }

    public static void addAdj(Context c, int d) {
        Store.p(c).edit().putInt("pass_adj", adj(c) + d).apply();
    }

    /** Сколько проходок использовано: завершённые тренировки в период абонемента плюс ручная поправка. */
    public static int used(Context c) {
        long s = start(c), e = end(c);
        long lim = e > 0 ? e + DAY : Long.MAX_VALUE;
        int n = 0;
        for (JSONObject x : com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(c))) {
            long id = x.optLong("id");
            if (id >= s && id < lim) n++;
        }
        return Math.max(0, n + adj(c));
    }

    public static int left(Context c) { return Math.max(0, total(c) - used(c)); }

    /** Дней до конца срока, считая сегодняшний. 0 и меньше — срок истёк. */
    public static int daysLeft(Context c) {
        long t = dayStart(System.currentTimeMillis());
        return (int) (Math.round((end(c) - t) / (double) DAY) + 1);
    }

    /** 0 — всё хорошо, 1 — скоро закончится, 2 — закончилось. */
    public static int level(Context c) {
        int lv = 0;
        if (hasVisits(c)) {
            int l = left(c);
            lv = Math.max(lv, l == 0 ? 2 : l <= 2 ? 1 : 0);
        }
        if (hasTerm(c)) {
            int d = daysLeft(c);
            lv = Math.max(lv, d <= 0 ? 2 : d <= 3 ? 1 : 0);
        }
        return lv;
    }

    public static String plural(int n, String one, String few, String many) {
        int a = Math.abs(n) % 100, b = a % 10;
        if (a > 10 && a < 20) return many;
        if (b == 1) return one;
        if (b >= 2 && b <= 4) return few;
        return many;
    }

    public static String visitsWord(int n) { return plural(n, "проходка", "проходки", "проходок"); }

    public static String daysWord(int n) { return plural(n, "день", "дня", "дней"); }

    public static String date(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        return String.format(Locale.US, "%02d.%02d.%04d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
    }

    public static String dateTime(long t) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(t);
        return String.format(Locale.US, "%02d.%02d в %02d:%02d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
    }

    /** Короткая строка для главного экрана и раздела «Ещё». */
    public static String summary(Context c) {
        List<String> parts = new ArrayList<>();
        if (hasVisits(c)) {
            int l = left(c);
            parts.add("осталось " + l + " из " + total(c) + " " + visitsWord(total(c)));
        }
        if (hasTerm(c)) {
            int d = daysLeft(c);
            parts.add(d <= 0 ? "срок истёк" : d + " " + daysWord(d) + " до конца");
        }
        if (parts.isEmpty()) return "не настроен";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(" · ");
            sb.append(parts.get(i));
        }
        return sb.toString();
    }

    public static String locker(Context c) { return Store.p(c).getString("locker", ""); }

    public static String lockerNote(Context c) { return Store.p(c).getString("locker_note", ""); }

    public static long lockerTime(Context c) { return Store.p(c).getLong("locker_t", 0L); }

    public static void setLocker(Context c, String number, String note) {
        number = number == null ? "" : number.trim();
        note = note == null ? "" : note.trim();
        if (number.isEmpty()) { clearLocker(c); return; }
        android.content.SharedPreferences.Editor e = Store.p(c).edit();
        e.putString("locker", number);
        e.putString("locker_note", note);
        e.putLong("locker_t", System.currentTimeMillis());
        e.apply();
    }

    public static void clearLocker(Context c) {
        Store.p(c).edit().remove("locker").remove("locker_note").remove("locker_t").apply();
    }
}
