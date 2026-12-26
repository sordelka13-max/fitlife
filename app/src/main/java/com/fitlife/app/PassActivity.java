package com.fitlife.app;

import android.app.Activity;
import android.Manifest;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.location.Location;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

public class PassActivity extends Activity {
    private static final int RED = 0xFFFF453A, ORANGE = 0xFFFF9F0A, REQ_LOC = 77;
    private TextView gymInfo;
    private Runnable afterPerm;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Абонемент и шкафчик", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));
        int idx = 0;

        // ---- Проходки ----
        LinearLayout vc = Ui.card(this);
        vc.addView(Ui.label(this, "Проходки", 13, Ui.DIM, true));
        if (Pass.hasVisits(this)) {
            int total = Pass.total(this), used = Pass.used(this), left = Pass.left(this);
            int col = left == 0 ? RED : left <= 2 ? ORANGE : Ui.ACCENT;
            vc.addView(Ui.label(this, String.valueOf(left), 44, col, true), Ui.lp(this, 2));
            vc.addView(Ui.label(this, "осталось из " + total + " · использовано " + used, 14, Ui.WHITE, false));
            float frac = Math.min(1f, (float) used / total);
            LinearLayout bar = new LinearLayout(this);
            bar.setBackground(Ui.shape(this, Ui.SOFT, 6));
            View fill = new View(this);
            fill.setBackground(Ui.shape(this, col, 6));
            bar.addView(fill, new LinearLayout.LayoutParams(0, -1, frac));
            bar.addView(new View(this), new LinearLayout.LayoutParams(0, -1, 1f - frac));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, Ui.dp(this, 10));
            bp.topMargin = Ui.dp(this, 10);
            vc.addView(bar, bp);
            if (left == 0) vc.addView(Ui.label(this, "Проходки закончились — пора продлить абонемент", 13, RED, true), Ui.lp(this, 10));
            vc.addView(Ui.label(this, "Проходка списывается сама, когда вы завершаете тренировку в приложении. Если ходили без записи — поправьте вручную.", 12, Ui.DIM, false), Ui.lp(this, 10));
            LinearLayout row = new LinearLayout(this);
            Button minus = Ui.small(this, "Списать 1", Ui.SOFT, Ui.WHITE);
            Button plus = Ui.small(this, "Вернуть 1", Ui.SOFT, Ui.WHITE);
            LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1);
            l1.rightMargin = Ui.dp(this, 8);
            row.addView(minus, l1);
            row.addView(plus, new LinearLayout.LayoutParams(0, -2, 1));
            vc.addView(row, Ui.lp(this, 10));
            minus.setOnClickListener(x -> { Pass.addAdj(this, 1); recreate(); });
            plus.setOnClickListener(x -> { Pass.addAdj(this, -1); recreate(); });
        } else {
            vc.addView(Ui.label(this, "Лимит проходок не задан. Нажмите «Настроить абонемент» ниже.", 14, Ui.WHITE, false), Ui.lp(this, 6));
        }
        root.addView(vc, Ui.lp(this, 16));
        Ui.fadeIn(vc, idx++);

        // ---- Срок ----
        LinearLayout tc = Ui.card(this);
        tc.addView(Ui.label(this, "Срок действия", 13, Ui.DIM, true));
        if (Pass.hasTerm(this)) {
            int d = Pass.daysLeft(this);
            if (d <= 0) {
                tc.addView(Ui.label(this, "Срок истёк", 28, RED, true), Ui.lp(this, 2));
                tc.addView(Ui.label(this, "действовал до " + Pass.date(Pass.end(this)), 14, Ui.WHITE, false));
            } else {
                tc.addView(Ui.label(this, String.valueOf(d), 44, d <= 3 ? ORANGE : Ui.ACCENT, true), Ui.lp(this, 2));
                tc.addView(Ui.label(this, Pass.daysWord(d) + " осталось · до " + Pass.date(Pass.end(this)), 14, Ui.WHITE, false));
            }
        } else {
            tc.addView(Ui.label(this, "Срок не задан", 14, Ui.WHITE, false), Ui.lp(this, 6));
        }
        root.addView(tc, Ui.lp(this, 12));
        Ui.fadeIn(tc, idx++);

        Button setup = Ui.button(this, "Настроить абонемент", Ui.ACCENT, Color.BLACK);
        root.addView(setup, Ui.lp(this, 12));
        setup.setOnClickListener(x -> setup());

        // ---- Шкафчик ----
        LinearLayout lc = Ui.card(this);
        lc.addView(Ui.label(this, "Шкафчик", 13, Ui.DIM, true));
        String lk = Pass.locker(this);
        if (lk.isEmpty()) {
            lc.addView(Ui.label(this, "Вещи пока нигде не оставлены", 15, Ui.WHITE, false), Ui.lp(this, 6));
        } else {
            lc.addView(Ui.label(this, "№ " + lk, 44, Ui.ACCENT, true), Ui.lp(this, 2));
            if (!Pass.lockerNote(this).isEmpty()) lc.addView(Ui.label(this, Pass.lockerNote(this), 15, Ui.WHITE, false));
            if (Pass.lockerTime(this) > 0) lc.addView(Ui.label(this, "записано " + Pass.dateTime(Pass.lockerTime(this)), 12, Ui.DIM, false), Ui.lp(this, 4));
        }
        LinearLayout lrow = new LinearLayout(this);
        Button edit = Ui.small(this, lk.isEmpty() ? "Записать шкафчик" : "Изменить", Ui.ACCENT, Color.BLACK);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, -2, 1);
        l2.rightMargin = Ui.dp(this, 8);
        lrow.addView(edit, l2);
        if (!lk.isEmpty()) {
            Button clear = Ui.small(this, "Забрал вещи", Ui.SOFT, Ui.WHITE);
            lrow.addView(clear, new LinearLayout.LayoutParams(0, -2, 1));
            clear.setOnClickListener(x -> { Pass.clearLocker(this); recreate(); });
        }
        lc.addView(lrow, Ui.lp(this, 12));
        edit.setOnClickListener(x -> lockerDialog());
        root.addView(lc, Ui.lp(this, 12));
        Ui.fadeIn(lc, idx++);

        // ---- Дорога в зал ----
        LinearLayout gc = Ui.card(this);
        gc.addView(Ui.label(this, "Дорога в зал", 13, Ui.DIM, true));
        gc.addView(Ui.label(this, Gym.hasTime(this) ? "Тренировка в " + Gym.timeStr(Gym.hour(this), Gym.minute(this)) : "Время тренировки не выбрано", 22, Gym.hasTime(this) ? Ui.WHITE : Ui.DIM, true), Ui.lp(this, 4));
        Button timeBtn = Ui.small(this, Gym.hasTime(this) ? "Изменить время" : "Выбрать время", Ui.SOFT, Ui.WHITE);
        gc.addView(timeBtn, Ui.lp(this, 8));
        timeBtn.setOnClickListener(x -> pickGymTime());
        gc.addView(Ui.label(this, Gym.hasPlace(this) ? "Зал запомнен ✓" : "Место зала ещё не запомнено", 14, Ui.WHITE, false), Ui.lp(this, 14));
        final Button placeBtn = Ui.button(this, "Запомнить, где зал", Ui.SOFT, Ui.WHITE);
        gc.addView(placeBtn, Ui.lp(this, 6));
        gc.addView(Ui.label(this, "Нажмите, когда находитесь в зале.", 12, Ui.DIM, false), Ui.lp(this, 4));
        final Button routeBtn = Ui.button(this, "Рассчитать дорогу", Ui.ACCENT, Color.BLACK);
        gc.addView(routeBtn, Ui.lp(this, 14));
        gymInfo = Ui.label(this, "", 15, Ui.ACCENT, true);
        gc.addView(gymInfo, Ui.lp(this, 10));
        gc.addView(Ui.label(this, "Расстояние считается по GPS: прямая линия плюс 30% на повороты, шаг 5 км/ч и запас 5 минут. Интернет не нужен.", 12, Ui.DIM, false), Ui.lp(this, 8));
        root.addView(gc, Ui.lp(this, 12));
        Ui.fadeIn(gc, idx++);
        placeBtn.setOnClickListener(x -> locate(placeBtn, "Запомнить, где зал", loc -> {
            Gym.setPlace(this, loc.getLatitude(), loc.getLongitude());
            int acc = loc.hasAccuracy() ? Math.round(loc.getAccuracy()) : -1;
            Toast.makeText(this, acc > 150 ? "Зал запомнен, но точность низкая (±" + acc + " м). Лучше повторить на улице у входа." : "Зал запомнен", Toast.LENGTH_LONG).show();
            recreate();
        }));
        routeBtn.setOnClickListener(x -> {
            if (!Gym.hasPlace(this)) {
                Toast.makeText(this, "Сначала запомните, где зал: нажмите кнопку, когда будете в нём", Toast.LENGTH_LONG).show();
                return;
            }
            locate(routeBtn, "Рассчитать дорогу", loc -> {
                float m = Gym.distance(this, loc);
                if (m < 80f) { gymInfo.setText("Вы уже рядом с залом"); return; }
                String s = "До зала ≈ " + Gym.distStr(m) + " · пешком ≈ " + Gym.walkMinutes(m) + " мин";
                String hint = Gym.leaveHint(this, m);
                s += hint.isEmpty() ? "\nВыберите время тренировки, и я подскажу, когда выходить." : "\n" + hint;
                gymInfo.setText(s);
            });
        });

        setContentView(sv);
    }

    private void pickGymTime() {
        int h = Gym.hasTime(this) ? Gym.hour(this) : 18, m = Gym.hasTime(this) ? Gym.minute(this) : 0;
        new TimePickerDialog(this, (tp, hh, mm) -> { Gym.setTime(this, hh, mm); recreate(); }, h, m, true).show();
    }

    /** Определяет положение по GPS (при необходимости сначала просит разрешение) и отдаёт его в cb. */
    private void locate(final Button btn, final String idle, final Consumer<Location> cb) {
        if (!Gym.hasPerm(this)) {
            afterPerm = () -> locate(btn, idle, cb);
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOC);
            return;
        }
        btn.setEnabled(false);
        btn.setText("Определяю местоположение…");
        Gym.fix(this, loc -> {
            btn.setEnabled(true);
            btn.setText(idle);
            if (loc == null) Toast.makeText(this, "Не удалось определить место. Включите GPS (геолокацию) и выйдите на открытое место.", Toast.LENGTH_LONG).show();
            else cb.accept(loc);
        });
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        super.onRequestPermissionsResult(req, perms, res);
        if (req != REQ_LOC) return;
        Runnable r = afterPerm;
        afterPerm = null;
        boolean ok = false;
        for (int g : res) if (g == PackageManager.PERMISSION_GRANTED) ok = true;
        if (ok && r != null) r.run();
        else Toast.makeText(this, "Без доступа к геолокации дорогу посчитать нельзя", Toast.LENGTH_LONG).show();
    }

    private void pickDate(long cur, LongConsumer cb) {
        Calendar c = Calendar.getInstance();
        if (cur > 0) c.setTimeInMillis(cur);
        new DatePickerDialog(this, (dp, y, m, d) -> {
            Calendar x = Calendar.getInstance();
            x.set(y, m, d, 0, 0, 0);
            x.set(Calendar.MILLISECOND, 0);
            cb.accept(x.getTimeInMillis());
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void setup() {
        final long[] st = {Pass.start(this) > 0 ? Pass.start(this) : Pass.dayStart(System.currentTimeMillis())};
        final long[] en = {Pass.end(this)};
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "Настройка абонемента", 18, Ui.WHITE, true));
        l.addView(Ui.label(this, "Сколько проходок в абонементе (1 проходка = 1 тренировка). Пусто или 0 — без лимита.", 12, Ui.DIM, false), Ui.lp(this, 6));
        final EditText tot = Ui.edit(this, Pass.total(this) > 0 ? String.valueOf(Pass.total(this)) : "", false);
        tot.setInputType(InputType.TYPE_CLASS_NUMBER);
        tot.setHint("например, 12");
        l.addView(tot, Ui.lp(this, 8));
        l.addView(Ui.label(this, "Начало абонемента", 12, Ui.DIM, true), Ui.lp(this, 14));
        final Button bs = Ui.button(this, Pass.date(st[0]), Ui.SOFT, Ui.WHITE);
        l.addView(bs, Ui.lp(this, 4));
        l.addView(Ui.label(this, "Действует до (необязательно)", 12, Ui.DIM, true), Ui.lp(this, 10));
        final Button be = Ui.button(this, en[0] > 0 ? Pass.date(en[0]) : "Без срока — нажмите, чтобы выбрать", Ui.SOFT, Ui.WHITE);
        l.addView(be, Ui.lp(this, 4));
        final Button noEnd = Ui.small(this, "Убрать срок", Ui.SOFT, Ui.WHITE);
        l.addView(noEnd, Ui.lp(this, 4));
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 14));
        final Dialog d = Ui.dialog(this, l);
        bs.setOnClickListener(x -> pickDate(st[0], t -> { st[0] = t; bs.setText(Pass.date(t)); }));
        be.setOnClickListener(x -> pickDate(en[0] > 0 ? en[0] : st[0], t -> { en[0] = t; be.setText(Pass.date(t)); }));
        noEnd.setOnClickListener(x -> { en[0] = 0L; be.setText("Без срока — нажмите, чтобы выбрать"); });
        ok.setOnClickListener(x -> {
            int n = 0;
            try { n = Integer.parseInt(tot.getText().toString().trim()); } catch (Exception ignored) { }
            if (en[0] > 0 && en[0] < st[0]) {
                Toast.makeText(this, "Дата окончания раньше начала", Toast.LENGTH_SHORT).show();
                return;
            }
            Pass.save(this, n, st[0], en[0]);
            d.dismiss();
            recreate();
        });
    }

    private void lockerDialog() {
        LinearLayout l = Ui.sheet(this);
        l.addView(Ui.label(this, "В какой шкафчик положили вещи", 18, Ui.WHITE, true));
        final EditText num = Ui.edit(this, Pass.locker(this), false);
        num.setHint("Номер: 14 или B-07");
        l.addView(num, Ui.lp(this, 12));
        final EditText note = Ui.edit(this, Pass.lockerNote(this), false);
        note.setHint("Заметка: раздевалка, код замка (необязательно)");
        l.addView(note, Ui.lp(this, 8));
        Button ok = Ui.button(this, "Сохранить", Ui.ACCENT, Color.BLACK);
        l.addView(ok, Ui.lp(this, 12));
        final Dialog d = Ui.dialog(this, l);
        ok.setOnClickListener(x -> {
            Pass.setLocker(this, num.getText().toString(), note.getText().toString());
            d.dismiss();
            recreate();
        });
    }
}
