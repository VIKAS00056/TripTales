package com.example.triptales.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {

    private static SharedPrefManager instance;
    private final SharedPreferences sharedPreferences;

    private SharedPrefManager(Context context) {
        sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context);
        }
        return instance;
    }

    public void saveAuthToken(String token) {
        sharedPreferences.edit().putString(Constants.KEY_TOKEN, token).apply();
    }

    public void saveBaseUrl(String url) {
        if (url != null && !url.trim().isEmpty()) {
            sharedPreferences.edit().putString(Constants.KEY_BASE_URL, url.trim()).apply();
        }
    }

    public String getBaseUrl() {
        return sharedPreferences.getString(Constants.KEY_BASE_URL, Constants.BASE_URL);
    }

    public void resetBaseUrl() {
        sharedPreferences.edit().remove(Constants.KEY_BASE_URL).apply();
    }

    public String getAuthToken() {
        return sharedPreferences.getString(Constants.KEY_TOKEN, null);
    }

    public void saveUserSession(Long userId, String name, String email, String token) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (userId != null) {
            editor.putLong(Constants.KEY_USER_ID, userId);
        }
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.putString(Constants.KEY_TOKEN, token);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    public long getUserId() {
        return sharedPreferences.getLong(Constants.KEY_USER_ID, -1);
    }

    public String getUserName() {
        return sharedPreferences.getString(Constants.KEY_USER_NAME, "Traveler");
    }

    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }

    public String getUserBio() {
        return sharedPreferences.getString(Constants.KEY_USER_BIO, "");
    }

    public void updateUserBio(String bio) {
        sharedPreferences.edit().putString(Constants.KEY_USER_BIO, bio).apply();
    }

    public void clearSession() {
        sharedPreferences.edit().clear().apply();
    }
}
