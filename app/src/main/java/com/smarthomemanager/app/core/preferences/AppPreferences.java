package com.smarthomemanager.app.core.preferences;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class AppPreferences {

    private static final String PREFS_NAME = "smart_home_manager_prefs";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_ANALYTICS_ENABLED = "analytics_enabled";
    private static final String KEY_TERMS_ACCEPTED_VERSION = "terms_accepted_version";
    private static final String KEY_ACTIVE_HOME_ID = "active_home_id";

    public static final String CURRENT_TERMS_VERSION = "1.0";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getThemeMode() {
        return prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setThemeMode(int mode) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
    }

    public boolean isAnalyticsEnabled() {
        return prefs.getBoolean(KEY_ANALYTICS_ENABLED, false);
    }

    public void setAnalyticsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ANALYTICS_ENABLED, enabled).apply();
    }

    public boolean hasAcceptedTerms() {
        return CURRENT_TERMS_VERSION.equals(prefs.getString(KEY_TERMS_ACCEPTED_VERSION, ""));
    }

    public void setTermsAccepted() {
        prefs.edit().putString(KEY_TERMS_ACCEPTED_VERSION, CURRENT_TERMS_VERSION).apply();
    }

    public String getActiveHomeId() {
        return prefs.getString(KEY_ACTIVE_HOME_ID, null);
    }

    public void setActiveHomeId(String homeId) {
        prefs.edit().putString(KEY_ACTIVE_HOME_ID, homeId).apply();
    }

    public void clearSessionData() {
        prefs.edit().remove(KEY_ACTIVE_HOME_ID).apply();
    }
}
