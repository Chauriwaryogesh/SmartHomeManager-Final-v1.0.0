package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.FloorEntity;

import java.util.List;

@Dao
public interface FloorDao {

    @Query("SELECT * FROM floors WHERE homeId = :homeId ORDER BY floorNumber ASC")
    LiveData<List<FloorEntity>> observeFloors(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(FloorEntity floor);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<FloorEntity> floors);

    @Query("DELETE FROM floors WHERE floorId = :floorId")
    void deleteById(String floorId);

    @Query("DELETE FROM floors WHERE homeId = :homeId")
    void deleteByHomeId(String homeId);

    @Query("DELETE FROM floors")
    void clearAll();
}
