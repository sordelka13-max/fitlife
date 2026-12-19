package com.fitlife.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;

public final class PetStore {
    private static SharedPreferences p(Context c) { return c.getSharedPreferences("fitlife_pet", Context.MODE_PRIVATE); }
    public static int coins(Context c) { return p(c).getInt("coins", 0); }
    public static String outfit(Context c) { return p(c).getString("outfit", "base"); }
    public static String petName(Context c) { return p(c).getString("pet_name", "Серийчик"); }
    public static void setPetName(Context c, String n) { if(n!=null && !n.trim().isEmpty()) p(c).edit().putString("pet_name", n.trim()).apply(); }
    public static String randomLine(Context c) {
        String id=outfit(c);
        String[] lines;
        switch(id) {
            case "rabbit": lines=new String[]{"Я Патрик капусточка! Капуста — моя стихия.","Капустный вайб на максимуме!","Патрик на связи: тренировка будет легендарной."}; break;
            case "mell": lines=new String[]{"Чат, зацените мой лук!","Это не донат, это инвестиция в капусту.","Сегодня раздаю только мотивацию."}; break;
            case "cabbage": lines=new String[]{"Я капустный авторитет!","Где мои витамины?","Ква-ква, это бизнес."}; break;
            case "streamer": lines=new String[]{"Чат, вы это видели?","Донатами не отделаешься!","Я сегодня на хайпе."}; break;
            case "rock": lines=new String[]{"Работаем, команда!","Это не баг, это дисциплина.","Скалой стою за твой прогресс."}; break;
            case "smaev": lines=new String[]{"Техника решает!","Контроль, брат, контроль.","Ещё один чистый подход."}; break;
            case "shrek": lines=new String[]{"Это мой зал, осёл!","Болото подождёт — сначала подход!","Сила огра проснулась."}; break;
            case "cat": lines=new String[]{"Мяу, ещё один рекорд!","Кот одобряет твой прогресс.","Пушистая мощь активирована."}; break;
            case "noob": lines=new String[]{"Новый уровень открыт!","Я новичок только по названию.","+1 к силе, +100 к стилю."}; break;
            case "chicken": lines=new String[]{"Ко-ко-ко, качаемся легко!","Цыпа не пропускает тренировки.","Яйцо силы созрело."}; break;
            case "dino": lines=new String[]{"Р-р-рекорд будет мой!","Древняя сила в деле.","Тираннозавр одобряет подход."}; break;
            case "pirate": lines=new String[]{"Йо-хо-хо, ищем рекорды!","Сокровище — это твой прогресс.","Поднять паруса и гантели!"}; break;
            case "robot": lines=new String[]{"Система: мотивация 100%.","Задача: новый рекорд. Выполняю.","Бип-буп. Отличная работа."}; break;
            case "wizard": lines=new String[]{"Абра-кадабра, плюс сила!","Заклинание на продуктивность.","Магия? Нет, регулярные тренировки."}; break;
            case "racer": lines=new String[]{"На полной скорости к цели!","Пит-стоп? Только после подхода.","Твой прогресс — турбо!"}; break;
            default: lines=new String[]{"Ну что, за рекордами?","Я тут главный по мотивации.","Не забудь про отдых!"};
        }
        return lines[(int)(System.currentTimeMillis()/30000L)%lines.length];
    }
    public static String mood(Context c) { return p(c).getString("mood", "Погнали за рекордами!"); }
    public static void say(Context c, String s) { p(c).edit().putString("mood", s).apply(); }
    public static void reward(Context c, int records) { if (records > 0) p(c).edit().putInt("coins", coins(c) + records * 25).putString("mood", "Новый рекорд! +" + (records * 25) + " монет!").apply(); }
    public static boolean owned(Context c, String id) { return p(c).getBoolean("owned_" + id, id.equals("base")); }
    public static boolean buy(Context c, String id, int cost) { if (owned(c,id)) { equip(c,id); return true; } if (coins(c) < cost) return false; p(c).edit().putInt("coins", coins(c)-cost).putBoolean("owned_"+id,true).putString("outfit",id).putString("mood","Новый лук! Оцените стиль!").apply(); return true; }
    public static void equip(Context c, String id) { if (owned(c,id)) p(c).edit().putString("outfit",id).putString("mood","Образ сменён. Я красавчик!").apply(); }
    // Developer bonus is repeatable: each completed 3-tap sequence grants 100 coins.
    public static boolean developerReward(Context c) {
        p(c).edit()
            .putInt("coins", coins(c) + 100)
            .putString("mood", "Секретка найдена! +100 монет!")
            .apply();
        return true;
    }
    public static String[] dailyIds(Context c) {
        String[] all={"rabbit","mell","rock","smaev","shrek","cat","noob","chicken","dino","pirate","robot","wizard","racer"};
        int day=(int)(System.currentTimeMillis()/86400000L); int start=Math.floorMod(day*7,all.length);
        return new String[]{all[start],all[(start+1)%all.length],all[(start+2)%all.length]};
    }
    public static boolean daily(Context c,String id) { for(String s:dailyIds(c)) if(s.equals(id)) return true; return id.equals("base"); }
    public static String outfitName(Context c) { return name(outfit(c)); }
    public static String name(String id) {
        switch(id){case "rabbit":return "Патрик капусточка";case "mell":return "Мемный стример";case "rock":return "Скала";case "smaev":return "Смаев";case "pixel":return "Пиксельный босс";case "banana":return "Банановый король";case "toilet":return "Унитазный легенда";case "sigma":return "Сигма-режим";case "frog":return "Жабка вайб";case "retro":return "Ретро-геймер";case "chef":return "Шеф мемов";case "space":return "Космонавт";case "shrek":return "Шрек из болота";case "cat":return "Кот-мем";case "noob":return "Нубик-босс";case "chicken":return "Цыплёнок-качок";case "dino":return "Дино-мем";case "pirate":return "Пират рекордов";case "robot":return "Робот-качок";case "wizard":return "Мемный маг";case "racer":return "Гонщик турбо";default:return "Классика";}
    }
    public static int cost(String id){switch(id){case "rabbit":return 170;case "mell":return 220;case "streamer":return 120;case "cabbage":return 180;case "rock":return 190;case "smaev":return 210;case "pixel":return 90;case "banana":return 110;case "toilet":return 150;case "sigma":return 200;case "frog":return 100;case "retro":return 130;case "chef":return 160;case "space":return 220;case "shrek":return 240;case "cat":return 140;case "noob":return 120;case "chicken":return 150;case "dino":return 230;case "pirate":return 190;case "robot":return 210;case "wizard":return 200;case "racer":return 180;default:return 0;}}
}
