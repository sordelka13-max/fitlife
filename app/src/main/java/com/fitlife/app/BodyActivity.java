package com.fitlife.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import com.fitlife.app.lift.ChartView;
import org.json.JSONArray;
import org.json.JSONObject;

public class BodyActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "⚖ Вес тела", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));
        JSONArray a = Store.weights(this);
        Button add = Ui.button(this, "+ Записать вес сегодня", Ui.ACCENT, Color.BLACK);
        root.addView(add, Ui.lp(this, 16));
        add.setOnClickListener(v -> Ui.input(this, "Вес, кг", a.length() > 0 ? String.valueOf(a.optJSONObject(a.length() - 1).optDouble("w")) : "70", t -> {
            try { Store.addWeight(this, Double.parseDouble(t.replace(',', '.'))); Store.p(this).edit().putFloat("weight", Float.parseFloat(t.replace(',', '.'))).apply(); } catch (Exception ignored) { }
            recreate();
        }));
        int n = Math.min(30, a.length());
        double[] y = new double[n];
        String[] x = new String[n];
        for (int i = 0; i < n; i++) {
            JSONObject o = a.optJSONObject(a.length() - n + i);
            y[i] = o.optDouble("w");
            String d = o.optString("d");
            x[i] = d.length() == 8 ? d.substring(6) + "." + d.substring(4, 6) : d;
        }
        LinearLayout card = Ui.card(this);
        ChartView ch = new ChartView(this);
        card.addView(ch, new LinearLayout.LayoutParams(-1, Ui.dp(this, 220)));
        ch.set(y, x, "кг");
        root.addView(card, Ui.lp(this, 14));
        if (n > 1) {
            double diff = y[n - 1] - y[0];
            root.addView(Ui.label(this, "Изменение за период: " + (diff > 0 ? "+" : "") + String.format(java.util.Locale.US, "%.1f", diff) + " кг", 14, diff > 0 ? 0xFFFFB84D : 0xFF32D74B, true), Ui.lp(this, 12));
        }
        for (int i = a.length() - 1; i >= Math.max(0, a.length() - 10); i--) {
            JSONObject o = a.optJSONObject(i);
            String d = o.optString("d");
            root.addView(Ui.label(this, (d.length() == 8 ? d.substring(6) + "." + d.substring(4, 6) + "." + d.substring(0, 4) : d) + " — " + o.optDouble("w") + " кг", 13, Ui.DIM, false), Ui.lp(this, 6));
        }
        setContentView(sv);
    }
}
