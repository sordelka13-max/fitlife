package com.fitlife.app.pet;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.fitlife.app.Store;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

/** Состояние питомца: монеты, образы и реплики на разные ситуации. */
public final class Pet {
    public static final String[] IDS = {"classic", "streamer", "cabbage", "gym", "chef", "pirate", "astro", "ninja", "king"};
    public static final String[] NAMES = {"Классика", "Стример", "Капустка", "Качок", "Шеф", "Пират", "Космонавт", "Ниндзя", "Король"};
    public static final int[] PRICE = {0, 40, 30, 50, 25, 45, 60, 55, 80};
    private static final Random R = new Random();
    private static long last;
    private static Bitmap customCache;
    private static long customStamp = -1;

    private static SharedPreferences p(Context c) { return Store.p(c); }

    public static int coins(Context c) { return p(c).getInt("coins", 0); }

    public static void addCoins(Context c, int n) { p(c).edit().putInt("coins", Math.max(0, coins(c) + n)).apply(); }

    public static int records(Context c) { return p(c).getInt("prs_total", 0); }

    public static String name(Context c) { return p(c).getString("pet_name", "Серийчик"); }

    public static boolean enabled(Context c) { return p(c).getBoolean("pet_on", true); }

    public static void setEnabled(Context c, boolean on) { p(c).edit().putBoolean("pet_on", on).apply(); }

    public static String owner(Context c) { return p(c).getString("owner", "Игрок"); }

    public static boolean owned(Context c, String id) { return id.equals("classic") || ("," + p(c).getString("owned", "") + ",").contains("," + id + ","); }

    public static boolean buy(Context c, int i) {
        String id = IDS[i];
        if (owned(c, id) || coins(c) < PRICE[i]) return false;
        addCoins(c, -PRICE[i]);
        p(c).edit().putString("owned", p(c).getString("owned", "") + "," + id).apply();
        return true;
    }

    public static String skin(Context c) { return p(c).getString("skin", "classic"); }

    public static void setSkin(Context c, String id) { p(c).edit().putString("skin", id).apply(); }

    public static int stage(Context c) {
        int s = p(c).getInt("streak_cache", 0);
        return s >= 30 ? 3 : s >= 7 ? 2 : s >= 3 ? 1 : 0;
    }

    public static float stageScale(Context c) { return new float[]{0.88f, 1f, 1.1f, 1.2f}[stage(c)]; }

    public static Bitmap custom(Context c) {
        File f = new File(c.getFilesDir(), "pet_skin.png");
        if (!f.exists()) return null;
        if (customCache == null || customStamp != f.lastModified()) {
            customCache = BitmapFactory.decodeFile(f.getPath());
            customStamp = f.lastModified();
        }
        return customCache;
    }

