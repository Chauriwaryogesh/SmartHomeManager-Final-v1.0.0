package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.HomeEntity;

import java.util.List;

@Dao
public interface HomeDao {

    @Query("SELECT * FROM homes ORDER BY status ASC, createdAt DESC")
    LiveData<List<HomeEntity>> observeAllHomes();

    @Query("SELECT * FROM homes WHERE homeId = :homeId LIMIT 1")
    LiveData<HomeEntity> observeHome(String homeId);

    @Query("SELECT * FROM homes WHERE homeId = :homeId LIMIT 1")
    HomeEntity getHomeSync(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(HomeEntity home);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<HomeEntity> homes);

    @Query("DELETE FROM homes WHERE homeId = :homeId")
    void deleteById(String homeId);

    @Query("DELETE FROM homes")
    void clearAll();
}
