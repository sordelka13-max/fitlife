package com.fitlife.app.lift;

import com.fitlife.app.R;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class Store {
    public static final String[][] LIB = {
            {"Жим лёжа", "Грудь"}, {"Жим гантелей", "Грудь"}, {"Разведение гантелей лёжа", "Грудь"}, {"Отжимания на брусьях", "Грудь"},
            {"Жим штанги на наклонной скамье", "Грудь"}, {"Жим гантелей на наклонной скамье", "Грудь"}, {"Жим на наклонной скамье головой вниз", "Грудь"}, {"Жим лёжа в Смите", "Грудь"},
            {"Жим в Смите на наклонной скамье", "Грудь"}, {"Жим в тренажёре сидя (грудь)", "Грудь"}, {"Жим в рычажном тренажёре (грудь)", "Грудь"}, {"Сведение рук в тренажёре (бабочка)", "Грудь"},
            {"Сведение рук на блоках (кроссовер)", "Грудь"}, {"Сведение рук на нижних блоках", "Грудь"}, {"Разведение гантелей на наклонной скамье", "Грудь"}, {"Пуловер с гантелью", "Грудь"},
            {"Отжимания от пола", "Грудь"}, {"Отжимания с упором ног на скамью", "Грудь"},
            {"Подтягивания", "Спина"}, {"Вертикальная тяга обратным хватом", "Спина"}, {"Тяга гантелей в наклоне", "Спина"}, {"Горизонтальная тяга", "Спина"},
            {"Становая тяга", "Спина"}, {"Подтягивания широким хватом", "Спина"}, {"Подтягивания обратным хватом", "Спина"}, {"Подтягивания в гравитроне", "Спина"},
            {"Вертикальная тяга широким хватом", "Спина"}, {"Вертикальная тяга узким хватом", "Спина"}, {"Тяга штанги в наклоне", "Спина"}, {"Тяга Т-грифа", "Спина"},
            {"Тяга гантели одной рукой в упоре", "Спина"}, {"Тяга в рычажном тренажёре", "Спина"}, {"Тяга в тренажёре с упором в грудь", "Спина"}, {"Тяга прямыми руками на верхнем блоке", "Спина"},
            {"Гиперэкстензия", "Спина"}, {"Становая тяга сумо", "Спина"}, {"Шраги со штангой", "Спина"}, {"Шраги с гантелями", "Спина"},
            {"Шраги в тренажёре", "Спина"},
            {"Подъём штанги на бицепс", "Руки"}, {"Подъём гантелей сидя", "Руки"}, {"Разгибания со штангой лёжа", "Руки"}, {"Разгибания на блоке", "Руки"},
            {"Подъём EZ-штанги на бицепс", "Руки"}, {"Молотковые сгибания", "Руки"}, {"Сгибания на скамье Скотта", "Руки"}, {"Сгибания рук в тренажёре", "Руки"},
            {"Сгибания на нижнем блоке", "Руки"}, {"Концентрированные сгибания", "Руки"}, {"Подъём гантелей на наклонной скамье", "Руки"}, {"Французский жим с гантелями", "Руки"},
            {"Жим узким хватом", "Руки"}, {"Обратные отжимания от скамьи", "Руки"}, {"Отжимания узким хватом", "Руки"}, {"Разгибания с канатной рукоятью", "Руки"},
            {"Разгибания рук в тренажёре", "Руки"}, {"Разгибания из-за головы с гантелью", "Руки"}, {"Разгибания одной рукой на блоке", "Руки"}, {"Сгибания запястий со штангой", "Руки"},
            {"Разгибания запястий со штангой", "Руки"},
            {"Жим штанги сидя", "Плечи"}, {"Махи в стороны и перед собой", "Плечи"}, {"Жим штанги стоя", "Плечи"}, {"Жим гантелей сидя", "Плечи"},
            {"Жим Арнольда", "Плечи"}, {"Жим от плеч в тренажёре", "Плечи"}, {"Жим в Смите сидя", "Плечи"}, {"Махи гантелями в стороны", "Плечи"},
            {"Махи гантелями перед собой", "Плечи"}, {"Махи в сторону на нижнем блоке", "Плечи"}, {"Махи в стороны в тренажёре", "Плечи"}, {"Разведение гантелей в наклоне", "Плечи"},
            {"Обратные разведения в тренажёре", "Плечи"}, {"Тяга к лицу на верхнем блоке", "Плечи"}, {"Тяга штанги к подбородку", "Плечи"},
            {"Приседания со штангой", "Ноги"}, {"Разгибания на ноги", "Ноги"}, {"Выпады", "Ноги"}, {"Жим ногами", "Ноги"},
            {"Румынская тяга", "Ноги"}, {"Приседания в Смите", "Ноги"}, {"Фронтальные приседания", "Ноги"}, {"Гоблет-приседания", "Ноги"},
            {"Болгарские сплит-приседания", "Ноги"}, {"Гакк-приседания", "Ноги"}, {"Выпады с гантелями", "Ноги"}, {"Зашагивания на платформу", "Ноги"},
            {"Сгибания ног лёжа", "Ноги"}, {"Сгибания ног сидя", "Ноги"}, {"Становая тяга на прямых ногах", "Ноги"}, {"Наклоны со штангой (доброе утро)", "Ноги"},
            {"Подъём на носки стоя", "Ноги"}, {"Подъём на носки сидя", "Ноги"}, {"Подъём на носки в жиме ногами", "Ноги"}, {"Разведение ног в тренажёре", "Ноги"},
            {"Сведение ног в тренажёре", "Ноги"}, {"Ягодичный мостик", "Ноги"}, {"Ягодичный мостик со штангой", "Ноги"}, {"Отведение ноги на нижнем блоке", "Ноги"},
            {"Отведение ноги назад в тренажёре", "Ноги"},
            {"Скручивания", "Пресс"}, {"Подъём ног в висе", "Пресс"}, {"Подъём колен в висе", "Пресс"}, {"Скручивания на наклонной скамье", "Пресс"},
            {"Скручивания на верхнем блоке", "Пресс"}, {"Скручивания в тренажёре", "Пресс"}, {"Обратные скручивания", "Пресс"}, {"Подъём ног лёжа", "Пресс"},
            {"Русский твист", "Пресс"}, {"Ролик для пресса", "Пресс"}, {"Рубка дров на блоке", "Пресс"}, {"Планка", "Пресс"},
            {"Боковая планка", "Пресс"},
            {"Фермерская прогулка", "Другое"}, {"Махи гирей", "Другое"}};
    public static final String[][] TPL = {
            {"Грудь · Бицепс", "Разведение гантелей лёжа|Жим лёжа|Жим гантелей|Подъём штанги на бицепс|Подъём гантелей сидя"},
            {"Спина · Трицепс", "Подтягивания|Вертикальная тяга обратным хватом|Тяга гантелей в наклоне|Горизонтальная тяга|Разгибания со штангой лёжа|Разгибания на блоке"},
            {"Плечи · Ноги", "Махи в стороны и перед собой|Жим штанги сидя|Разгибания на ноги|Выпады|Жим ногами"}};

    public static SharedPreferences p(Context c) { return c.getSharedPreferences("fitlife", Context.MODE_PRIVATE); }

    public static void put(JSONObject o, String k, Object v) { try { o.put(k, v); } catch (Exception ignored) { } }

    public static JSONArray arr(JSONObject o, String k) {
        JSONArray a = o.optJSONArray(k);
        if (a == null) { a = new JSONArray(); put(o, k, a); }
        return a;
    }

    public static JSONObject db(Context c) {
        try { String s = p(c).getString("lift_db", null); if (s != null) return new JSONObject(s); } catch (Exception ignored) { }
        return new JSONObject();
    }

    public static void save(Context c, JSONObject d) { p(c).edit().putString("lift_db", d.toString()).apply(); }

    public static String fmt(double w) { return w == Math.rint(w) ? String.valueOf((long) w) : String.format(Locale.US, "%.1f", w); }

    public static double est(double w, double r) { return w * (1 + r / 30.0); }

    public static JSONObject active(JSONObject d) {
        JSONArray s = arr(d, "sessions");
        for (int i = 0; i < s.length(); i++) { JSONObject x = s.optJSONObject(i); if (x != null && x.optLong("end") == 0) return x; }
        return null;
    }

    public static List<JSONObject> finished(JSONObject d) {
        List<JSONObject> out = new ArrayList<>();
        JSONArray s = arr(d, "sessions");
        for (int i = 0; i < s.length(); i++) { JSONObject x = s.optJSONObject(i); if (x != null && x.optLong("end") > 0) out.add(x); }
        Collections.sort(out, new Comparator<JSONObject>() {
            public int compare(JSONObject a, JSONObject b) { return Long.compare(b.optLong("id"), a.optLong("id")); }
        });
        return out;
    }

    public static JSONObject lastEx(JSONObject d, String name) {
        for (JSONObject s : finished(d)) {
            JSONArray ea = arr(s, "ex");
            for (int i = 0; i < ea.length(); i++) {
                JSONObject e = ea.optJSONObject(i);
                if (e != null && name.equals(e.optString("n")) && arr(e, "s").length() > 0) return e;
            }
        }
        return null;
    }

    public static JSONObject newEx(JSONObject d, String name) {
        JSONObject e = new JSONObject();
        put(e, "n", name);
        JSONArray ss = new JSONArray();
        JSONObject last = lastEx(d, name);
        if (last != null) {
            JSONArray ls = arr(last, "s");
            for (int i = 0; i < ls.length(); i++) {
                JSONObject t = ls.optJSONObject(i), n = new JSONObject();
                put(n, "w", t.optDouble("w")); put(n, "r", t.optInt("r")); put(n, "d", false);
                ss.put(n);
            }
        }
        if (ss.length() == 0) { JSONObject n = new JSONObject(); put(n, "w", 0.0); put(n, "r", 10); put(n, "d", false); ss.put(n); }
        put(e, "s", ss);
        return e;
    }

    public static JSONObject start(Context c, JSONObject d, String name, String[] ex) {
        JSONObject s = new JSONObject();
        put(s, "id", System.currentTimeMillis()); put(s, "end", 0L); put(s, "name", name);
        JSONArray ea = new JSONArray();
        for (String n : ex) ea.put(newEx(d, n));
        put(s, "ex", ea);
        arr(d, "sessions").put(s);
        save(c, d);
        return s;
    }

    public static List<String[]> library(JSONObject d) {
        List<String[]> out = new ArrayList<>();
        for (String[] x : LIB) out.add(x);
        JSONArray cu = arr(d, "custom");
        for (int i = 0; i < cu.length(); i++) {
            JSONObject o = cu.optJSONObject(i);
            if (o == null) continue;
            String nm = o.optString("n");
            boolean dup = false;
            for (String[] x : LIB) if (x[0].equalsIgnoreCase(nm)) { dup = true; break; }
            if (!dup) out.add(new String[]{nm, o.optString("g", "Другое")});
        }
        return out;
    }

    public static void addCustom(Context c, JSONObject d, String name) { addCustom(c, d, name, "Другое"); }

    public static void addCustom(Context c, JSONObject d, String name, String group) {
        JSONObject o = new JSONObject();
        put(o, "n", name); put(o, "g", group);
        arr(d, "custom").put(o);
        save(c, d);
    }

    /** {максимальный вес, лучший расчётный 1ПМ} по завершённым тренировкам. */
    public static double[] best(JSONObject d, String name) {
        double mw = 0, m1 = 0;
        for (JSONObject s : finished(d)) {
            JSONArray ea = arr(s, "ex");
            for (int i = 0; i < ea.length(); i++) {
                JSONObject e = ea.optJSONObject(i);
                if (e == null || !name.equals(e.optString("n"))) continue;
                JSONArray ss = arr(e, "s");
                for (int j = 0; j < ss.length(); j++) {
                    JSONObject t = ss.optJSONObject(j);
                    if (t == null || !t.optBoolean("d")) continue;
                    mw = Math.max(mw, t.optDouble("w")); m1 = Math.max(m1, est(t.optDouble("w"), t.optInt("r")));
                }
            }
        }
        return new double[]{mw, m1};
    }

    public static double volume(JSONObject s) {
        double v = 0;
        JSONArray ea = arr(s, "ex");
        for (int i = 0; i < ea.length(); i++) {
            JSONArray ss = arr(ea.optJSONObject(i), "s");
            for (int j = 0; j < ss.length(); j++) { JSONObject t = ss.optJSONObject(j); if (t.optBoolean("d")) v += t.optDouble("w") * t.optInt("r"); }
        }
        return v;
    }

    public static int sets(JSONObject s) {
        int n = 0;
        JSONArray ea = arr(s, "ex");
        for (int i = 0; i < ea.length(); i++) {
            JSONArray ss = arr(ea.optJSONObject(i), "s");
            for (int j = 0; j < ss.length(); j++) if (ss.optJSONObject(j).optBoolean("d")) n++;
        }
        return n;
    }

    public static long weekStart() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DAY_OF_YEAR, -((c.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        return c.getTimeInMillis();
    }
}
