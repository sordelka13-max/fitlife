package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.fitlife.app.lift.ChartView;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class MeasureActivity extends Activity {
    private static final int REQ = 91;
    private int metric = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        build();
    }

    private static String f1(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.1f", v);
    }

    private static String shortDate(String d) {
        return d.length() == 8 ? d.substring(6) + "." + d.substring(4, 6) : d;
    }

    private static String fullDate(String d) {
        return d.length() == 8 ? d.substring(6) + "." + d.substring(4, 6) + "." + d.substring(0, 4) : d;
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Замеры и фото", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        Button add = Ui.button(this, "+ Записать замеры", Ui.ACCENT, Color.BLACK);
        root.addView(add, Ui.lp(this, 16));
        add.setOnClickListener(v -> measureDialog());

        // выбор части тела
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        for (int i = 0; i < Measures.NAMES.length; i++) {
            TextView chp = Ui.chip(this, Measures.NAMES[i], i == metric);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-2, -2);
            cl.rightMargin = Ui.dp(this, 8);
            chips.addView(chp, cl);
            final int pick = i;
            chp.setOnClickListener(v -> { metric = pick; build(); });
        }
        hs.addView(chips);
        root.addView(hs, Ui.lp(this, 14));

        // график выбранного замера
        JSONArray sr = Measures.series(this, Measures.KEYS[metric]);
        int n = Math.min(30, sr.length());
        double[] y = new double[n];
        String[] x = new String[n];
        for (int i = 0; i < n; i++) {
            JSONObject o = sr.optJSONObject(sr.length() - n + i);
            y[i] = o.optDouble("x");
            x[i] = shortDate(o.optString("d"));
        }
        LinearLayout card = Ui.card(this);
        ChartView chart = new ChartView(this);
        card.addView(chart, new LinearLayout.LayoutParams(-1, Ui.dp(this, 200)));
        chart.set(y, x, "см");
        root.addView(card, Ui.lp(this, 12));
        if (n > 0) {
            double now = y[n - 1], base = sr.optJSONObject(0).optDouble("x");
            String txt = Measures.NAMES[metric] + " сейчас: " + f1(now) + " см";
            if (sr.length() > 1) {
                double df = now - base;
                txt += " · с первого замера " + (df > 0 ? "+" : "") + f1(df) + " см";
            }
            root.addView(Ui.label(this, txt, 14, Ui.ACCENT, true), Ui.lp(this, 12));
        } else {
            root.addView(Ui.label(this, "По этой части тела замеров пока нет.", 13, Ui.DIM, false), Ui.lp(this, 12));
        }

        // история
        JSONArray en = Measures.entries(this);
        if (en.length() > 0) {
            root.addView(Ui.label(this, "История замеров", 18, Ui.WHITE, true), Ui.lp(this, 18));
            for (int i = en.length() - 1; i >= Math.max(0, en.length() - 8); i--) {
                JSONObject o = en.optJSONObject(i);
                JSONObject vals = o.optJSONObject("v");
                StringBuilder sb = new StringBuilder(fullDate(o.optString("d"))).append(" — ");
                boolean firstItem = true;
                if (vals != null) {
                    for (int j = 0; j < Measures.KEYS.length; j++) {
                        if (!vals.has(Measures.KEYS[j])) continue;
                        if (!firstItem) sb.append(" · ");
                        sb.append(Measures.NAMES[j]).append(' ').append(f1(vals.optDouble(Measures.KEYS[j])));
                        firstItem = false;
                    }
                }
                root.addView(Ui.label(this, sb.toString(), 13, Ui.DIM, false), Ui.lp(this, 6));
            }
        }

        // фото прогресса
        root.addView(Ui.label(this, "Фото прогресса", 18, Ui.WHITE, true), Ui.lp(this, 24));
        root.addView(Ui.label(this, "Фото хранятся только в памяти приложения на этом телефоне.", 12, Ui.DIM, false), Ui.lp(this, 2));
        Button addPh = Ui.button(this, "+ Добавить фото", Ui.SOFT, Ui.WHITE);
        root.addView(addPh, Ui.lp(this, 10));
        addPh.setOnClickListener(v -> {
            Intent it = new Intent(Intent.ACTION_GET_CONTENT);
            it.setType("image/*");
            startActivityForResult(it, REQ);
        });
        JSONArray ph = Measures.photos(this);
        if (ph.length() == 0) {
            root.addView(Ui.label(this, "Фото пока нет. Снимайте себя в одной позе и при одном свете раз в 2–4 недели, так разница заметнее.", 13, Ui.DIM, false), Ui.lp(this, 10));
        }
        if (ph.length() >= 2) {
            LinearLayout cmp = Ui.card(this);
            cmp.addView(Ui.label(this, "До и после", 15, Ui.WHITE, true));
            LinearLayout pair = new LinearLayout(this);
            JSONObject firstPh = ph.optJSONObject(0), latestPh = ph.optJSONObject(ph.length() - 1);
            LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, -2, 1);
            left.rightMargin = Ui.dp(this, 8);
            pair.addView(photoCol(firstPh, 220, true), left);
            pair.addView(photoCol(latestPh, 220, true), new LinearLayout.LayoutParams(0, -2, 1));
            cmp.addView(pair, Ui.lp(this, 10));
            int days = (int) ((latestPh.optLong("id") - firstPh.optLong("id")) / 86400000L);
            cmp.addView(Ui.label(this, "Между фото: " + days + " " + Pass.daysWord(days), 12, Ui.DIM, false), Ui.lp(this, 8));
            root.addView(cmp, Ui.lp(this, 12));
        }
        int cols = 3;
        for (int i = ph.length() - 1; i >= 0; i -= cols) {
            LinearLayout row = new LinearLayout(this);
            for (int k = 0; k < cols; k++) {
                int j = i - k;
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -2, 1);
                if (k < cols - 1) cp.rightMargin = Ui.dp(this, 6);
                if (j >= 0) row.addView(photoCol(ph.optJSONObject(j), 120, false), cp);
                else row.addView(new View(this), cp);
            }
            root.addView(row, Ui.lp(this, 8));
        }
        setContentView(sv);
    }

    private View photoCol(final JSONObject o, int hDp, boolean full) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackground(Ui.shape(this, Ui.SOFT, 14));
        Bitmap bm = BitmapFactory.decodeFile(Measures.file(this, o.optLong("id"), true).getPath());
        if (bm != null) iv.setImageBitmap(bm);
        col.addView(iv, new LinearLayout.LayoutParams(-1, Ui.dp(this, hDp)));
        TextView cap = Ui.label(this, full ? fullDate(o.optString("d")) : shortDate(o.optString("d")), 12, Ui.DIM, false);
        cap.setGravity(Gravity.CENTER);
        col.addView(cap, Ui.lp(this, 4));
        iv.setOnClickListener(v -> showPhoto(o));
        return col;
    }

    private void showPhoto(final JSONObject o) {
        final Dialog d = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(Color.BLACK);
        box.setPadding(Ui.dp(this, 16), Ui.dp(this, 40), Ui.dp(this, 16), Ui.dp(this, 24));
        ImageView iv = new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bm = BitmapFactory.decodeFile(Measures.file(this, o.optLong("id"), false).getPath());
        if (bm != null) iv.setImageBitmap(bm);
        box.addView(iv, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView cap = Ui.label(this, fullDate(o.optString("d")), 14, Color.WHITE, true);
        cap.setGravity(Gravity.CENTER);
        box.addView(cap, Ui.lp(this, 10));
        LinearLayout row = new LinearLayout(this);
        Button del = Ui.button(this, "Удалить", Ui.SOFT, 0xFFFF453A);
        Button close = Ui.button(this, "Закрыть", Ui.ACCENT, Color.BLACK);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(0, -2, 1);
        dl.rightMargin = Ui.dp(this, 8);
        row.addView(del, dl);
        row.addView(close, new LinearLayout.LayoutParams(0, -2, 1));
        box.addView(row, Ui.lp(this, 12));
        d.setContentView(box);
        close.setOnClickListener(v -> d.dismiss());
        del.setOnClickListener(v -> Ui.confirm(this, "Удалить это фото?", "Удалить", () -> {
            Measures.deletePhoto(this, o.optLong("id"));
            d.dismiss();
            build();
        }));
        d.show();
    }

    private void measureDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Замеры, см", 18, Ui.WHITE, true));
        l.addView(Ui.label(this, "Заполните то, что измерили. Пустые поля не сохраняются, в подсказке прошлый замер. Спина — ширина по лопаткам.", 12, Ui.DIM, false), Ui.lp(this, 4));
        final EditText[] f = new EditText[Measures.KEYS.length];
        for (int r = 0; r < f.length; r += 2) {
            LinearLayout row = new LinearLayout(this);
            for (int q = 0; q < 2 && r + q < f.length; q++) {
                int i = r + q;
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.addView(Ui.label(this, Measures.NAMES[i], 12, Ui.DIM, true));
                double last = Measures.last(this, Measures.KEYS[i]);
                f[i] = Ui.edit(this, "", true);
                f[i].setHint(Double.isNaN(last) ? "см" : f1(last));
                cell.addView(f[i], Ui.lp(this, 4));
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -2, 1);
                if (q == 0) cp.rightMargin = Ui.dp(this, 10);
                row.addView(cell, cp);
            }
            l.addView(row, Ui.lp(this, 10));
        }
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 14));
        ScrollView ds = new ScrollView(this);
        ds.addView(l);
        final Dialog d = Ui.dialog(this, ds);
        ok.setOnClickListener(v -> {
            JSONObject vals = new JSONObject();
            for (int i = 0; i < f.length; i++) {
                String t = f[i].getText().toString().trim().replace(',', '.');
                if (t.isEmpty()) continue;
                try {
                    double val = Double.parseDouble(t);
                    if (val > 0 && val < 400) vals.put(Measures.KEYS[i], val);
                } catch (Exception ignored) { }
            }
            if (vals.length() == 0) {
                Toast.makeText(this, "Введите хотя бы один замер", Toast.LENGTH_SHORT).show();
                return;
            }
            Measures.add(this, vals);
            d.dismiss();
            build();
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ && res == RESULT_OK && data != null && data.getData() != null) {
            Bitmap bm = Measures.load(this, data.getData(), 1280);
            if (bm == null || !Measures.addPhoto(this, bm)) {
                Toast.makeText(this, "Не удалось сохранить фото", Toast.LENGTH_SHORT).show();
            }
            build();
        }
    }
}
