package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.ActivityLog;

@Entity(tableName = "activity_logs")
public class ActivityLogEntity {

    @PrimaryKey
    @NonNull public String logId;
    @NonNull public String homeId;
    @NonNull public String userId;
    @NonNull public String action;
    @NonNull public String entityType;
    @NonNull public String entityId;
    @NonNull public String details;
    public long timestamp;

    public ActivityLogEntity(
            @NonNull String logId,
            @NonNull String homeId,
            @NonNull String userId,
            @NonNull String action,
            @NonNull String entityType,
            @NonNull String entityId,
            @NonNull String details,
            long timestamp
    ) {
        this.logId = logId;
        this.homeId = homeId;
        this.userId = userId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
        this.timestamp = timestamp;
    }

    public ActivityLog toDomain() {
        return new ActivityLog(logId, homeId, userId, action, entityType, entityId, details, timestamp);
    }

    public static ActivityLogEntity fromDomain(ActivityLog log) {
        return new ActivityLogEntity(
                log.getLogId(),
                log.getHomeId(),
                log.getUserId(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getDetails(),
                log.getTimestamp()
        );
    }
}
