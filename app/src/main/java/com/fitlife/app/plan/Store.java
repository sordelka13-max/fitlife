package com.fitlife.app.plan;

import com.fitlife.app.R;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class Store {
    public static final String TYPE_GYM = "gym";
    public static final String TYPE_SCHOOL = "school";

    public static final String DEFAULT_GYM =
            "# Формат: ДЕНЬ | Название · Подгруппа | эмодзи\n" +
            "# Ниже строками идут упражнения\n" +
            "ВТ | Грудь · Бицепс | \n" +
            "Разведение гантелей лёжа\n" +
            "Жим лёжа\n" +
            "Жим гантелей\n" +
            "Подъём штанги на бицепс\n" +
            "Подъём гантелей сидя\n" +
            "\n" +
            "ЧТ | Спина · Трицепс | \n" +
            "Подтягивания\n" +
            "Вертикальная тяга обратным хватом\n" +
            "Тяга гантелей в наклоне\n" +
            "Горизонтальная тяга\n" +
            "Разгибания со штангой лёжа\n" +
            "Разгибания на блоке\n" +
            "\n" +
            "ВС | Плечи · Ноги | \n" +
            "Махи в стороны и перед собой\n" +
            "Жим штанги сидя\n" +
            "Разгибания на ноги\n" +
            "Выпады\n" +
            "Жим ногами\n";

    public static final String DEFAULT_SCHOOL =
            "# Формат: строка с днём (ПН, ВТ, СР, ЧТ, ПТ, СБ, ВС),\n" +
            "# ниже уроки: 09:00-09:40 Название | Короткое | Кабинет\n" +
            "# Короткое название и кабинет можно не писать\n" +
            "ЧТ\n" +
            "09:00-09:40 Россия - мои горизонты | Россия\n" +
            "10:00-10:40 История | Истор.\n" +
            "11:00-11:40 Биология | Биолог.\n" +
            "12:00-12:40 Обществознание | Общ-зн\n" +
            "13:00-13:40 Алгебра\n" +
            "14:00-14:40 Информатика / Труд | Инф/Труд\n" +
            "14:50-15:30 Литература | Лит-ра\n" +
            "\n" +
            "ПТ\n" +
            "09:00-09:40 Физика\n" +
            "10:00-10:40 История | Истор.\n" +
            "11:00-11:40 Литература | Лит-ра\n" +
            "12:00-12:40 Английский язык | Англ.яз\n" +
            "13:00-13:40 География | Геогр.\n" +
            "14:00-14:40 Химия\n" +
            "14:50-15:30 Русский язык | Рус.яз\n";

    public static class Schedule {
        public String id;
        public String name;
        public String type;
        public String text;
    }

    /** Сохраняет расписание и сразу обновляет все виджеты. */
    public static void saveAndRefresh(Context c, Schedule s) {
        save(c, s);
        Widgets.updateAll(c);
    }

    public static SharedPreferences p(Context c) {
        return c.getSharedPreferences("fitlife", Context.MODE_PRIVATE);
    }

    // первый запуск: переносим старые данные в список расписаний
    public static synchronized void ensureInit(Context c) {
        SharedPreferences sp = p(c);
        if (sp.getBoolean("init3", false)) return;
        String gym = sp.getString("gym", DEFAULT_GYM);
        String school = sp.getString("school", DEFAULT_SCHOOL);
        sp.edit()
                .putString("ids", "1")
                .putInt("next_id", 2)
                .putString("s1_name", "Зал").putString("s1_type", TYPE_GYM).putString("s1_text", gym)
                .putBoolean("init3", true)
                .apply();
    }

    public static Schedule get(Context c, String id) {
        SharedPreferences sp = p(c);
        String type = sp.getString("s" + id + "_type", null);
        if (type == null) return null;
        Schedule s = new Schedule();
        s.id = id;
        s.type = type;
        s.name = sp.getString("s" + id + "_name", "Расписание");
        s.text = sp.getString("s" + id + "_text", "");
        return s;
    }

    public static List<Schedule> all(Context c) {
        ensureInit(c);
        List<Schedule> out = new ArrayList<>();
        String ids = p(c).getString("ids", "");
        if (ids.isEmpty()) return out;
        for (String id : ids.split(",")) {
            if (id.isEmpty()) continue;
            Schedule s = get(c, id);
            if (s != null) out.add(s);
        }
        return out;
    }

    public static Schedule create(Context c, String name, String type, String text) {
        ensureInit(c);
        SharedPreferences sp = p(c);
        int n = sp.getInt("next_id", 3);
        String id = String.valueOf(n);
        String ids = sp.getString("ids", "");
        ids = ids.isEmpty() ? id : ids + "," + id;
        sp.edit()
                .putInt("next_id", n + 1)
                .putString("ids", ids)
                .putString("s" + id + "_name", name)
                .putString("s" + id + "_type", type)
                .putString("s" + id + "_text", text)
                .apply();
        return get(c, id);
    }

    public static void save(Context c, Schedule s) {
        p(c).edit()
                .putString("s" + s.id + "_name", s.name)
                .putString("s" + s.id + "_text", s.text)
                .apply();
    }

    public static void delete(Context c, String id) {
        SharedPreferences sp = p(c);
        StringBuilder sb = new StringBuilder();
        for (String x : sp.getString("ids", "").split(",")) {
            if (x.isEmpty() || x.equals(id)) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        sp.edit()
                .putString("ids", sb.toString())
                .remove("s" + id + "_name")
                .remove("s" + id + "_type")
                .remove("s" + id + "_text")
                .apply();
    }

    // расписание, привязанное к виджету (или первое подходящее по типу)
    public static Schedule scheduleFor(Context c, int wid, String type) {
        ensureInit(c);
        String sid = p(c).getString("w" + wid + "_sched", null);
        if (sid != null) {
            Schedule s = get(c, sid);
            if (s != null && s.type.equals(type)) return s;
        }
        for (Schedule s : all(c)) {
            if (s.type.equals(type)) return s;
        }
        return null;
    }

    public static String textFor(Context c, int wid, String type) {
        Schedule s = scheduleFor(c, wid, type);
        return s == null ? "" : s.text;
    }

    public static String nameFor(Context c, int wid, String type) {
        Schedule s = scheduleFor(c, wid, type);
        if (s != null) return s.name;
        return TYPE_GYM.equals(type) ? "Зал" : "Школа";
    }

    // darkMode: 0 = как в приложении, 1 = тёмная, 2 = светлая; accent: -1 = как в приложении
    public static void saveWidget(Context c, int wid, String schedId, int darkMode, int accent) {
        SharedPreferences.Editor e = p(c).edit();
        if (schedId != null) e.putString("w" + wid + "_sched", schedId);
        e.putInt("w" + wid + "_dark", darkMode);
        e.putInt("w" + wid + "_accent", accent);
        e.apply();
    }

    public static void forgetWidgets(Context c, int[] ids) {
        SharedPreferences.Editor e = p(c).edit();
        for (int id : ids) {
            e.remove("w" + id + "_sched").remove("w" + id + "_dark").remove("w" + id + "_accent")
                    .remove("w" + id + "_tpl").remove("w" + id + "_sel");
            for (int d = 0; d < 7; d++) e.remove("w" + id + "_dn" + d);
        }
        e.apply();
    }

    // ---------- отметки упражнений (по неделям) ----------
    public static int weekKey() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return c.get(java.util.Calendar.YEAR) * 100 + c.get(java.util.Calendar.WEEK_OF_YEAR);
    }

    public static int todayKey() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        return c.get(java.util.Calendar.YEAR) * 10000 + (c.get(java.util.Calendar.MONTH) + 1) * 100
                + c.get(java.util.Calendar.DAY_OF_MONTH);
    }

    public static int doneMask(Context c, int wid, int dow) {
        String v = p(c).getString("w" + wid + "_dn" + dow, null);
        if (v == null) return 0;
        try {
            String[] a = v.split(":");
            if (Integer.parseInt(a[0]) != weekKey()) return 0;
            return Integer.parseInt(a[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    public static void setDoneMask(Context c, int wid, int dow, int mask) {
        p(c).edit().putString("w" + wid + "_dn" + dow, weekKey() + ":" + mask).apply();
    }

    public static void toggleDone(Context c, int wid, int dow, int idx) {
        setDoneMask(c, wid, dow, doneMask(c, wid, dow) ^ (1 << idx));
    }

    // выбранный в виджете день (действует до конца суток)
    public static int getSel(Context c, int wid) {
        String v = p(c).getString("w" + wid + "_sel", null);
        if (v == null) return -1;
        try {
            String[] a = v.split(":");
            if (Integer.parseInt(a[0]) != todayKey()) return -1;
            return Integer.parseInt(a[1]);
        } catch (Exception e) {
            return -1;
        }
    }

    public static void setSel(Context c, int wid, int dow) {
        p(c).edit().putString("w" + wid + "_sel", todayKey() + ":" + dow).apply();
    }

    // ---------- шаблоны виджетов (код) ----------
    public static class Template {
        String id;
        String name;
        String code;
    }

    public static synchronized void ensureTemplates(Context c) {
        SharedPreferences sp = p(c);
        if (sp.getBoolean("tpl_init", false)) return;
        sp.edit()
                .putString("tids", "1")
                .putInt("tnext", 2)
                .putString("t1_name", "Пример: зал").putString("t1_code", Examples.GYM)
                .putBoolean("tpl_init", true)
                .apply();
    }

    public static Template getTemplate(Context c, String id) {
        SharedPreferences sp = p(c);
        String code = sp.getString("t" + id + "_code", null);
        if (code == null) return null;
        Template t = new Template();
        t.id = id;
        t.name = sp.getString("t" + id + "_name", "Шаблон");
        t.code = code;
        return t;
    }

    public static List<Template> templates(Context c) {
        ensureTemplates(c);
        List<Template> out = new ArrayList<>();
        String ids = p(c).getString("tids", "");
        if (ids.isEmpty()) return out;
        for (String id : ids.split(",")) {
            if (id.isEmpty()) continue;
            Template t = getTemplate(c, id);
            if (t != null) out.add(t);
        }
        return out;
    }

    public static Template createTemplate(Context c, String name, String code) {
        ensureTemplates(c);
        SharedPreferences sp = p(c);
        int n = sp.getInt("tnext", 3);
        String id = String.valueOf(n);
        String ids = sp.getString("tids", "");
        ids = ids.isEmpty() ? id : ids + "," + id;
        sp.edit().putInt("tnext", n + 1).putString("tids", ids)
                .putString("t" + id + "_name", name).putString("t" + id + "_code", code).apply();
        return getTemplate(c, id);
    }

    public static void saveTemplate(Context c, Template t) {
        p(c).edit().putString("t" + t.id + "_name", t.name).putString("t" + t.id + "_code", t.code).apply();
    }

    public static void deleteTemplate(Context c, String id) {
        SharedPreferences sp = p(c);
        StringBuilder sb = new StringBuilder();
        for (String x : sp.getString("tids", "").split(",")) {
            if (x.isEmpty() || x.equals(id)) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(x);
        }
        sp.edit().putString("tids", sb.toString()).remove("t" + id + "_name").remove("t" + id + "_code").apply();
    }

    public static Template templateFor(Context c, int wid) {
        ensureTemplates(c);
        String tid = p(c).getString("w" + wid + "_tpl", null);
        if (tid != null) {
            Template t = getTemplate(c, tid);
            if (t != null) return t;
        }
        List<Template> all = templates(c);
        return all.isEmpty() ? null : all.get(0);
    }

    public static void setTemplate(Context c, int wid, String tid) {
        if (tid != null) p(c).edit().putString("w" + wid + "_tpl", tid).apply();
    }

    public static String templateNameFor(Context c, int wid) {
        Template t = templateFor(c, wid);
        return t == null ? "—" : t.name;
    }
}
