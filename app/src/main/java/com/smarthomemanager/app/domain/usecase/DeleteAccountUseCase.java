package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;

public class DeleteAccountUseCase {

    private final AuthRepository authRepository;

    public DeleteAccountUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(String currentPassword, RepositoryCallback<Void> callback) {
        authRepository.deleteAccount(currentPassword, callback);
    }
}
