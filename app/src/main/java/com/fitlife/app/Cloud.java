package com.fitlife.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import com.fitlife.app.pet.Pet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Аккаунты, друзья и таблица лидеров. Работает через открытые REST-интерфейсы Firebase
 * (Authentication и Firestore), поэтому SDK и google-services.json не нужны.
 * Бесплатный тариф Spark карты не требует. Настройка описана в CLOUD_SETUP_RU.md.
 */
public final class Cloud {
    // ===== ВПИШИТЕ значения из консоли Firebase (Project settings → General) =====
    static final String API_KEY = "PASTE_WEB_API_KEY";
    static final String PROJECT_ID = "PASTE_PROJECT_ID";
    // ==============================================================================

    private Cloud() { }

    private static String keyOv = "", projOv = "";

    /** Подтягивает ключ и ID проекта, введённые в приложении (если в коде они не вписаны). */
    public static void load(Context c) {
        keyOv = Store.p(c).getString("cl_key", "");
        projOv = Store.p(c).getString("cl_proj", "");
    }

    public static void configure(Context c, String key, String proj) {
        Store.p(c).edit().putString("cl_key", key.trim()).putString("cl_proj", proj.trim()).apply();
        load(c);
    }

    private static String key() { return API_KEY.startsWith("PASTE") ? keyOv : API_KEY; }

    private static String proj() { return PROJECT_ID.startsWith("PASTE") ? projOv : PROJECT_ID; }

    public static boolean configured() {
        return !key().isEmpty() && !proj().isEmpty();
    }

    // ---------- асинхронность ----------

    public interface Work<T> { T run() throws Exception; }

    public interface Done<T> { void ok(T result); }

    public interface Fail { void err(String message); }

    /** Выполняет работу в фоне и возвращает результат в основном потоке. */
    public static <T> void async(final Activity a, final Work<T> work, final Done<T> ok, final Fail fail) {
        new Thread(() -> {
            try {
                final T r = work.run();
                if (ok != null) a.runOnUiThread(() -> { if (!a.isFinishing()) ok.ok(r); });
            } catch (final Exception e) {
                if (fail != null) a.runOnUiThread(() -> { if (!a.isFinishing()) fail.err(message(e)); });
            }
        }).start();
    }

    /** Тихо отправляет свою статистику в облако (после тренировки). Ничего не делает, если вы не вошли. */
    public static void pushAsync(Context c) {
        load(c);
        if (!configured() || !signedIn(c)) return;
        final Context app = c.getApplicationContext();
        new Thread(() -> {
            try { pushStats(app); } catch (Exception ignored) { }
        }).start();
    }

    // ---------- ошибки ----------

    static final class CloudException extends Exception {
        final int http;
        final String code;

        CloudException(int http, String code) {
            super(code);
            this.http = http;
            this.code = code;
        }

        static CloudException from(int http, String txt) {
            String code = "HTTP_" + http;
            try {
                String t = txt.trim();
                if (t.startsWith("[")) t = new JSONArray(t).optJSONObject(0).toString();
                JSONObject e = new JSONObject(t).optJSONObject("error");
                if (e != null) {
                    String m = e.optString("message", "");
                    String st = e.optString("status", "");
                    Matcher mt = Pattern.compile("^[A-Z0-9_]+(?=$|[\\s:])").matcher(m);
                    if (mt.find()) code = mt.group();
                    else if (!st.isEmpty()) code = st;
                }
            } catch (Exception ignored) { }
            return new CloudException(http, code);
        }
    }