    public static void saveCustom(Context c, Bitmap b) {
        try {
            int m = Math.max(b.getWidth(), b.getHeight());
            float k = Math.min(1f, 320f / m);
            Bitmap s = Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * k)), Math.max(1, Math.round(b.getHeight() * k)), true);
            FileOutputStream o = new FileOutputStream(new File(c.getFilesDir(), "pet_skin.png"));
            s.compress(Bitmap.CompressFormat.PNG, 100, o);
            o.close();
            customCache = null;
            p(c).edit().putString("owned", p(c).getString("owned", "") + ",custom").putString("skin", "custom").apply();
        } catch (Exception ignored) { }
    }

    private static String pick(String... a) { return a[R.nextInt(a.length)]; }

    public static void reactFood(Activity a) {
        double[] t = com.fitlife.app.food.Store.totals(com.fitlife.app.food.Store.day(com.fitlife.app.food.Store.db(a), Store.today())), g = com.fitlife.app.food.Store.goals(a);
        react(a, t[0] > g[0] * 1.05 ? "food_over" : t[1] >= g[1] ? "food_protein" : "food");
    }

    public static void reactSleep(Activity a) {
        int m = com.fitlife.app.food.Store.sleepMin(com.fitlife.app.food.Store.sleep(a, Store.today()));
        react(a, m >= 420 ? "sleep_good" : "sleep_bad");
    }

    public static void react(Activity a, String ev) {
        int mood = 1;
        String text;
        switch (ev) {
            case "pr":
                addCoins(a, 10);
                p(a).edit().putInt("prs_total", records(a) + 1).apply();
                mood = 5;
                text = pick("РЕКОРД! Железо в шоке", "Новый личник! Ты машина", "Вот это вес! Держи монеты", "Побит рекорд, я аж вспыхнул") + "  +10 монет";
                break;
            case "workout_done":
                addCoins(a, 3);
                mood = 5;
                text = pick("Тренировка закрыта!", "Отработал на пять. Пора есть и спать", "Вот это огонь. Завтра повторим") + "  +3 монеты";
                break;
            case "set_done":
                text = pick("Подход есть!", "Красавчик, так держать", "Железо тебя боится", "Не забывай дышать", "Ещё один, и я стану ярче");
                break;
            case "water":
                text = pick("Буль-буль!", "Водичка — это жизнь", "Ещё глоточек, и я не засохну");
                break;
            case "food":
                text = pick("Записал. Вкусно было?", "Учёт — это сила", "Так держать, всё под контролем");
                break;
            case "food_protein":
                text = pick("Белка набрал — мышцы довольны", "Белковая норма закрыта!");
                break;
            case "food_over":
                mood = 2;
                text = pick("Ого, калорий многовато... завтра компенсируем", "Норма пройдена. Я не осуждаю, я просто горю", "Может, хватит на сегодня?");
                break;
            case "sleep_good":
                text = pick("Выспался? Готов к подвигам", "Сон — лучшая добавка к тренировке");
                break;
            case "sleep_bad":
                mood = 3;
                text = pick("Мало спал... зевни за меня", "Сон подкачал. Сегодня лучше пораньше лечь");
                break;
            case "tap":
                mood = new int[]{1, 4, 6}[R.nextInt(3)];
                text = pick("Не щекочи, я пламенный!", "Я не горю на работе, я горю по жизни", "Серия — это моя еда", "Хочешь монет? Побей рекорд!", "Мы с тобой сила", "Тут тепло, да? Это я");
                break;
            case "idle":
                mood = R.nextInt(3) == 0 ? 3 : 1;
                text = pick("Как насчёт стакана воды?", "Я скучаю по тренировкам", "Серия не сама себя продлит", "Пора что-нибудь записать", "Растяжку никто не отменял");
                break;
            case "open": {
                long now = System.currentTimeMillis();
                if (now - p(a).getLong("last_open", 0) < 600000) return;
                p(a).edit().putLong("last_open", now).apply();
                int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY), streak = p(a).getInt("streak_cache", 0);
                List<JSONObject> fin = com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(a));
                long days = fin.isEmpty() ? 99 : (now - fin.get(0).optLong("id")) / 86400000L;
                if (days >= 3 && !fin.isEmpty()) { mood = 2; text = "Давно не тренировались: " + days + " дн. Я начинаю остывать..."; }
                else if (streak >= 3) text = "Серия " + streak + " дн.! Не дай ей погаснуть";
                else if (h < 5) text = "Ночью надо спать, а не считать калории";
                else if (h < 12) text = pick("Доброе утро! Я уже горю, а ты?", "Утро! Зарядка сама себя не сделает");
                else if (h < 18) text = pick("Добрый день! Что на тренировку?", "День в разгаре, самое время подвигаться");
                else text = pick("Добрый вечер! Как день прошёл?", "Вечер. Время ужина, но с умом");
                break;
            }
            default:
                return;
        }
        boolean minor = ev.equals("set_done") || ev.equals("idle") || ev.equals("water") || ev.equals("food");
        long now = System.currentTimeMillis();
        if (minor && now - last < 3500) return;
        last = now;
        PetHost.say(a, text, mood);
    }
}
