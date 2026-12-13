package com.smarthomemanager.app.domain.usecase;

import android.net.Uri;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.data.repository.RepositoryCallback;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.validation.HomeValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

import java.util.Calendar;

public class CreateHomeUseCase {

    private final HomeRepository homeRepository;

    public CreateHomeUseCase(HomeRepository homeRepository) {
        this.homeRepository = homeRepository;
    }

    public void execute(
            Home home,
            String ownerName,
            String ownerEmail,
            Uri coverPhotoUri,
            RepositoryCallback<Home> callback
    ) {
        ValidationResult check = validate(home);
        if (!check.isValid()) {
            callback.onResult(Resource.error(check.getErrorMessage(), null));
            return;
        }
        homeRepository.createHome(home, ownerName, ownerEmail, coverPhotoUri, callback);
    }

    public ValidationResult validate(Home home) {
        ValidationResult r = HomeValidator.validateHomeName(home.getHomeName());
        if (!r.isValid()) return r;
        r = HomeValidator.validateAddress(home.getAddress());
        if (!r.isValid()) return r;
        r = HomeValidator.validateCityOrState(home.getCity(), "City");
        if (!r.isValid()) return r;
        r = HomeValidator.validateCityOrState(home.getState(), "State");
        if (!r.isValid()) return r;
        r = HomeValidator.validatePinCode(home.getPinCode());
        if (!r.isValid()) return r;
        r = HomeValidator.validateFloorsCount(home.getFloorsCount());
        if (!r.isValid()) return r;
        r = HomeValidator.validateRoomsCount(home.getRoomsCount());
        if (!r.isValid()) return r;
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        r = HomeValidator.validateOptionalConstructionYear(home.getConstructionYear(), currentYear);
        if (!r.isValid()) return r;
        return HomeValidator.validateOptionalCarpetArea(home.getCarpetArea());
    }
}
