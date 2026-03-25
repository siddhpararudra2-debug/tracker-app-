package com.expensetracker.network;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight HTTP helper that talks to the Flask backend.
 * Uses {@link HttpURLConnection} so no extra libraries are needed.
 *
 * <p><b>Base URL:</b> {@code http://10.0.2.2:5000} — the Android-emulator
 * alias that points to your host machine's {@code localhost}.</p>
 */
public class ApiClient {

    // 10.0.2.2 maps to localhost from the Android emulator
    private static final String BASE_URL = "http://10.0.2.2:5000";

    // ── Callback interfaces ───────────────────────────────────

    public interface ApiCallback {
        void onSuccess(String responseBody);
        void onError(String errorMessage);
    }

    // ── Public helpers ────────────────────────────────────────

    /** GET  /api/expenses/:userId */
    public static void getExpenses(int userId, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpGet("/api/expenses/" + userId);
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** POST /api/expenses/add */
    public static void addExpense(JSONObject body, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpPost("/api/expenses/add", body.toString());
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** PUT  /api/expenses/update/:id */
    public static void updateExpense(int id, JSONObject body, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpPut("/api/expenses/update/" + id, body.toString());
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** DELETE /api/expenses/delete/:id */
    public static void deleteExpense(int id, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpDelete("/api/expenses/delete/" + id);
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** GET /api/expenses/summary/:userId */
    public static void getSummary(int userId, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpGet("/api/expenses/summary/" + userId);
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** POST /api/users/register */
    public static void register(JSONObject body, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpPost("/api/users/register", body.toString());
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    /** POST /api/users/login */
    public static void login(JSONObject body, ApiCallback callback) {
        runInBackground(() -> {
            try {
                String response = httpPost("/api/users/login", body.toString());
                callback.onSuccess(response);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    // ── Core HTTP methods ─────────────────────────────────────

    private static String httpGet(String path) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        return readResponse(conn);
    }

    private static String httpPost(String path, String jsonBody) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
        return readResponse(conn);
    }

    private static String httpPut(String path, String jsonBody) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
        return readResponse(conn);
    }

    private static String httpDelete(String path) throws Exception {
        URL url = new URL(BASE_URL + path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");
        return readResponse(conn);
    }

    private static String readResponse(HttpURLConnection conn) throws Exception {
        int code = conn.getResponseCode();
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        code >= 200 && code < 300
                                ? conn.getInputStream()
                                : conn.getErrorStream(),
                        StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) sb.append(line);
        reader.close();
        if (code < 200 || code >= 300) {
            throw new Exception("HTTP " + code + ": " + sb);
        }
        return sb.toString();
    }

    // ── Threading helper ──────────────────────────────────────

    private static void runInBackground(Runnable task) {
        new Thread(task).start();
    }
}
