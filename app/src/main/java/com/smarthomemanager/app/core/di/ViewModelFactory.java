package com.smarthomemanager.app.core.di;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.smarthomemanager.app.presentation.assets.AssetsViewModel;
import com.smarthomemanager.app.presentation.auth.AuthViewModel;
import com.smarthomemanager.app.presentation.dashboard.DashboardViewModel;
import com.smarthomemanager.app.presentation.electricity.ElectricityViewModel;
import com.smarthomemanager.app.presentation.home.FamilyViewModel;
import com.smarthomemanager.app.presentation.home.HomeViewModel;
import com.smarthomemanager.app.presentation.operations.OperationsViewModel;
import com.smarthomemanager.app.presentation.profile.ProfileViewModel;

public class ViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer container;

    public ViewModelFactory(AppContainer container) {
        this.container = container;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(
                    container.loginUseCase, container.registerUseCase,
                    container.googleSignInUseCase, container.resetPasswordUseCase, container.authRepository
            );
        }
        if (modelClass.isAssignableFrom(ProfileViewModel.class)) {
            return (T) new ProfileViewModel(
                    container.authRepository, container.userRepository, container.updateProfileUseCase,
                    container.changePasswordUseCase, container.deleteAccountUseCase, container.appPreferences
            );
        }
        if (modelClass.isAssignableFrom(DashboardViewModel.class)) {
            return (T) new DashboardViewModel(
                    container.authRepository, container.userRepository, container.homeRepository,
                    container.assetRepository, container.operationsRepository,
                    container.database.syncQueueDao(), container.networkMonitor
            );
        }
        if (modelClass.isAssignableFrom(HomeViewModel.class)) {
            return (T) new HomeViewModel(
                    container.authRepository, container.homeRepository,
                    container.familyRepository, container.createHomeUseCase
            );
        }
        if (modelClass.isAssignableFrom(FamilyViewModel.class)) {
            return (T) new FamilyViewModel(
                    container.authRepository, container.familyRepository, container.inviteMemberUseCase
            );
        }
        if (modelClass.isAssignableFrom(AssetsViewModel.class)) {
            return (T) new AssetsViewModel(
                    container.authRepository, container.homeRepository, container.assetRepository
            );
        }
        if (modelClass.isAssignableFrom(ElectricityViewModel.class)) {
            return (T) new ElectricityViewModel(
                    container.authRepository, container.homeRepository, container.electricityRepository
            );
        }
        if (modelClass.isAssignableFrom(OperationsViewModel.class)) {
            return (T) new OperationsViewModel(
                    container.authRepository, container.homeRepository,
                    container.assetRepository, container.electricityRepository, container.operationsRepository
            );
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
