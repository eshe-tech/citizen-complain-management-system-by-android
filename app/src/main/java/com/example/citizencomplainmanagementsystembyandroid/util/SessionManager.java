package com.example.citizencomplainmanagementsystembyandroid.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.citizencomplainmanagementsystembyandroid.model.User;
import com.google.gson.Gson;

public class SessionManager {
    private static final String PREF_NAME = "CCMS_SESSION";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_USER = "user_json";
    private static final String KEY_BASE_URL = "base_url";

    public static final String DEFAULT_BASE_URL = "http://192.168.137.219:4000/";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;
    private final Gson gson;

    public SessionManager(Context context) {
        this.pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.editor = pref.edit();
        this.gson = new Gson();
    }

    public void saveAuthSession(String token, User user) {
        editor.putString(KEY_TOKEN, token);
        if (user != null) {
            editor.putString(KEY_USER, gson.toJson(user));
        }
        editor.apply();
    }

    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    public User getUser() {
        String json = pref.getString(KEY_USER, null);
        if (json == null) return null;
        try {
            return gson.fromJson(json, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isLoggedIn() {
        return getToken() != null && !getToken().isEmpty();
    }

    public String getBaseUrl() {
        String url = pref.getString(KEY_BASE_URL, DEFAULT_BASE_URL);
        if (url != null && url.contains(".4000") && !url.contains(":4000")) {
            url = url.replace(".4000", ":4000");
            editor.putString(KEY_BASE_URL, url);
            editor.apply();
        }
        return url;
    }

    public void setBaseUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            url = DEFAULT_BASE_URL;
        }
        url = url.trim();
        if (url.contains(".4000") && !url.contains(":4000")) {
            url = url.replace(".4000", ":4000");
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
        }
        if (!url.endsWith("/")) url += "/";
        editor.putString(KEY_BASE_URL, url);
        editor.apply();
    }

    public void clearSession() {
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_USER);
        editor.apply();
    }
}