    public static String message(Exception e) {
        if (e instanceof CloudException) {
            String c = ((CloudException) e).code;
            switch (c) {
                case "EMAIL_EXISTS": return "Эта почта уже зарегистрирована. Нажмите «Войти».";
                case "INVALID_LOGIN_CREDENTIALS":
                case "INVALID_PASSWORD":
                case "EMAIL_NOT_FOUND": return "Неверная почта или пароль.";
                case "WEAK_PASSWORD": return "Пароль слишком простой: нужно минимум 6 символов.";
                case "INVALID_EMAIL":
                case "MISSING_EMAIL": return "Проверьте адрес почты.";
                case "MISSING_PASSWORD": return "Введите пароль.";
                case "TOO_MANY_ATTEMPTS_TRY_LATER": return "Слишком много попыток. Подождите немного и повторите.";
                case "USER_DISABLED": return "Аккаунт отключён.";
                case "OPERATION_NOT_ALLOWED": return "В Firebase не включён вход по почте и паролю (см. инструкцию).";
                case "PERMISSION_DENIED": return "Нет доступа. Проверьте правила Firestore (см. инструкцию).";
                case "NOT_FOUND": return "Не найдено.";
                case "CODE_NOT_FOUND": return "Такого кода нет. Проверьте, что вы ввели его правильно.";
                case "BAD_CODE": return "Код друга состоит из 6 символов.";
                case "SELF": return "Это ваш собственный код.";
                case "ALREADY_FRIEND": return "Этот друг уже в списке.";
                case "TOO_MANY": return "В списке не может быть больше 50 друзей.";
                case "NOT_SIGNED_IN":
                case "TOKEN_EXPIRED":
                case "USER_NOT_FOUND": return "Нужно заново войти в аккаунт.";
                case "API_KEY_INVALID":
                case "INVALID_API_KEY": return "Неверный ключ API. Проверьте Web API Key в настройках Firebase.";
                default: return "Ошибка сервера: " + c;
            }
        }
        if (e instanceof IOException) return "Нет соединения с интернетом.";
        return String.valueOf(e.getMessage());
    }

    // ---------- HTTP ----------

