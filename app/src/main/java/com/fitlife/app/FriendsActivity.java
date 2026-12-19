package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.fitlife.app.pet.Pet;
import com.fitlife.app.pet.PetView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FriendsActivity extends Activity {
    private JSONObject me() {
        long ws = com.fitlife.app.lift.Store.weekStart();
        double vol = 0;
        for (JSONObject s : com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(this))) if (s.optLong("id") >= ws) vol += com.fitlife.app.lift.Store.volume(s);
        JSONObject o = new JSONObject();
        try {
            o.put("n", Pet.owner(this)); o.put("s", Store.streak(this)); o.put("w", Store.weekWorkouts(this));
            o.put("v", Math.round(vol)); o.put("r", Pet.records(this)); o.put("k", Pet.skin(this).equals("custom") ? "classic" : Pet.skin(this));
        } catch (Exception ignored) { }
        return o;
    }

    private String code(JSONObject o) {
        try { return "FL1:" + Base64.encodeToString(o.toString().getBytes("UTF-8"), Base64.URL_SAFE | Base64.NO_WRAP); } catch (Exception e) { return ""; }
    }

    private JSONObject parse(String t) {
        try {
            int i = t.indexOf("FL1:");
            if (i < 0) return null;
            return new JSONObject(new String(Base64.decode(t.substring(i + 4).trim().split("\\s")[0], Base64.URL_SAFE), "UTF-8"));
        } catch (Exception e) { return null; }
    }

    private JSONArray friends() {
        try { return new JSONArray(Store.p(this).getString("friends", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        build();
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Друзья", 28, Ui.WHITE, true));
        root.addView(Ui.label(this, "Без сервера: обменивайтесь кодами, таблица обновится, когда друг пришлёт новый код.", 12, Ui.DIM, false), Ui.lp(this, 4));

        final List<JSONObject> all = new ArrayList<>();
        final JSONObject mine = me();
        try { mine.put("me", true); } catch (Exception ignored) { }
        all.add(mine);
        final JSONArray fr = friends();
        for (int i = 0; i < fr.length(); i++) { JSONObject o = parse(fr.optString(i)); if (o != null) { try { o.put("idx", i); } catch (Exception ignored) { } all.add(o); } }
        Collections.sort(all, new Comparator<JSONObject>() {
            public int compare(JSONObject a, JSONObject c) {
                int d = c.optInt("w") - a.optInt("w");
                return d != 0 ? d : c.optInt("s") - a.optInt("s");
            }
        });
        for (int i = 0; i < all.size(); i++) {
            final JSONObject o = all.get(i);
            LinearLayout r = Ui.card(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            if (o.optBoolean("me")) r.setBackground(Ui.shape(this, (Ui.ACCENT & 0x00FFFFFF) | 0x22000000, 22, Ui.ACCENT));
            r.addView(Ui.label(this, String.valueOf(i + 1), 20, i == 0 ? 0xFFFFC233 : Ui.DIM, true), new LinearLayout.LayoutParams(Ui.dp(this, 28), -2));
            PetView pv = new PetView(this);
            pv.setSkin(o.optString("k", "classic"));
            r.addView(pv, new LinearLayout.LayoutParams(Ui.dp(this, 60), Ui.dp(this, 60)));
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.setPadding(Ui.dp(this, 10), 0, 0, 0);
            t.addView(Ui.label(this, o.optString("n") + (o.optBoolean("me") ? " (вы)" : ""), 16, Ui.WHITE, true));
            t.addView(Ui.label(this, "тренировок за неделю: " + o.optInt("w") + "  ·  серия: " + o.optInt("s") + " дн.", 12, Ui.DIM, false), Ui.lp(this, 2));
            t.addView(Ui.label(this, "рекордов: " + o.optInt("r") + "  ·  объём недели: " + o.optLong("v") + " кг", 12, Ui.DIM, false));
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            if (i == 0) r.addView(Icons.view(this, "trophy", 28));
            root.addView(r, Ui.lp(this, 10));
            Ui.fadeIn(r, i);
            if (!o.optBoolean("me")) r.setOnLongClickListener(v -> {
                Ui.confirm(this, "Удалить друга «" + o.optString("n") + "»?", "Удалить", () -> {
                    JSONArray n = new JSONArray();
                    for (int k = 0; k < fr.length(); k++) if (k != o.optInt("idx")) n.put(fr.optString(k));
                    Store.p(this).edit().putString("friends", n.toString()).apply();
                    build();
                });
                return true;
            });
        }
        Button sh = Ui.button(this, "Поделиться моим кодом", Ui.ACCENT, Color.BLACK);
        Button ad = Ui.button(this, "Добавить друга по коду", Ui.SOFT, Ui.WHITE);
        Button nm = Ui.button(this, "Изменить моё имя", Ui.SOFT, Ui.WHITE);
        root.addView(sh, Ui.lp(this, 18));
        root.addView(ad, Ui.lp(this, 8));
        root.addView(nm, Ui.lp(this, 8));
        root.addView(Ui.label(this, "Удерживайте друга в списке, чтобы удалить.", 11, Ui.DIM, false), Ui.lp(this, 8));
        sh.setOnClickListener(v -> startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "Мой код в FitLife:\n" + code(me())), "Отправить код")));
        ad.setOnClickListener(v -> addDialog());
        nm.setOnClickListener(v -> nameDialog());
        setContentView(sv);
    }

    private void addDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Код друга", 18, Ui.WHITE, true));
        final EditText e = Ui.edit(this, "", false);
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData d = cm.getPrimaryClip();
            if (d != null && d.getItemCount() > 0 && String.valueOf(d.getItemAt(0).getText()).contains("FL1:")) e.setText(String.valueOf(d.getItemAt(0).getText()));
        } catch (Exception ignored) { }
        e.setHint("Вставьте код, начинающийся с FL1:");
        l.addView(e, Ui.lp(this, 10));
        Button ok = Ui.button(this, "Добавить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 12));
        final Dialog d = Ui.dialog(this, l);
        ok.setOnClickListener(v -> {
            JSONObject o = parse(e.getText().toString());
            if (o == null) { Toast.makeText(this, "Не похоже на код друга", Toast.LENGTH_SHORT).show(); return; }
            JSONArray fr = friends(), n = new JSONArray();
            for (int k = 0; k < fr.length(); k++) { JSONObject x = parse(fr.optString(k)); if (x == null || !x.optString("n").equals(o.optString("n"))) n.put(fr.optString(k)); }
            n.put(code(o));
            Store.p(this).edit().putString("friends", n.toString()).apply();
            d.dismiss();
            build();
        });
    }

    private void nameDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Ваше имя в таблице", 18, Ui.WHITE, true));
        final EditText e = Ui.edit(this, Pet.owner(this), false);
        l.addView(e, Ui.lp(this, 10));
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 12));
        final Dialog d = Ui.dialog(this, l);
        ok.setOnClickListener(v -> {
            String n = e.getText().toString().trim();
            if (!n.isEmpty()) Store.p(this).edit().putString("owner", n).apply();
            d.dismiss();
            build();
        });
    }
}
