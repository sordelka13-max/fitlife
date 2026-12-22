package com.fitlife.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/** Замеры тела (в сантиметрах) и фото прогресса. Фото лежат только во внутренней памяти приложения. */
public final class Measures {
    public static final String[] KEYS = {"chest", "back", "waist", "hips", "shoulders", "biceps", "thigh"};
    public static final String[] NAMES = {"Грудь", "Спина", "Талия", "Бёдра", "Плечи", "Бицепс", "Бедро"};

    private static JSONArray arr(Context c, String key) {
        try { return new JSONArray(Store.p(c).getString(key, "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    public static JSONArray entries(Context c) { return arr(c, "measures"); }

    private static void copy(JSONObject from, JSONObject to) {
        Iterator<String> it = from.keys();
        while (it.hasNext()) {
            String key = it.next();
            try { to.put(key, from.get(key)); } catch (Exception ignored) { }
        }
    }

    /** Сохраняет замеры за сегодня; если за сегодня уже есть запись, значения дополняются. */
    public static void add(Context c, JSONObject vals) {
        JSONArray a = entries(c), out = new JSONArray();
        String k = Store.today();
        JSONObject merged = new JSONObject();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            if (k.equals(o.optString("d"))) {
                JSONObject old = o.optJSONObject("v");
                if (old != null) copy(old, merged);
            } else {
                out.put(o);
            }
        }
        copy(vals, merged);
        try {
            JSONObject e = new JSONObject();
            e.put("d", k);
            e.put("v", merged);
            out.put(e);
        } catch (Exception ignored) { }
        Store.p(c).edit().putString("measures", out.toString()).apply();
    }

    /** Все значения одного замера по порядку: [{"d": дата, "x": значение}]. */
    public static JSONArray series(Context c, String key) {
        JSONArray a = entries(c), out = new JSONArray();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            JSONObject v = o.optJSONObject("v");
            if (v == null || !v.has(key)) continue;
            try {
                JSONObject p = new JSONObject();
                p.put("d", o.optString("d"));
                p.put("x", v.optDouble(key));
                out.put(p);
            } catch (Exception ignored) { }
        }
        return out;
    }

    public static double last(Context c, String key) {
        JSONArray s = series(c, key);
        return s.length() == 0 ? Double.NaN : s.optJSONObject(s.length() - 1).optDouble("x");
    }

    // ---------- фото ----------

    public static JSONArray photos(Context c) { return arr(c, "photos"); }

    public static File file(Context c, long id, boolean thumb) {
        File d = new File(c.getFilesDir(), "progress");
        if (!d.exists()) d.mkdirs();
        return new File(d, id + (thumb ? "_t.jpg" : ".jpg"));
    }

    private static boolean write(File f, Bitmap b) {
        try (FileOutputStream fo = new FileOutputStream(f)) {
            return b.compress(Bitmap.CompressFormat.JPEG, 88, fo);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean addPhoto(Context c, Bitmap full) {
        long id = System.currentTimeMillis();
        float sc = Math.min(1f, 480f / Math.max(full.getWidth(), full.getHeight()));
        Bitmap th = Bitmap.createScaledBitmap(full, Math.max(1, Math.round(full.getWidth() * sc)), Math.max(1, Math.round(full.getHeight() * sc)), true);
        if (!write(file(c, id, false), full) || !write(file(c, id, true), th)) return false;
        JSONArray a = photos(c);
        try {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("d", Store.today());
            a.put(o);
        } catch (Exception e) {
            return false;
        }
        Store.p(c).edit().putString("photos", a.toString()).apply();
        return true;
    }

    public static void deletePhoto(Context c, long id) {
        JSONArray a = photos(c), out = new JSONArray();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o != null && o.optLong("id") != id) out.put(o);
        }
        file(c, id, false).delete();
        file(c, id, true).delete();
        Store.p(c).edit().putString("photos", out.toString()).apply();
    }

    /** Читает картинку из галереи: учитывает поворот из EXIF и уменьшает до maxSide пикселей по большей стороне. */
    public static Bitmap load(Context c, Uri uri, int maxSide) {
        try {
            int orient = ExifInterface.ORIENTATION_NORMAL;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                if (in != null) orient = new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            } catch (Exception ignored) { }
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, o);
            }
            int s = 1;
            while (Math.max(o.outWidth, o.outHeight) / (s * 2) >= maxSide) s *= 2;
            o.inJustDecodeBounds = false;
            o.inSampleSize = s;
            Bitmap b;
            try (InputStream in = c.getContentResolver().openInputStream(uri)) {
                b = BitmapFactory.decodeStream(in, null, o);
            }
            if (b == null) return null;
            Matrix m = new Matrix();
            if (orient == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
            else if (orient == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
            else if (orient == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
            float sc = Math.min(1f, maxSide / (float) Math.max(b.getWidth(), b.getHeight()));
            if (sc < 1f) m.postScale(sc, sc);
            if (!m.isIdentity()) b = Bitmap.createBitmap(b, 0, 0, b.getWidth(), b.getHeight(), m, true);
            return b;
        } catch (Exception e) {
            return null;
        }
    }
}
