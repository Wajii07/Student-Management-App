package com.example.myapplication;
import android.content.Context;
import android.content.SharedPreferences;
public class SessionManager {
    private SharedPreferences preferences;
    private static final String PREF_NAME = "StudentHubSession";
    private static final String KEY_LOGIN = "isLoggedIn";
    private static final String KEY_EMAIL = "userEmail";
    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);
    }
    // Save login session
    public void saveLogin(String email) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_LOGIN, true);
        editor.putString(KEY_EMAIL, email);
        editor.apply();
    }
    // Check login status
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_LOGIN, false);
    }
    // Retrieve saved email
    public String getEmail() {
        return preferences.getString(KEY_EMAIL, "");
    }
    // Clear login session
    public void logout() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove(KEY_LOGIN);
        editor.remove(KEY_EMAIL);
        editor.apply();
    }
}