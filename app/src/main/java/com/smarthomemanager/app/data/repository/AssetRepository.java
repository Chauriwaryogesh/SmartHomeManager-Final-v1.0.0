package com.smarthomemanager.app.data.repository;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.AssetDao;
import com.smarthomemanager.app.data.local.entity.AssetEntity;
import com.smarthomemanager.app.data.remote.FirebaseStorageDataSource;
import com.smarthomemanager.app.data.remote.FirestoreOperationsDataSource;
import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.validation.AssetValidator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class AssetRepository {

    private final FirestoreOperationsDataSource remote;
    private final FirebaseStorageDataSource storage;
    private final AssetDao assetDao;
    private final HomeRepository homeRepository;
    private final ExecutorService ioExecutor;

    public AssetRepository(
            FirestoreOperationsDataSource remote,
            FirebaseStorageDataSource storage,
            AssetDao assetDao,
            HomeRepository homeRepository,
            ExecutorService ioExecutor
    ) {
        this.remote = remote;
        this.storage = storage;
        this.assetDao = assetDao;
        this.homeRepository = homeRepository;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Asset>> observeAssets(String homeId) {
        return Transformations.map(assetDao.observeAssets(homeId), list -> {
            List<Asset> res = new ArrayList<>();
            if (list != null) for (AssetEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<Asset> observeAsset(String assetId) {
        return Transformations.map(assetDao.observeAsset(assetId), e -> e == null ? null : e.toDomain());
    }

    public void saveAsset(Asset asset, Uri photoUri, String actorUid, RepositoryCallback<Asset> callback) {
        ioExecutor.execute(() -> {
            List<AssetEntity> existing = assetDao.getAssetsSync(asset.getHomeId());
            List<Asset> existingDomain = new ArrayList<>();
            for (AssetEntity e : existing) existingDomain.add(e.toDomain());
            if (AssetValidator.isDuplicateSerial(existingDomain, asset.getSerialNumber(), asset.getAssetId())) {
                callback.onResult(Resource.error("An asset with this serial number already exists in this home.", null));
                return;
            }
            if (photoUri != null) {
                storage.uploadHomeFile(asset.getHomeId(), "assets", asset.getAssetId() + ".jpg", photoUri, "image/jpeg")
                        .addOnSuccessListener(uri -> persistAsset(withImage(asset, uri.toString()), actorUid, callback))
                        .addOnFailureListener(e -> callback.onResult(Resource.error("Asset photo upload failed.", null)));
            } else {
                persistAsset(asset, actorUid, callback);
            }
        });
    }

    private void persistAsset(Asset asset, String actorUid, RepositoryCallback<Asset> callback) {
        ioExecutor.execute(() -> assetDao.upsert(AssetEntity.fromDomain(asset)));
        Map<String, Object> map = new HashMap<>();
        map.put("assetId", asset.getAssetId());
        map.put("homeId", asset.getHomeId());
        map.put("assetName", asset.getAssetName());
        map.put("category", asset.getCategory().name());
        map.put("brand", asset.getBrand());
        map.put("modelNumber", asset.getModelNumber());
        map.put("serialNumber", asset.getSerialNumber());
        map.put("purchaseDate", asset.getPurchaseDate());
        map.put("purchasePricePaise", asset.getPurchasePricePaise());
        map.put("estimatedValuePaise", asset.getEstimatedValuePaise());
        map.put("warrantyStart", asset.getWarrantyStart());
        map.put("warrantyEnd", asset.getWarrantyEnd());
        map.put("condition", asset.getCondition().name());
        map.put("status", asset.getStatus().name());
        map.put("imageUrl", asset.getImageUrl() == null ? "" : asset.getImageUrl());
        map.put("createdBy", asset.getCreatedBy());

        remote.upsertDoc(asset.getHomeId(), "assets", asset.getAssetId(), map)
                .addOnSuccessListener(unused -> {
                    homeRepository.logActivity(asset.getHomeId(), actorUid, "ASSET_SAVED", "ASSET",
                            asset.getAssetId(), "Saved asset "" + asset.getAssetName() + """);
                    callback.onResult(Resource.success(asset));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.success(asset)));
    }

    public void deleteAsset(String homeId, String assetId, String actorUid, RepositoryCallback<Void> callback) {
        ioExecutor.execute(() -> assetDao.deleteById(assetId));
        remote.deleteDoc(homeId, "assets", assetId)
                .addOnSuccessListener(unused -> {
                    homeRepository.logActivity(homeId, actorUid, "ASSET_DELETED", "ASSET", assetId, "Deleted asset");
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Delete failed on server.", null)));
    }

    private Asset withImage(Asset a, String url) {
        return new Asset(
                a.getAssetId(), a.getHomeId(), a.getAssetName(), a.getCategory(), a.getBrand(),
                a.getModelNumber(), a.getSerialNumber(), a.getDescription(), a.getPurchaseDate(),
                a.getPurchasePricePaise(), a.getEstimatedValuePaise(), a.getWarrantyStart(), a.getWarrantyEnd(),
                a.getSupplier(), a.getRoomId(), a.getFloorId(), a.getCondition(), url, a.getInvoiceUrl(),
                a.getWarrantyDocUrl(), a.getMaintenanceFrequencyDays(), a.getLastMaintenanceDate(),
                a.getNextMaintenanceDate(), a.getNotes(), a.getStatus(), a.getCreatedBy(), a.getCreatedAt(),
                System.currentTimeMillis()
        );
    }
}
