package com.example.citizencomplainmanagementsystembyandroid;

import android.app.Application;

import com.example.citizencomplainmanagementsystembyandroid.util.ThemePreferences;

public class CitizenComplaintApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreferences.applySavedMode(this);
    }
}