package com.fitlife.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.fitlife.app.pet.Pet;
import com.fitlife.app.pet.PetView;
import java.io.InputStream;

public class PetActivity extends Activity {
    private TextView says;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        View h = getWindow().getDecorView().findViewWithTag("pet_host");
        if (h != null && h.getParent() != null) ((ViewGroup) h.getParent()).removeView(h);
        build();
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        LinearLayout hd = new LinearLayout(this);
        hd.setGravity(Gravity.CENTER_VERTICAL);
        hd.addView(Ui.label(this, "Питомец", 28, Ui.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout cn = new LinearLayout(this);
        cn.setGravity(Gravity.CENTER_VERTICAL);
        cn.setBackground(Ui.shape(this, Ui.CARD, 20, Ui.STROKE));
        cn.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), Ui.dp(this, 14), Ui.dp(this, 6));
        cn.addView(Icons.view(this, "coin", 24));
        cn.addView(Ui.label(this, " " + Pet.coins(this), 17, Ui.WHITE, true));
        hd.addView(cn);
        root.addView(hd);

        LinearLayout card = Ui.card(this);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        final PetView big = new PetView(this);
        big.setScale(Pet.stageScale(this));
        card.addView(big, new LinearLayout.LayoutParams(Ui.dp(this, 190), Ui.dp(this, 190)));
        TextView nm = Ui.label(this, Pet.name(this) + "  ·  " + new String[]{"Искорка", "Пламя", "Костёр", "Пожар"}[Pet.stage(this)], 18, Ui.WHITE, true);
        card.addView(nm);
        says = Ui.label(this, "Монеты даются за новые рекорды в упражнениях: +10, за завершённую тренировку: +3", 12, Ui.DIM, false);
        says.setGravity(Gravity.CENTER);
        card.addView(says, Ui.lp(this, 6));
        root.addView(card, Ui.lp(this, 14));
        Ui.fadeIn(card, 0);
        big.setOnClickListener(v -> { big.jump(); big.setMood(1, 1800); });
        nm.setOnClickListener(v -> askName());
        Button rn = Ui.button(this, "Переименовать", Ui.SOFT, Ui.WHITE);
        card.addView(rn, Ui.lp(this, 10));
        rn.setOnClickListener(v -> askName());

        LinearLayout tg = Ui.card(this);
        boolean petOn = Pet.enabled(this);
        tg.addView(Ui.label(this, "Питомец на экранах", 15, Ui.WHITE, true));
        tg.addView(Ui.label(this, petOn ? "Питомец гуляет по всем экранам приложения." : "Питомец спрятан. Монеты и образы никуда не пропадают.", 12, Ui.DIM, false), Ui.lp(this, 2));
        Button sw = Ui.button(this, petOn ? "Выключить питомца" : "Включить питомца", petOn ? Ui.SOFT : Ui.ACCENT, petOn ? Ui.WHITE : Color.BLACK);
        tg.addView(sw, Ui.lp(this, 10));
        root.addView(tg, Ui.lp(this, 12));
        sw.setOnClickListener(v -> { Pet.setEnabled(this, !Pet.enabled(this)); build(); });

        root.addView(Ui.label(this, "Образы", 18, Ui.WHITE, true), Ui.lp(this, 20));
        String cur = Pet.skin(this);
        for (int i = 0; i < Pet.IDS.length; i++) {
            final int k = i;
            final String id = Pet.IDS[i];
            LinearLayout r = Ui.card(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setGravity(Gravity.CENTER_VERTICAL);
            PetView mini = new PetView(this);
            mini.setSkin(id);
            r.addView(mini, new LinearLayout.LayoutParams(Ui.dp(this, 72), Ui.dp(this, 72)));
            LinearLayout t = new LinearLayout(this);
            t.setOrientation(LinearLayout.VERTICAL);
            t.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 8), 0);
            t.addView(Ui.label(this, Pet.NAMES[i], 15, Ui.WHITE, true));
            boolean own = Pet.owned(this, id);
            LinearLayout pr = new LinearLayout(this);
            pr.setGravity(Gravity.CENTER_VERTICAL);
            if (!own) pr.addView(Icons.view(this, "coin", 16));
            pr.addView(Ui.label(this, own ? "Есть в коллекции" : " " + Pet.PRICE[i], 12, Ui.DIM, false));
            t.addView(pr, Ui.lp(this, 2));
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            boolean on = id.equals(cur);
            Button bt = Ui.small(this, on ? "Надето" : own ? "Надеть" : "Купить", on ? Ui.SOFT : Ui.ACCENT, on ? Ui.WHITE : Color.BLACK);
            r.addView(bt);
            root.addView(r, Ui.lp(this, 10));
            Ui.fadeIn(r, i + 1);
            bt.setOnClickListener(v -> {
                if (id.equals(Pet.skin(this))) return;
                if (!Pet.owned(this, id) && !Pet.buy(this, k)) { says.setText("Не хватает монет. Побей рекорд в упражнении!"); big.setMood(2, 2000); return; }
                Pet.setSkin(this, id);
                build();
            });
        }
        LinearLayout cu = Ui.card(this);
        cu.addView(Ui.label(this, "Свой образ из галереи", 15, Ui.WHITE, true));
        cu.addView(Ui.label(this, "Выберите любую картинку, и питомец примет её вид (бесплатно).", 12, Ui.DIM, false), Ui.lp(this, 2));
        Button pick = Ui.button(this, "Выбрать картинку", Ui.SOFT, Ui.WHITE);
        cu.addView(pick, Ui.lp(this, 10));
        root.addView(cu, Ui.lp(this, 12));
        pick.setOnClickListener(v -> startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), 77));

        Button fr = Ui.button(this, "Друзья и таблица лидеров", Ui.ACCENT, Color.BLACK);
        root.addView(fr, Ui.lp(this, 18));
        fr.setOnClickListener(v -> startActivity(new Intent(this, FriendsActivity.class)));
        setContentView(sv);
    }

    private void askName() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Имя питомца", 18, Ui.WHITE, true));
        final EditText e = Ui.edit(this, Pet.name(this), false);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
        e.setSelectAllOnFocus(true);
        l.addView(e, Ui.lp(this, 10));
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 12));
        final Dialog d = Ui.dialog(this, l);
        ok.setOnClickListener(v -> {
            String n = e.getText().toString().trim();
            if (!n.isEmpty()) Store.p(this).edit().putString("pet_name", n).apply();
            d.dismiss();
            build();
        });
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 77 && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                InputStream in = getContentResolver().openInputStream(data.getData());
                Bitmap bm = BitmapFactory.decodeStream(in);
                in.close();
                if (bm != null) Pet.saveCustom(this, bm);
            } catch (Exception ignored) { }
            build();
        }
    }
}
