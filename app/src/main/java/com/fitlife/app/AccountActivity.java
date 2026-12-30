package com.fitlife.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.fitlife.app.pet.Pet;

/** Аккаунт: вход, регистрация, профиль и ваш код друга. */
public class AccountActivity extends Activity {
    private static final int RED = 0xFFFF453A;
    private TextView status;
    private Button inBtn, upBtn, resetBtn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.init(this);
        Cloud.load(this);
        build();
    }

    private void build() {
        ScrollView sv = new ScrollView(this);
        LinearLayout root = Ui.page(this);
        sv.addView(root);
        root.addView(Ui.label(this, "Аккаунт", 26, Ui.WHITE, true));
        root.addView(Ui.accentBar(this), new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 4)));

        if (!Cloud.configured()) {
            LinearLayout c = Ui.card(this);
            c.addView(Ui.label(this, "Облако пока не подключено", 16, Ui.WHITE, true));
            c.addView(Ui.label(this, "Чтобы работали аккаунты, друзья и таблица лидеров, один раз настройте бесплатный проект Firebase (инструкция в файле CLOUD_SETUP_RU.md) и вставьте сюда два значения из его настроек.", 13, Ui.DIM, false), Ui.lp(this, 6));
            c.addView(Ui.label(this, "Web API Key", 12, Ui.DIM, true), Ui.lp(this, 12));
            final EditText ak = Ui.edit(this, "", false);
            ak.setHint("AIza…");
            c.addView(ak, Ui.lp(this, 4));
            c.addView(Ui.label(this, "ID проекта (Project ID)", 12, Ui.DIM, true), Ui.lp(this, 12));
            final EditText pj = Ui.edit(this, "", false);
            pj.setHint("fitlife-12345");
            c.addView(pj, Ui.lp(this, 4));
            Button saveCfg = Ui.button(this, "Подключить облако", Ui.ACCENT, Color.BLACK);
            c.addView(saveCfg, Ui.lp(this, 14));
            saveCfg.setOnClickListener(v -> {
                if (ak.getText().toString().trim().isEmpty() || pj.getText().toString().trim().isEmpty()) {
                    Toast.makeText(this, "Заполните оба поля", Toast.LENGTH_SHORT).show();
                    return;
                }
                Cloud.configure(this, ak.getText().toString(), pj.getText().toString());
                build();
            });
            root.addView(c, Ui.lp(this, 16));
        } else if (Cloud.signedIn(this)) {
            signedInView(root);
        } else {
            signedOutView(root);
        }
        setContentView(sv);
    }

    private void signedOutView(LinearLayout root) {
        root.addView(Ui.label(this, "Войдите, чтобы видеть друзей и таблицу лидеров. Тренировки по-прежнему хранятся на телефоне, в облако уходит только имя и недельная статистика.", 13, Ui.DIM, false), Ui.lp(this, 8));
        LinearLayout c = Ui.card(this);
        c.addView(Ui.label(this, "Почта", 12, Ui.DIM, true));
        final EditText em = Ui.edit(this, "", false);
        em.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        em.setHint("name@example.com");
        c.addView(em, Ui.lp(this, 4));
        c.addView(Ui.label(this, "Пароль (не короче 6 символов)", 12, Ui.DIM, true), Ui.lp(this, 12));
        final EditText pw = Ui.edit(this, "", false);
        pw.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        c.addView(pw, Ui.lp(this, 4));
        c.addView(Ui.label(this, "Имя в таблице (для новой регистрации)", 12, Ui.DIM, true), Ui.lp(this, 12));
        final EditText nm = Ui.edit(this, Pet.owner(this), false);
        nm.setHint("Как вас звать");
        c.addView(nm, Ui.lp(this, 4));
        root.addView(c, Ui.lp(this, 14));

        inBtn = Ui.button(this, "Войти", Ui.ACCENT, Color.BLACK);
        upBtn = Ui.button(this, "Создать аккаунт", Ui.SOFT, Ui.WHITE);
        resetBtn = Ui.small(this, "Забыли пароль?", Ui.SOFT, Ui.DIM);
        status = Ui.label(this, "", 13, Ui.ACCENT, true);
        root.addView(inBtn, Ui.lp(this, 14));
        root.addView(upBtn, Ui.lp(this, 8));
        root.addView(resetBtn, Ui.lp(this, 8));
        root.addView(status, Ui.lp(this, 12));

        inBtn.setOnClickListener(v -> auth(false, em.getText().toString().trim(), pw.getText().toString(), nm.getText().toString().trim()));
        upBtn.setOnClickListener(v -> auth(true, em.getText().toString().trim(), pw.getText().toString(), nm.getText().toString().trim()));
        resetBtn.setOnClickListener(v -> {
            final String mail = em.getText().toString().trim();
            if (mail.isEmpty()) {
                Toast.makeText(this, "Введите почту, на неё придёт письмо для сброса", Toast.LENGTH_LONG).show();
                return;
            }
            busy(true, "Отправляю письмо…");
            Cloud.async(this, () -> { Cloud.resetPassword(mail); return Boolean.TRUE; },
                    r -> { busy(false, "Письмо для сброса пароля отправлено на " + mail); },
                    err -> busy(false, err));
        });
    }

    private void busy(boolean on, String msg) {
        if (inBtn != null) inBtn.setEnabled(!on);
        if (upBtn != null) upBtn.setEnabled(!on);
        if (resetBtn != null) resetBtn.setEnabled(!on);
        if (status != null) status.setText(msg);
    }

    private void auth(final boolean register, final String email, final String pass, final String nick) {
        if (email.isEmpty() || pass.isEmpty()) {
            busy(false, "Введите почту и пароль");
            return;
        }
        if (register && nick.length() < 2) {
            busy(false, "Введите имя для таблицы (не короче 2 символов)");
            return;
        }
        busy(true, register ? "Создаю аккаунт…" : "Вхожу…");
        final Context app = getApplicationContext();
        Cloud.async(this, () -> {
            if (register) Cloud.signUp(app, email, pass); else Cloud.signIn(app, email, pass);
            Cloud.ensureProfile(app, register ? nick : null);
            return Boolean.TRUE;
        }, r -> { Toast.makeText(this, register ? "Аккаунт создан" : "Вы вошли", Toast.LENGTH_SHORT).show(); build(); },
                err -> busy(false, err));
    }

    private void signedInView(LinearLayout root) {
        LinearLayout c = Ui.card(this);
        c.addView(Ui.label(this, Pet.owner(this), 20, Ui.WHITE, true));
        c.addView(Ui.label(this, Cloud.email(this), 13, Ui.DIM, false), Ui.lp(this, 2));
        root.addView(c, Ui.lp(this, 16));

        LinearLayout k = Ui.card(this);
        k.addView(Ui.label(this, "Ваш код друга", 13, Ui.DIM, true));
        final String code = Cloud.code(this);
        k.addView(Ui.label(this, code.isEmpty() ? "—" : code, 38, Ui.ACCENT, true), Ui.lp(this, 2));
        k.addView(Ui.label(this, "Отправьте код другу, он введёт его в таблице лидеров и увидит вашу статистику.", 12, Ui.DIM, false), Ui.lp(this, 4));
        LinearLayout row = new LinearLayout(this);
        Button copy = Ui.small(this, "Скопировать", Ui.SOFT, Ui.WHITE);
        Button share = Ui.small(this, "Поделиться", Ui.ACCENT, Color.BLACK);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, -2, 1);
        l1.rightMargin = Ui.dp(this, 8);
        row.addView(copy, l1);
        row.addView(share, new LinearLayout.LayoutParams(0, -2, 1));
        k.addView(row, Ui.lp(this, 12));
        root.addView(k, Ui.lp(this, 12));
        copy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("FitLife", code));
            Toast.makeText(this, "Код скопирован", Toast.LENGTH_SHORT).show();
        });
        share.setOnClickListener(v -> startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "Добавь меня в таблицу лидеров FitLife, мой код: " + code), "Отправить код")));

        Button board = Ui.button(this, "Открыть таблицу лидеров", Ui.ACCENT, Color.BLACK);
        root.addView(board, Ui.lp(this, 12));
        board.setOnClickListener(v -> startActivity(new Intent(this, LeaderboardActivity.class)));

        status = Ui.label(this, "", 13, Ui.ACCENT, true);
        root.addView(status, Ui.lp(this, 12));
        Button out = Ui.button(this, "Выйти из аккаунта", Ui.SOFT, Ui.WHITE);
        root.addView(out, Ui.lp(this, 8));
        out.setOnClickListener(v -> Ui.confirm(this, "Выйти из аккаунта? Данные на телефоне останутся.", "Выйти", () -> { Cloud.signOut(this); build(); }));
        Button del = Ui.button(this, "Удалить аккаунт", Ui.SOFT, RED);
        root.addView(del, Ui.lp(this, 8));
        del.setOnClickListener(v -> Ui.confirm(this, "Удалить аккаунт и облачный профиль? Друзья перестанут вас видеть. Тренировки на телефоне останутся.", "Удалить", () -> {
            status.setText("Удаляю…");
            final Context app = getApplicationContext();
            Cloud.async(this, () -> { Cloud.deleteAccount(app); return Boolean.TRUE; },
                    r -> { Toast.makeText(this, "Аккаунт удалён", Toast.LENGTH_SHORT).show(); build(); },
                    err -> status.setText(err));
        }));
    }
}
