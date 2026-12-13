package com.smarthomemanager.app.presentation.splash;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.presentation.auth.AuthActivity;
import com.smarthomemanager.app.presentation.main.MainActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);

        AuthRepository authRepository =
                ((SmartHomeApplication) getApplication()).getAppContainer().authRepository;

        Intent nextIntent = authRepository.isUserSignedIn()
                ? new Intent(this, MainActivity.class)
                : new Intent(this, AuthActivity.class);

        nextIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(nextIntent);
        finish();
    }
}