    private static String readAll(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static JSONObject request(String method, String url, String body, String bearer, String ctype) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(12000);
            c.setReadTimeout(20000);
            if ("PATCH".equals(method)) {
                try {
                    c.setRequestMethod("PATCH");
                } catch (java.net.ProtocolException pe) {
                    c.setRequestMethod("POST");
                    c.setRequestProperty("X-HTTP-Method-Override", "PATCH");
                }
            } else {
                c.setRequestMethod(method);
            }
            if (bearer != null) c.setRequestProperty("Authorization", "Bearer " + bearer);
            c.setRequestProperty("Accept", "application/json");
            if (body != null) {
                byte[] bytes = body.getBytes("UTF-8");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", ctype);
                c.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream os = c.getOutputStream()) { os.write(bytes); }
            }
            int code = c.getResponseCode();
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            String txt = in == null ? "" : readAll(in);
            if (code >= 400) throw CloudException.from(code, txt);
            String t = txt.trim();
            if (t.isEmpty()) return new JSONObject();
            if (t.startsWith("[")) return new JSONObject().put("_arr", new JSONArray(t));
            return new JSONObject(t);
        } finally {
            c.disconnect();
        }
    }

    private static JSONObject http(String method, String url, String body, String bearer) throws Exception {
        return request(method, url, body, bearer, "application/json");
    }

    // ---------- сессия ----------

    private static SharedPreferences sp(Context c) { return Store.p(c); }

    public static boolean signedIn(Context c) {
        return !sp(c).getString("cl_uid", "").isEmpty() && !sp(c).getString("cl_refresh", "").isEmpty();
    }

    public static String uid(Context c) { return sp(c).getString("cl_uid", ""); }

    public static String email(Context c) { return sp(c).getString("cl_email", ""); }

    /** Код друга: его вводят друзья, чтобы найти вас. */
    public static String code(Context c) { return sp(c).getString("cl_code", ""); }

    public static void signOut(Context c) {
        sp(c).edit().remove("cl_uid").remove("cl_email").remove("cl_token").remove("cl_refresh").remove("cl_exp").remove("cl_code").apply();
    }

    private static String idUrl(String op) {
        return "https://identitytoolkit.googleapis.com/v1/accounts:" + op + "?key=" + key();
    }

    private static void saveSession(Context c, JSONObject r) throws JSONException {
        long exp = System.currentTimeMillis() + Long.parseLong(r.optString("expiresIn", "3600")) * 1000L;
        sp(c).edit()
                .putString("cl_uid", r.getString("localId"))
                .putString("cl_email", r.optString("email"))
                .putString("cl_token", r.getString("idToken"))
                .putString("cl_refresh", r.getString("refreshToken"))
                .putLong("cl_exp", exp)
                .apply();
    }

    public static void signUp(Context c, String email, String pass) throws Exception {
        JSONObject b = new JSONObject().put("email", email).put("password", pass).put("returnSecureToken", true);
        saveSession(c, http("POST", idUrl("signUp"), b.toString(), null));
    }

    public static void signIn(Context c, String email, String pass) throws Exception {
        JSONObject b = new JSONObject().put("email", email).put("password", pass).put("returnSecureToken", true);
        saveSession(c, http("POST", idUrl("signInWithPassword"), b.toString(), null));
    }

    public static void resetPassword(String email) throws Exception {
        JSONObject b = new JSONObject().put("requestType", "PASSWORD_RESET").put("email", email);
        http("POST", idUrl("sendOobCode"), b.toString(), null);
    }

    private static String token(Context c) throws Exception {
        long exp = sp(c).getLong("cl_exp", 0L);
        if (System.currentTimeMillis() < exp - 60000L) return sp(c).getString("cl_token", "");
        String rt = sp(c).getString("cl_refresh", "");
        if (rt.isEmpty()) throw new CloudException(401, "NOT_SIGNED_IN");
        String body = "grant_type=refresh_token&refresh_token=" + URLEncoder.encode(rt, "UTF-8");
        JSONObject r;
        try {
            r = request("POST", "https://securetoken.googleapis.com/v1/token?key=" + key(), body, null, "application/x-www-form-urlencoded");
        } catch (CloudException e) {
            if (e.code.equals("TOKEN_EXPIRED") || e.code.equals("USER_NOT_FOUND") || e.code.equals("USER_DISABLED") || e.code.equals("INVALID_REFRESH_TOKEN")) signOut(c);
            throw e;
        }
        long nexp = System.currentTimeMillis() + Long.parseLong(r.optString("expires_in", "3600")) * 1000L;
        sp(c).edit()
                .putString("cl_token", r.getString("id_token"))
                .putString("cl_refresh", r.optString("refresh_token", rt))
                .putLong("cl_exp", nexp)
                .apply();
        return r.getString("id_token");
    }

    // ---------- Firestore (значения) ----------

    private static String base() {
        return "https://firestore.googleapis.com/v1/projects/" + proj() + "/databases/(default)/documents";
    }

    private static JSONObject sv(String s) throws JSONException { return new JSONObject().put("stringValue", s); }

    private static JSONObject iv(long n) throws JSONException { return new JSONObject().put("integerValue", String.valueOf(n)); }

    private static JSONObject av(List<String> l) throws JSONException {
        JSONArray vals = new JSONArray();
        for (String s : l) vals.put(sv(s));
        JSONObject arr = new JSONObject();
        if (vals.length() > 0) arr.put("values", vals);
        return new JSONObject().put("arrayValue", arr);
    }

    private static String gs(JSONObject f, String k) {
        JSONObject v = f == null ? null : f.optJSONObject(k);
        return v == null ? "" : v.optString("stringValue", "");
    }

    private static long gi(JSONObject f, String k) {
        JSONObject v = f == null ? null : f.optJSONObject(k);
        if (v == null) return 0L;
        try { return Long.parseLong(v.optString("integerValue", "0")); } catch (Exception e) { return 0L; }
    }

    private static List<String> ga(JSONObject f, String k) {
        List<String> out = new ArrayList<>();
        JSONObject v = f == null ? null : f.optJSONObject(k);
        JSONObject arr = v == null ? null : v.optJSONObject("arrayValue");
        JSONArray vals = arr == null ? null : arr.optJSONArray("values");
        if (vals != null) for (int i = 0; i < vals.length(); i++) {
            JSONObject o = vals.optJSONObject(i);
            if (o != null) out.add(o.optString("stringValue", ""));
        }
        return out;
    }

    private static JSONObject getFields(String path, String tok) throws Exception {
        JSONObject d = http("GET", base() + "/" + path, null, tok);
        JSONObject f = d.optJSONObject("fields");
        return f == null ? new JSONObject() : f;
    }

    private static void patch(String path, JSONObject fields, String tok) throws Exception {
        StringBuilder mask = new StringBuilder();
        java.util.Iterator<String> it = fields.keys();
        while (it.hasNext()) mask.append(mask.length() == 0 ? "?" : "&").append("updateMask.fieldPaths=").append(it.next());
        http("PATCH", base() + "/" + path + mask, new JSONObject().put("fields", fields).toString(), tok);
    }

    // ---------- моя статистика ----------

    /** Статистика для таблицы: тот же набор, что и у обмена кодами. */
    static JSONObject myStats(Context c) {
        long ws = com.fitlife.app.lift.Store.weekStart();
        double vol = 0;
        for (JSONObject s : com.fitlife.app.lift.Store.finished(com.fitlife.app.lift.Store.db(c))) {
            if (s.optLong("id") >= ws) vol += com.fitlife.app.lift.Store.volume(s);
        }
        JSONObject o = new JSONObject();
        try {
            o.put("n", Pet.owner(c));
            o.put("s", Store.streak(c));
            o.put("w", Store.weekWorkouts(c));
            o.put("v", Math.round(vol));
            o.put("r", Pet.records(c));
            o.put("k", Pet.skin(c).equals("custom") ? "classic" : Pet.skin(c));
        } catch (Exception ignored) { }
        return o;
    }

    public static void pushStats(Context c) throws Exception {
        String tok = token(c);
        JSONObject st = myStats(c);
        JSONObject f = new JSONObject();
        f.put("n", sv(st.optString("n", "Игрок")));
        f.put("k", sv(st.optString("k", "classic")));
        f.put("wk", iv(com.fitlife.app.lift.Store.weekStart()));
        f.put("w", iv(st.optInt("w")));
        f.put("v", iv(st.optLong("v")));
        f.put("s", iv(st.optInt("s")));
        f.put("r", iv(st.optInt("r")));
        f.put("t", iv(System.currentTimeMillis()));
        patch("users/" + uid(c), f, tok);
    }

    // ---------- профиль и код друга ----------

    private static String newCode(String uid, String tok) throws Exception {
        String alpha = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random r = new Random();
        for (int i = 0; i < 8; i++) {
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < 6; k++) sb.append(alpha.charAt(r.nextInt(alpha.length())));
            try {
                JSONObject body = new JSONObject().put("fields", new JSONObject().put("uid", sv(uid)));
                http("POST", base() + "/codes?documentId=" + sb, body.toString(), tok);
                return sb.toString();
            } catch (CloudException e) {
                if (!"ALREADY_EXISTS".equals(e.code)) throw e;
            }
        }
        throw new CloudException(409, "CODE_FAIL");
    }

    /** Создаёт профиль при первом входе или подтягивает код друга и ники при последующих. */
    public static void ensureProfile(Context c, String nickname) throws Exception {
        String tok = token(c);
        String uid = uid(c);
        JSONObject f = null;
        try {
            f = getFields("users/" + uid, tok);
        } catch (CloudException e) {
            if (e.http != 404 && !"NOT_FOUND".equals(e.code)) throw e;
        }
        if (f != null && !gs(f, "c").isEmpty()) {
            sp(c).edit().putString("cl_code", gs(f, "c")).apply();
            if (!gs(f, "n").isEmpty()) sp(c).edit().putString("owner", gs(f, "n")).apply();
            return;
        }
        String name = nickname == null || nickname.trim().isEmpty() ? Pet.owner(c) : nickname.trim();
        String code = newCode(uid, tok);
        JSONObject nf = new JSONObject();
        nf.put("n", sv(name));
        nf.put("c", sv(code));
        nf.put("fr", av(new ArrayList<String>()));
        patch("users/" + uid, nf, tok);
        sp(c).edit().putString("cl_code", code).putString("owner", name).apply();
        pushStats(c);
    }

    // ---------- друзья ----------

    public static List<String> myFriendIds(Context c) throws Exception {
        return ga(getFields("users/" + uid(c), token(c)), "fr");
    }

    private static void saveFriends(Context c, List<String> fr, String tok) throws Exception {
        patch("users/" + uid(c), new JSONObject().put("fr", av(fr)), tok);
    }

    /** Добавляет друга по его коду. Возвращает имя друга. */
    public static String addFriend(Context c, String rawCode) throws Exception {
        String code = rawCode.trim().toUpperCase(java.util.Locale.ROOT);
        if (code.length() < 4) throw new CloudException(400, "BAD_CODE");
        String tok = token(c);
        JSONObject f;
        try {
            f = getFields("codes/" + code, tok);
        } catch (CloudException e) {
            if (e.http == 404 || "NOT_FOUND".equals(e.code)) throw new CloudException(404, "CODE_NOT_FOUND");
            throw e;
        }
        String fid = gs(f, "uid");
        if (fid.isEmpty()) throw new CloudException(404, "CODE_NOT_FOUND");
        if (fid.equals(uid(c))) throw new CloudException(400, "SELF");
        List<String> fr = ga(getFields("users/" + uid(c), tok), "fr");
        if (fr.contains(fid)) throw new CloudException(409, "ALREADY_FRIEND");
        if (fr.size() >= 50) throw new CloudException(400, "TOO_MANY");
        fr.add(fid);
        saveFriends(c, fr, tok);
        String name = gs(getFields("users/" + fid, tok), "n");
        return name.isEmpty() ? "друг" : name;
    }

    public static void removeFriend(Context c, String friendUid) throws Exception {
        String tok = token(c);
        List<String> fr = ga(getFields("users/" + uid(c), tok), "fr");
        fr.remove(friendUid);
        saveFriends(c, fr, tok);
    }

    /** Таблица: вы и ваши друзья. У каждого: id, n, k, w, v, s, r, me. Статистика прошлых недель обнуляется. */
    public static List<JSONObject> board(Context c) throws Exception {
        String tok = token(c);
        String me = uid(c);
        List<String> ids = new ArrayList<>();
        ids.add(me);
        for (String f : ga(getFields("users/" + me, tok), "fr")) if (!f.isEmpty() && !ids.contains(f)) ids.add(f);
        JSONArray docs = new JSONArray();
        String prefix = "projects/" + proj() + "/databases/(default)/documents/users/";
        for (String id : ids) docs.put(prefix + id);
        JSONObject res = http("POST", base() + ":batchGet", new JSONObject().put("documents", docs).toString(), tok);
        JSONArray arr = res.optJSONArray("_arr");
        long ws = com.fitlife.app.lift.Store.weekStart();
        List<JSONObject> out = new ArrayList<>();
        if (arr != null) for (int i = 0; i < arr.length(); i++) {
            JSONObject found = arr.optJSONObject(i) == null ? null : arr.optJSONObject(i).optJSONObject("found");
            if (found == null) continue;
            JSONObject f = found.optJSONObject("fields");
            String name = found.optString("name", "");
            String id = name.substring(name.lastIndexOf('/') + 1);
            boolean fresh = gi(f, "wk") == ws;
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("n", gs(f, "n"));
            o.put("k", gs(f, "k").isEmpty() ? "classic" : gs(f, "k"));
            o.put("w", fresh ? gi(f, "w") : 0);
            o.put("v", fresh ? gi(f, "v") : 0);
            o.put("s", gi(f, "s"));
            o.put("r", gi(f, "r"));
            o.put("me", id.equals(me));
            out.add(o);
        }
        return out;
    }

    public static void sortBy(List<JSONObject> l, final String key) {
        Collections.sort(l, new Comparator<JSONObject>() {
            @Override public int compare(JSONObject a, JSONObject b) {
                int d = Long.compare(b.optLong(key), a.optLong(key));
                if (d != 0) return d;
                d = Long.compare(b.optLong("w"), a.optLong("w"));
                return d != 0 ? d : Long.compare(b.optLong("s"), a.optLong("s"));
            }
        });
    }

    // ---------- удаление аккаунта ----------

    public static void deleteAccount(Context c) throws Exception {
        String tok = token(c);
        String uid = uid(c);
        String code = code(c);
        try { if (!code.isEmpty()) http("DELETE", base() + "/codes/" + code, null, tok); } catch (CloudException ignored) { }
        try { http("DELETE", base() + "/users/" + uid, null, tok); } catch (CloudException ignored) { }
        http("POST", idUrl("delete"), new JSONObject().put("idToken", tok).toString(), null);
        signOut(c);
    }
}
