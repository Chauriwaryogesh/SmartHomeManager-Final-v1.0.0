package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.RoomEntity;

import java.util.List;

@Dao
public interface RoomDao {

    @Query("SELECT * FROM rooms WHERE homeId = :homeId ORDER BY roomName ASC")
    LiveData<List<RoomEntity>> observeRooms(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(RoomEntity room);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<RoomEntity> rooms);

    @Query("DELETE FROM rooms WHERE roomId = :roomId")
    void deleteById(String roomId);

    @Query("DELETE FROM rooms WHERE homeId = :homeId")
    void deleteByHomeId(String homeId);

    @Query("DELETE FROM rooms")
    void clearAll();
}
