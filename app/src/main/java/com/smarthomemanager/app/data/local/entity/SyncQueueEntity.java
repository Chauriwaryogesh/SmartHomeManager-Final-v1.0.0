package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.SyncStatus;

@Entity(tableName = "sync_queue")
public class SyncQueueEntity {

    @PrimaryKey
    @NonNull
    public String operationId;
    @NonNull
    public String entityType;
    @NonNull
    public String entityId;
    @NonNull
    public String operationType;
    @NonNull
    public String payloadJson;
    @NonNull
    public SyncStatus status;
    public int retryCount;
    @Nullable
    public String lastError;
    public long createdAt;
    public long updatedAt;

    public SyncQueueEntity(
            @NonNull String operationId,
            @NonNull String entityType,
            @NonNull String entityId,
            @NonNull String operationType,
            @NonNull String payloadJson,
            @NonNull SyncStatus status,
            int retryCount,
            @Nullable String lastError,
            long createdAt,
            long updatedAt
    ) {
        this.operationId = operationId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.operationType = operationType;
        this.payloadJson = payloadJson;
        this.status = status;
        this.retryCount = retryCount;
        this.lastError = lastError;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
