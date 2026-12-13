package com.smarthomemanager.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.smarthomemanager.app.core.di.AppContainer;
import com.smarthomemanager.app.core.preferences.AppPreferences;
import com.smarthomemanager.app.sync.SyncScheduler;

public class SmartHomeApplication extends Application {

    private AppContainer appContainer;

    @Override
    public void onCreate() {
        super.onCreate();

        AppPreferences preferences = new AppPreferences(this);
        AppCompatDelegate.setDefaultNightMode(preferences.getThemeMode());

        FirebaseApp.initializeApp(this);
        configureFirebaseSecurityAndPrivacy(preferences);

        appContainer = new AppContainer(this, preferences);
        SyncScheduler.schedulePeriodicSync(this);
    }

    private void configureFirebaseSecurityAndPrivacy(AppPreferences preferences) {
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        if (BuildConfig.DEBUG) {
            try {
                Class<?> debugFactoryClass = Class.forName(
                        "com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory");
                Object factory = debugFactoryClass.getMethod("getInstance").invoke(null);
                if (factory instanceof com.google.firebase.appcheck.AppCheckProviderFactory) {
                    firebaseAppCheck.installAppCheckProviderFactory(
                            (com.google.firebase.appcheck.AppCheckProviderFactory) factory);
                }
            } catch (Exception ignored) {
                firebaseAppCheck.installAppCheckProviderFactory(
                        PlayIntegrityAppCheckProviderFactory.getInstance());
            }
        } else {
            firebaseAppCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance());
        }

        boolean analyticsConsent = preferences.isAnalyticsEnabled();
        FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(analyticsConsent);
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG && analyticsConsent);
    }

    public AppContainer getAppContainer() {
        return appContainer;
    }
}
