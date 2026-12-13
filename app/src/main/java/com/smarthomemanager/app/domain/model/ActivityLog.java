package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;

public class ActivityLog {

    @NonNull private final String logId;
    @NonNull private final String homeId;
    @NonNull private final String userId;
    @NonNull private final String action;
    @NonNull private final String entityType;
    @NonNull private final String entityId;
    @NonNull private final String details;
    private final long timestamp;

    public ActivityLog(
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

    @NonNull public String getLogId() { return logId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getUserId() { return userId; }
    @NonNull public String getAction() { return action; }
    @NonNull public String getEntityType() { return entityType; }
    @NonNull public String getEntityId() { return entityId; }
    @NonNull public String getDetails() { return details; }
    public long getTimestamp() { return timestamp; }
}
