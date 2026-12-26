package com.fitlife.app;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.util.Calendar;
import java.util.Locale;
import java.util.function.Consumer;

/** Время тренировки, место зала и расчёт дороги пешком. Всё работает по GPS, интернет и платные сервисы не нужны. */
public final class Gym {
    /** Во сколько раз реальная дорога длиннее прямой линии. */
    public static final double DETOUR = 1.3;
    /** Скорость шага: 5 км/ч в метрах за минуту. */
    public static final double SPEED = 5000.0 / 60.0;
    /** Запас на раздевалку, минут. */
    public static final int BUFFER = 5;

    // ---------- время тренировки ----------

    public static boolean hasTime(Context c) { return Store.p(c).getInt("gym_h", -1) >= 0; }

    public static int hour(Context c) { return Store.p(c).getInt("gym_h", 18); }

    public static int minute(Context c) { return Store.p(c).getInt("gym_m", 0); }

    public static void setTime(Context c, int h, int m) {
        Store.p(c).edit().putInt("gym_h", h).putInt("gym_m", m).apply();
    }

    public static String timeStr(int h, int m) { return String.format(Locale.US, "%02d:%02d", h, m); }

    // ---------- место зала ----------

    public static boolean hasPlace(Context c) { return Store.p(c).contains("gym_lat") && Store.p(c).contains("gym_lon"); }

    public static void setPlace(Context c, double lat, double lon) {
        Store.p(c).edit().putString("gym_lat", Double.toString(lat)).putString("gym_lon", Double.toString(lon)).apply();
    }

    private static double num(Context c, String key) {
        try { return Double.parseDouble(Store.p(c).getString(key, "0")); } catch (Exception e) { return 0; }
    }

    // ---------- расчёт ----------

    public static float distance(Context c, Location from) {
        float[] r = new float[1];
        Location.distanceBetween(from.getLatitude(), from.getLongitude(), num(c, "gym_lat"), num(c, "gym_lon"), r);
        return r[0];
    }

    public static int walkMinutes(float meters) {
        return Math.max(1, (int) Math.ceil(meters * DETOUR / SPEED));
    }

    public static String distStr(float m) {
        if (m < 1000f) return (Math.round(m / 10f) * 10) + " м";
        return String.format(Locale.US, "%.1f км", m / 1000f);
    }

    /** «Выйти в HH:MM» для расстояния до зала. Пустая строка, если время тренировки не выбрано. */
    public static String leaveHint(Context c, float meters) {
        if (!hasTime(c)) return "";
        int walk = walkMinutes(meters);
        Calendar now = Calendar.getInstance();
        Calendar tr = (Calendar) now.clone();
        tr.set(Calendar.HOUR_OF_DAY, hour(c));
        tr.set(Calendar.MINUTE, minute(c));
        tr.set(Calendar.SECOND, 0);
        tr.set(Calendar.MILLISECOND, 0);
        boolean tomorrow = false;
        if (now.after(tr)) {
            tr.add(Calendar.DAY_OF_YEAR, 1);
            tomorrow = true;
        }
        Calendar leave = (Calendar) tr.clone();
        leave.add(Calendar.MINUTE, -(walk + BUFFER));
        if (!tomorrow && !now.before(leave)) return "Пора выходить!";
        String t = timeStr(leave.get(Calendar.HOUR_OF_DAY), leave.get(Calendar.MINUTE));
        return (tomorrow ? "Завтра выйти в " : "Выйти в ") + t;
    }

    // ---------- GPS ----------

    public static boolean hasPerm(Context c) {
        return c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /** Последнее известное положение телефона без включения GPS (бесплатно для батареи), либо null. */
    public static Location lastKnown(Context c) {
        if (!hasPerm(c)) return null;
        try {
            LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
            if (lm == null) return null;
            Location best = null;
            for (String p : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
            return best;
        } catch (Exception e) {
            return null;
        }
    }

    /** Строка для главного экрана: время тренировки и, если известно положение, когда выходить. */
    public static String homeLine(Context c) {
        if (!hasTime(c)) return "";
        String s = "Тренировка в " + timeStr(hour(c), minute(c));
        if (!hasPlace(c)) return s;
        Location l = lastKnown(c);
        if (l == null || System.currentTimeMillis() - l.getTime() > 3L * 3600000L) return s;
        String hint = leaveHint(c, distance(c, l));
        return hint.isEmpty() ? s : s + " · " + hint;
    }

    private static float acc(Location l) { return l.hasAccuracy() ? l.getAccuracy() : 9999f; }

    /**
     * Определяет текущее положение по GPS (и сети, если она есть). Ждёт до 30 секунд лучшей точности.
     * Разрешение на геолокацию должно быть уже выдано. Если определить не удалось, вернёт null.
     */
    public static void fix(final Context c, final Consumer<Location> cb) {
        final LocationManager lm = (LocationManager) c.getSystemService(Context.LOCATION_SERVICE);
        final Handler h = new Handler(Looper.getMainLooper());
        final Location[] best = {null};
        final boolean[] done = {false};
        final LocationListener[] ls = new LocationListener[1];
        final Runnable[] finish = new Runnable[1];
        finish[0] = () -> {
            if (done[0]) return;
            done[0] = true;
            h.removeCallbacks(finish[0]);
            try { if (lm != null && ls[0] != null) lm.removeUpdates(ls[0]); } catch (Exception ignored) { }
            cb.accept(best[0]);
        };
        ls[0] = new LocationListener() {
            @Override public void onLocationChanged(Location l) {
                if (best[0] == null || acc(l) < acc(best[0])) best[0] = l;
                if (acc(l) <= 40f) finish[0].run();
            }
            @Override public void onStatusChanged(String provider, int status, Bundle extras) { }
            @Override public void onProviderEnabled(String provider) { }
            @Override public void onProviderDisabled(String provider) { }
        };
        boolean any = false;
        if (lm != null) {
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
                try {
                    if (lm.isProviderEnabled(p)) {
                        lm.requestLocationUpdates(p, 0L, 0f, ls[0], Looper.getMainLooper());
                        any = true;
                    }
                } catch (Exception ignored) { }
            }
        }
        if (!any) {
            done[0] = true;
            cb.accept(null);
            return;
        }
        h.postDelayed(finish[0], 30000L);
    }
}
