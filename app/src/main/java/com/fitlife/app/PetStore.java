package com.fitlife.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class PetStore {
    private static SharedPreferences p(Context c) { return c.getSharedPreferences("fitlife_pet", Context.MODE_PRIVATE); }
    public static int coins(Context c) { return p(c).getInt("coins", 0); }
    public static String outfit(Context c) { return p(c).getString("outfit", "base"); }
    public static String mood(Context c) { return p(c).getString("mood", "В деле!"); }
    public static void say(Context c, String s) { p(c).edit().putString("mood", s).apply(); }
    public static void reward(Context c, int records) { if (records > 0) { p(c).edit().putInt("coins", coins(c) + records * 25).putString("mood", "Ого! Новый рекорд! +" + (records * 25) + " монет").apply(); } }
    public static boolean owned(Context c, String id) { return p(c).getBoolean("owned_" + id, id.equals("base")); }
    public static boolean buy(Context c, String id, int cost) { if (owned(c,id)) { equip(c,id); return true; } if (coins(c) < cost) return false; p(c).edit().putInt("coins", coins(c)-cost).putBoolean("owned_"+id,true).putString("outfit",id).putString("mood","Новый лук! Как вам?").apply(); return true; }
    public static void equip(Context c, String id) { if (owned(c,id)) p(c).edit().putString("outfit",id).putString("mood","Образ на месте 😎").apply(); }
    public static String outfitName(Context c) { String id=outfit(c); if(id.equals("streamer"))return "Мелстрой-стайл"; if(id.equals("cabbage"))return "Патрик-капусточка"; if(id.equals("pixel"))return "Пиксельный босс"; return "Классика"; }
}
