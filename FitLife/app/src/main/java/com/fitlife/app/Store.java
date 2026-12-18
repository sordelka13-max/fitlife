package com.fitlife.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.List;

public final class Store {
    public static SharedPreferences p(Context c) { return c.getSharedPreferences("fitlife", Context.MODE_PRIVATE); }

    public static String today() { return com.fitlife.app.food.Store.key(Calendar.getInstance()); }

    public static int water(Context c, String key) { return p(c).getInt("water_" + key, 0); }

    public static int waterGoal(Context c) { return p(c).getInt("gw", 2000); }

    public static void addWater(Context c, int ml) { p(c).edit().putInt("water_" + today(), Math.max(0, water(c, today()) + ml)).apply(); }

    public static JSONArray weights(Context c) {
        try { return new JSONArray(p(c).getString("weights", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    public static void addWeight(Context c, double kg) {
        JSONArray a = weights(c), out = new JSONArray();
        String k = today();
        for (int i = 0; i < a.length(); i++) if (!k.equals(a.optJSONObject(i).optString("d"))) out.put(a.optJSONObject(i));
        try { JSONObject o = new JSONObject(); o.put("d", k); o.put("w", kg); out.put(o); } catch (Exception ignored) { }
        p(c).edit().putString("weights", out.toString()).apply();
    }

    private static boolean worked(List<JSONObject> fin, Calendar d) {
        Calendar s = (Calendar) d.clone();
        s.set(Calendar.HOUR_OF_DAY, 0); s.set(Calendar.MINUTE, 0); s.set(Calendar.SECOND, 0); s.set(Calendar.MILLISECOND, 0);
        long a = s.getTimeInMillis(), b = a + 86400000L;
        for (JSONObject x : fin) if (x.optLong("id") >= a && x.optLong("id") < b) return true;
        return false;
    }

    /** Дней подряд, в которые что-то записано: еда, вода или тренировка. */
    public static int streak(Context c) {
        JSONObject fd = com.fitlife.app.food.Store.db(c);
        List<JSONObject> fin = com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(c));
        Calendar d = Calendar.getInstance();
        int n = 0;
        for (int i = 0; i < 365; i++) {
            String k = com.fitlife.app.food.Store.key(d);
            boolean act = com.fitlife.app.food.Store.day(fd, k).length() > 0 || water(c, k) > 0 || worked(fin, d);
            if (act) n++; else if (i > 0) break;
            d.add(Calendar.DAY_OF_YEAR, -1);
        }
        return n;
    }

    public static int weekWorkouts(Context c) {
        long ws = com.fitlife.app.lift.Store.weekStart();
        int n = 0;
        for (JSONObject s : com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(c))) if (s.optLong("id") >= ws) n++;
        return n;
    }

    public static String fmtL(int ml) { return String.format(java.util.Locale.US, "%.1f", ml / 1000.0); }
}
