package com.smarthomemanager.app.domain.usecase;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.model.UserProfile;

public class GoogleSignInUseCase {

    private final AuthRepository authRepository;

    public GoogleSignInUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute(String idToken, RepositoryCallback<UserProfile> callback) {
        if (idToken == null || idToken.trim().isEmpty()) {
            callback.onResult(Resource.error("Invalid Google sign-in token.", null));
            return;
        }
        authRepository.signInWithGoogleIdToken(idToken, callback);
    }
}
