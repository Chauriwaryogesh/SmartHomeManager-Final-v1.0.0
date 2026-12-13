package com.smarthomemanager.app.presentation.assets;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.repository.AssetRepository;
import com.smarthomemanager.app.data.repository.AuthRepository;
import com.smarthomemanager.app.data.repository.HomeRepository;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.validation.AssetValidator;
import com.smarthomemanager.app.domain.validation.ValidationResult;

import java.util.List;

public class AssetsViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final HomeRepository homeRepository;
    private final AssetRepository assetRepository;

    private final MutableLiveData<Resource<Asset>> saveState = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> deleteState = new MutableLiveData<>();

    public AssetsViewModel(AuthRepository authRepository, HomeRepository homeRepository, AssetRepository assetRepository) {
        this.authRepository = authRepository;
        this.homeRepository = homeRepository;
        this.assetRepository = assetRepository;
    }

    public String getActiveHomeId() {
        String id = homeRepository.getActiveHomeId();
        return id == null ? "" : id;
    }

    public String getCurrentUserId() {
        FirebaseUser u = authRepository.getCurrentFirebaseUser();
        return u != null ? u.getUid() : "";
    }

    public LiveData<List<Asset>> observeAssets() {
        return assetRepository.observeAssets(getActiveHomeId());
    }

    public LiveData<Asset> observeAsset(String assetId) {
        return assetRepository.observeAsset(assetId);
    }

    public LiveData<Resource<Asset>> getSaveState() {
        return saveState;
    }

    public LiveData<Resource<Void>> getDeleteState() {
        return deleteState;
    }

    public void saveAsset(Asset asset, Uri photoUri) {
        ValidationResult check = AssetValidator.validateAsset(
                asset.getAssetName(), asset.getPurchasePricePaise(),
                asset.getWarrantyStart(), asset.getWarrantyEnd());
        if (!check.isValid()) {
            saveState.setValue(Resource.error(check.getErrorMessage(), null));
            return;
        }
        saveState.setValue(Resource.loading(null));
        assetRepository.saveAsset(asset, photoUri, getCurrentUserId(), saveState::postValue);
    }

    public void deleteAsset(String assetId) {
        deleteState.setValue(Resource.loading(null));
        assetRepository.deleteAsset(getActiveHomeId(), assetId, getCurrentUserId(), deleteState::postValue);
    }
}
