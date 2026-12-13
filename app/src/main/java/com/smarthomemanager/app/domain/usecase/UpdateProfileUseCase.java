package com.smarthomemanager.app.domain.usecase;

import android.net.Uri;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.data.repository.UserRepository;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.domain.validation.AuthValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

public class UpdateProfileUseCase {

    private final UserRepository userRepository;

    public UpdateProfileUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void execute(
            String uid,
            String name,
            String phone,
            Uri newPhotoUri,
            RepositoryCallback<UserProfile> callback
    ) {
        ValidationResult nameResult = AuthValidator.validateName(name);
        if (!nameResult.isValid()) {
            callback.onResult(Resource.error(nameResult.getErrorMessage(), null));
            return;
        }
        ValidationResult phoneResult = AuthValidator.validateOptionalPhone(phone);
        if (!phoneResult.isValid()) {
            callback.onResult(Resource.error(phoneResult.getErrorMessage(), null));
            return;
        }
        userRepository.updateProfile(uid, name.trim(), phone == null ? "" : phone.trim(), newPhotoUri, callback);
    }
}
