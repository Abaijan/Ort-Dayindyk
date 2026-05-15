package com.ort.prep.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String PREFS_NAME = "ort_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_TIMER_DEFAULT = "timer_default";
    private static final String KEY_TIMER_SECONDS = "timer_seconds";
    private static final String KEY_QUESTIONS_DEFAULT = "questions_default";
    private static final String KEY_DB_POPULATED = "db_populated";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setLoggedIn(boolean loggedIn, String userId, String name, String email) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, loggedIn)
                .putString(KEY_USER_ID, userId)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_EMAIL, email)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Пользователь");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .putString(KEY_USER_ID, "")
                .apply();
    }

    public String getLanguage() {
        return prefs.getString(KEY_LANGUAGE, "ru");
    }

    public void setLanguage(String lang) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public boolean isTimerDefault() {
        return prefs.getBoolean(KEY_TIMER_DEFAULT, false);
    }

    public void setTimerDefault(boolean enabled) {
        prefs.edit().putBoolean(KEY_TIMER_DEFAULT, enabled).apply();
    }

    public int getTimerSeconds() {
        return prefs.getInt(KEY_TIMER_SECONDS, 60);
    }

    public void setTimerSeconds(int seconds) {
        prefs.edit().putInt(KEY_TIMER_SECONDS, seconds).apply();
    }

    public int getDefaultQuestionCount() {
        return prefs.getInt(KEY_QUESTIONS_DEFAULT, 20);
    }

    public void setDefaultQuestionCount(int count) {
        prefs.edit().putInt(KEY_QUESTIONS_DEFAULT, count).apply();
    }

    public boolean isDbPopulated() {
        return prefs.getBoolean(KEY_DB_POPULATED, false);
    }

    public void setDbPopulated(boolean populated) {
        prefs.edit().putBoolean(KEY_DB_POPULATED, populated).apply();
    }
}
