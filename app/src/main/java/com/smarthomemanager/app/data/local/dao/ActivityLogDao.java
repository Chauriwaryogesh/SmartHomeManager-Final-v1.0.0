package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.ActivityLogEntity;

import java.util.List;

@Dao
public interface ActivityLogDao {

    @Query("SELECT * FROM activity_logs WHERE homeId = :homeId ORDER BY timestamp DESC LIMIT 100")
    LiveData<List<ActivityLogEntity>> observeLogs(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(ActivityLogEntity log);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<ActivityLogEntity> logs);

    @Query("DELETE FROM activity_logs WHERE homeId = :homeId")
    void deleteByHomeId(String homeId);

    @Query("DELETE FROM activity_logs")
    void clearAll();
}
