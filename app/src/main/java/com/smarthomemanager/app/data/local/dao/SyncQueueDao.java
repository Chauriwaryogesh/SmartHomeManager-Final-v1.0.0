package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.SyncQueueEntity;
import com.smarthomemanager.app.domain.model.SyncStatus;

import java.util.List;

@Dao
public interface SyncQueueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void enqueue(SyncQueueEntity item);

    @Query("SELECT * FROM sync_queue WHERE status != 'SYNCED' ORDER BY createdAt ASC")
    List<SyncQueueEntity> getPendingOperations();

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING_SYNC'")
    LiveData<Integer> observePendingCount();

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'SYNC_FAILED'")
    LiveData<Integer> observeFailedCount();

    @Query("UPDATE sync_queue SET status = :status, retryCount = :retryCount, lastError = :error, updatedAt = :updatedAt WHERE operationId = :operationId")
    void updateStatus(String operationId, SyncStatus status, int retryCount, String error, long updatedAt);

    @Query("DELETE FROM sync_queue WHERE operationId = :operationId")
    void deleteById(String operationId);

    @Query("DELETE FROM sync_queue")
    void clearAll();
}
