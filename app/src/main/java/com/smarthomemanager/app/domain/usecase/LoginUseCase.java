package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class LoginUseCase {

    private final AuthRepository authRepository;

    public LoginUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(String email, String password, RepositoryCallback<UserProfile> callback) {
        ValidationResult emailResult = AuthValidator.validateEmail(email);
        if (!emailResult.isValid()) {
            callback.onResult(Resource.error(emailResult.getErrorMessage(), null));
            return;
        }
        if (password == null || password.isEmpty()) {
            callback.onResult(Resource.error("Password is required.", null));
            return;
        }
        authRepository.loginWithEmail(email, password, callback);
    }
}
