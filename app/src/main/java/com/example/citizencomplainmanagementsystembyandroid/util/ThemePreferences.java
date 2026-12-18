package com.example.citizencomplainmanagementsystembyandroid.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePreferences {
    private static final String PREFERENCES_NAME = "appearance_preferences";
    private static final String KEY_DARK_MODE = "dark_mode";

    private ThemePreferences() {}

    public static void applySavedMode(Context context) {
        SharedPreferences preferences = getPreferences(context);
        if (preferences.contains(KEY_DARK_MODE)) {
            setDelegateMode(preferences.getBoolean(KEY_DARK_MODE, false));
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferences preferences = getPreferences(context);
        if (preferences.contains(KEY_DARK_MODE)) {
            return preferences.getBoolean(KEY_DARK_MODE, false);
        }
        int nightMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return nightMode == Configuration.UI_MODE_NIGHT_YES;
    }

    public static void setDarkMode(Context context, boolean enabled) {
        getPreferences(context).edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        setDelegateMode(enabled);
    }

    private static SharedPreferences getPreferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static void setDelegateMode(boolean enabled) {
        AppCompatDelegate.setDefaultNightMode(enabled
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}