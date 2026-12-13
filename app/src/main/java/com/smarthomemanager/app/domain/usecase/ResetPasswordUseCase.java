package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class ResetPasswordUseCase {

    private final AuthRepository authRepository;

    public ResetPasswordUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(String email, RepositoryCallback<Void> callback) {
        ValidationResult emailResult = AuthValidator.validateEmail(email);
        if (!emailResult.isValid()) {
            callback.onResult(Resource.error(emailResult.getErrorMessage(), null));
            return;
        }
        authRepository.sendPasswordReset(email, callback);
    }
}
