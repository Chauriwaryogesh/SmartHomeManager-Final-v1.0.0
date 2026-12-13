package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.AssetEntity;

import java.util.List;

@Dao
public interface AssetDao {
    @Query("SELECT * FROM assets WHERE homeId = :homeId ORDER BY createdAt DESC")
    LiveData<List<AssetEntity>> observeAssets(String homeId);

    @Query("SELECT * FROM assets WHERE homeId = :homeId")
    List<AssetEntity> getAssetsSync(String homeId);

    @Query("SELECT * FROM assets WHERE assetId = :assetId LIMIT 1")
    LiveData<AssetEntity> observeAsset(String assetId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(AssetEntity asset);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<AssetEntity> assets);

    @Query("DELETE FROM assets WHERE assetId = :assetId")
    void deleteById(String assetId);

    @Query("DELETE FROM assets")
    void clearAll();
}
