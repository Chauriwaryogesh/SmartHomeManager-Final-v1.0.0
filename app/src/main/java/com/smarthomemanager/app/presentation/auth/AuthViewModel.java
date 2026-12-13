package com.smarthomemanager.app.presentation.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.domain.usecase.GoogleSignInUseCase;
import com.smarthomemanager.app.domain.usecase.LoginUseCase;
import com.smarthomemanager.app.domain.usecase.RegisterUseCase;
import com.smarthomemanager.app.domain.usecase.ResetPasswordUseCase;

public class AuthViewModel extends ViewModel {

    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;
    private final GoogleSignInUseCase googleSignInUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;
    private final AuthRepository authRepository;

    private final MutableLiveData<Resource<UserProfile>> authState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> resetPasswordState = new MutableLiveData<>();

    public AuthViewModel(
            LoginUseCase loginUseCase,
            RegisterUseCase registerUseCase,
            GoogleSignInUseCase googleSignInUseCase,
            ResetPasswordUseCase resetPasswordUseCase,
            AuthRepository authRepository
    ) {
        this.loginUseCase = loginUseCase;
        this.registerUseCase = registerUseCase;
        this.googleSignInUseCase = googleSignInUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
        this.authRepository = authRepository;
    }

    public LiveData<Resource<UserProfile>> getAuthState() {
        return authState;
    }

    public LiveData<Resource<Void>> getResetPasswordState() {
        return resetPasswordState;
    }

    public void login(String email, String password) {
        authState.setValue(Resource.loading(null));
        loginUseCase.execute(email, password, authState::postValue);
    }

    public void register(
            String fullName,
            String email,
            String password,
            String confirmPassword,
            boolean termsAccepted
    ) {
        authState.setValue(Resource.loading(null));
        registerUseCase.execute(fullName, email, password, confirmPassword, termsAccepted, authState::postValue);
    }

    public void signInWithGoogleIdToken(String idToken) {
        authState.setValue(Resource.loading(null));
        googleSignInUseCase.execute(idToken, authState::postValue);
    }

    public void resetPassword(String email) {
        resetPasswordState.setValue(Resource.loading(null));
        resetPasswordUseCase.execute(email, resetPasswordState::postValue);
    }

    public boolean isUserSignedIn() {
        return authRepository.isUserSignedIn();
    }
}
