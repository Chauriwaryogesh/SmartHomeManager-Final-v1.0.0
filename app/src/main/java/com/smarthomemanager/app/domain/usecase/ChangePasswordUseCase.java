package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class ChangePasswordUseCase {

    private final AuthRepository authRepository;

    public ChangePasswordUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(
            String currentPassword,
            String newPassword,
            String confirmPassword,
            RepositoryCallback<Void> callback
    ) {
        if (currentPassword == null || currentPassword.isEmpty()) {
            callback.onResult(Resource.error("Current password is required.", null));
            return;
        }
        ValidationResult newPassResult = AuthValidator.validatePassword(newPassword);
        if (!newPassResult.isValid()) {
            callback.onResult(Resource.error(newPassResult.getErrorMessage(), null));
            return;
        }
        ValidationResult confirmResult = AuthValidator.validateConfirmPassword(newPassword, confirmPassword);
        if (!confirmResult.isValid()) {
            callback.onResult(Resource.error(confirmResult.getErrorMessage(), null));
            return;
        }
        authRepository.changePassword(currentPassword, newPassword, callback);
    }
}
