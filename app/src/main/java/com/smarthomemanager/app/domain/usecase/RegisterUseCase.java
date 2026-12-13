package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class RegisterUseCase {

    private final AuthRepository authRepository;

    public RegisterUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(
            String fullName,
            String email,
            String password,
            String confirmPassword,
            boolean termsAccepted,
            RepositoryCallback<UserProfile> callback
    ) {
        ValidationResult nameResult = AuthValidator.validateName(fullName);
        if (!nameResult.isValid()) {
            callback.onResult(Resource.error(nameResult.getErrorMessage(), null));
            return;
        }
        ValidationResult emailResult = AuthValidator.validateEmail(email);
        if (!emailResult.isValid()) {
            callback.onResult(Resource.error(emailResult.getErrorMessage(), null));
            return;
        }
        ValidationResult passResult = AuthValidator.validatePassword(password);
        if (!passResult.isValid()) {
            callback.onResult(Resource.error(passResult.getErrorMessage(), null));
            return;
        }
        ValidationResult confirmResult = AuthValidator.validateConfirmPassword(password, confirmPassword);
        if (!confirmResult.isValid()) {
            callback.onResult(Resource.error(confirmResult.getErrorMessage(), null));
            return;
        }
        if (!termsAccepted) {
            callback.onResult(Resource.error(
                    "Please accept the Privacy Policy and Terms of Service to continue.", null));
            return;
        }
        authRepository.registerWithEmail(fullName, email, password, callback);
    }
}
