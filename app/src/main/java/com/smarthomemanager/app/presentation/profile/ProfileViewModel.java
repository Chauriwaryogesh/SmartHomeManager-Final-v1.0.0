package com.smarthomemanager.app.presentation.profile;

import android.net.Uri;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.preferences.AppPreferences;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.UserRepository;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.domain.usecase.ChangePasswordUseCase;
import com.smarthomemanager.app.domain.usecase.DeleteAccountUseCase;
import com.smarthomemanager.app.domain.usecase.UpdateProfileUseCase;

public class ProfileViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final UserRepository userRepository;
    private final UpdateProfileUseCase updateProfileUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final DeleteAccountUseCase deleteAccountUseCase;
    private final AppPreferences appPreferences;

    private final MutableLiveData<Resource<UserProfile>> updateState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> passwordState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> deleteAccountState = new MutableLiveData<>();

    public ProfileViewModel(
            AuthRepository authRepository,
            UserRepository userRepository,
            UpdateProfileUseCase updateProfileUseCase,
            ChangePasswordUseCase changePasswordUseCase,
            DeleteAccountUseCase deleteAccountUseCase,
            AppPreferences appPreferences
    ) {
        this.authRepository = authRepository;
        this.userRepository = userRepository;
        this.updateProfileUseCase = updateProfileUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.deleteAccountUseCase = deleteAccountUseCase;
        this.appPreferences = appPreferences;
    }

    public LiveData<UserProfile> observeCurrentUser() {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) {
            return new MutableLiveData<>(null);
        }
        return userRepository.observeUserProfile(user.getUid());
    }

    public LiveData<Resource<UserProfile>> getUpdateState() {
        return updateState;
    }

    public LiveData<Resource<Void>> getPasswordState() {
        return passwordState;
    }

    public LiveData<Resource<Void>> getDeleteAccountState() {
        return deleteAccountState;
    }

    public void updateProfile(String name, String phone, Uri newPhotoUri) {
        FirebaseUser user = authRepository.getCurrentFirebaseUser();
        if (user == null) {
            updateState.setValue(Resource.error("No authenticated user found.", null));
            return;
        }
        updateState.setValue(Resource.loading(null));
        updateProfileUseCase.execute(user.getUid(), name, phone, newPhotoUri, updateState::postValue);
    }

    public void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        passwordState.setValue(Resource.loading(null));
        changePasswordUseCase.execute(currentPassword, newPassword, confirmPassword, passwordState::postValue);
    }

    public void deleteAccount(String currentPassword) {
        deleteAccountState.setValue(Resource.loading(null));
        deleteAccountUseCase.execute(currentPassword, deleteAccountState::postValue);
    }

    public void logout() {
        authRepository.logout();
    }

    public int getThemeMode() {
        return appPreferences.getThemeMode();
    }

    public void setThemeMode(int mode) {
        appPreferences.setThemeMode(mode);
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public boolean isAnalyticsEnabled() {
        return appPreferences.isAnalyticsEnabled();
    }

    public void setAnalyticsEnabled(boolean enabled) {
        appPreferences.setAnalyticsEnabled(enabled);
    }
}
