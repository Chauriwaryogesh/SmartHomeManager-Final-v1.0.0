package com.smarthomemanager.app.presentation.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.smarthomemanager.app.R;
import com.smarthomemanager.app.SmartHomeApplication;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.databinding.ActivityMainBinding;
import com.smarthomemanager.app.presentation.auth.AuthActivity;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AuthRepository authRepository =
                ((SmartHomeApplication) getApplication()).getAppContainer().authRepository;
        if (!authRepository.isUserSignedIn()) {
            navigateToAuth();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.main_nav_host);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            Set<Integer> topLevelDestinations = new HashSet<>(Arrays.asList(
                    R.id.nav_dashboard,
                    R.id.nav_home,
                    R.id.nav_assets,
                    R.id.nav_tasks,
                    R.id.nav_more
            ));
            AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(topLevelDestinations).build();
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfig);
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                boolean isTopLevel = topLevelDestinations.contains(destination.getId());
                binding.bottomNavigation.setVisibility(isTopLevel ? View.VISIBLE : View.GONE);
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null && navController.navigateUp()) || super.onSupportNavigateUp();
    }

    public void navigateToAuth() {
        Intent intent = new Intent(this, AuthActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
