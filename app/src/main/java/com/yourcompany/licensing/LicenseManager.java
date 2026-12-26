package com.yourcompany.licensing;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;

public final class LicenseManager {

    // ---- Configure these two for your deployment ----
    public static final String BASE_URL = "https://your-server.example.com";
    private static final String SIGNING_SECRET = "CHANGE_ME_shared_signing_secret";

    private static final String PREFS = "license_cache";
    private static final int TIMEOUT_MS = 15000;
    private static final long OFFLINE_GRACE_MS = 24L * 60 * 60 * 1000;

    private LicenseManager() {}

    public static final class Result {
        public final boolean approved;
        public final int daysLeft;
        public final String plan;
        public final boolean fromCache;
        public final String message;

        Result(boolean approved, int daysLeft, String plan, boolean fromCache, String message) {
            this.approved = approved;
            this.daysLeft = daysLeft;
            this.plan = plan;
            this.fromCache = fromCache;
            this.message = message;
        }
    }

    public interface Callback {
        void onResult(Result result);
    }

    public static String getDeviceId(Context ctx) {
        try {
            String id = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (id != null && !id.isEmpty() && !"9774d56d682e549c".equals(id)) {
                return id;
            }
        } catch (Exception ignored) {}
        return (android.os.Build.MANUFACTURER + android.os.Build.MODEL)
                .replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
    }

    public static void check(final Context context, final String appVersion, final Callback callback) {
        final Context app = context.getApplicationContext();
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override public void run() {
                final Result r = checkSync(app, appVersion);
                main.post(new Runnable() {
                    @Override public void run() { callback.onResult(r); }
                });
            }
        }, "LicenseCheck").start();
    }

    public static Result checkSync(Context context, String appVersion) {
        String deviceId = getDeviceId(context);
        String nonce = randomNonce();

        try {
            JSONObject body = new JSONObject();
            body.put("deviceId", deviceId);
            body.put("nonce", nonce);
            body.put("appVersion", appVersion == null ? "" : appVersion);

            HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/check").openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(TIMEOUT_MS);
            c.setReadTimeout(TIMEOUT_MS);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            byte[] out = body.toString().getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(out.length);
            OutputStream os = c.getOutputStream();
            os.write(out);
            os.close();

            if (c.getResponseCode() != 200) {
                c.disconnect();
                return cachedOrFail(context, "Server error " + c.getResponseCode());
            }

            String resp = readAll(c);
            c.disconnect();

            JSONObject root = new JSONObject(resp);
            JSONObject d = root.getJSONObject("data");
            String sig = root.getString("sig");

            String expected = sign(
                    d.getString("deviceId"),
                    d.getBoolean("approved"),
                    d.getString("plan"),
                    d.getInt("daysLeft"),
                    d.getLong("expiresAt"),
                    d.getLong("serverTime"),
                    d.getString("nonce"),
                    d.getString("appVersion"));

            if (!constantTimeEquals(expected, sig) || !nonce.equals(d.getString("nonce"))) {
                return cachedOrFail(context, "Could not verify server reply");
            }

            boolean approved = d.getBoolean("approved");
            int daysLeft = d.getInt("daysLeft");
            String plan = d.getString("plan");
            long expiresAt = d.getLong("expiresAt");

            SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            sp.edit()
              .putBoolean("approved", approved)
              .putInt("daysLeft", daysLeft)
              .putString("plan", plan)
              .putLong("expiresAt", expiresAt)
              .putLong("cachedAt", System.currentTimeMillis())
              .apply();

            String msg = approved
                    ? ("Approved — " + daysLeft + " day" + (daysLeft == 1 ? "" : "s") + " left")
                    : (daysLeft <= 0 ? "Expired or not approved" : "Not approved");
            return new Result(approved, daysLeft, plan, false, msg);

        } catch (Exception e) {
            return cachedOrFail(context, "Offline: " + e.getClass().getSimpleName());
        }
    }

    private static Result cachedOrFail(Context context, String why) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long cachedAt = sp.getLong("cachedAt", 0);
        boolean wasApproved = sp.getBoolean("approved", false);
        long expiresAt = sp.getLong("expiresAt", 0);
        long now = System.currentTimeMillis();

        if (wasApproved && cachedAt > 0 && now - cachedAt <= OFFLINE_GRACE_MS && expiresAt > now) {
            int daysLeft = (int) Math.ceil((expiresAt - now) / (double) (24L * 60 * 60 * 1000));
            String plan = sp.getString("plan", "normal");
            return new Result(true, daysLeft, plan, true, why + " — using cached approval (" + daysLeft + "d)");
        }
        return new Result(false, 0, "none", true, why);
    }

    private static String sign(String deviceId, boolean approved, String plan, int daysLeft,
                               long expiresAt, long serverTime, String nonce, String appVersion) throws Exception {
        String base = deviceId + "|" + approved + "|" + plan + "|" + daysLeft + "|"
                + expiresAt + "|" + serverTime + "|" + nonce + "|" + appVersion;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SIGNING_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] h = mac.doFinal(base.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(h.length * 2);
        for (byte b : h) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null || a.length() != b.length()) return false;
        int r = 0;
        for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }

    private static String randomNonce() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static String readAll(HttpURLConnection c) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }
}
