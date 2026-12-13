package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class AppNotification {

    @NonNull private final String notificationId;
    @NonNull private final String homeId;
    @NonNull private final String title;
    @NonNull private final String message;
    @NonNull private final String notificationType;
    @Nullable private final String relatedEntityId;
    @NonNull private final String recipientId;
    private final boolean read;
    private final long scheduledAt;
    private final long createdAt;

    public AppNotification(
            @NonNull String notificationId,
            @NonNull String homeId,
            @NonNull String title,
            @NonNull String message,
            @NonNull String notificationType,
            @Nullable String relatedEntityId,
            @NonNull String recipientId,
            boolean read,
            long scheduledAt,
            long createdAt
    ) {
        this.notificationId = notificationId;
        this.homeId = homeId;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
        this.relatedEntityId = relatedEntityId;
        this.recipientId = recipientId;
        this.read = read;
        this.scheduledAt = scheduledAt;
        this.createdAt = createdAt;
    }

    @NonNull public String getNotificationId() { return notificationId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getTitle() { return title; }
    @NonNull public String getMessage() { return message; }
    @NonNull public String getNotificationType() { return notificationType; }
    @Nullable public String getRelatedEntityId() { return relatedEntityId; }
    @NonNull public String getRecipientId() { return recipientId; }
    public boolean isRead() { return read; }
    public long getScheduledAt() { return scheduledAt; }
    public long getCreatedAt() { return createdAt; }
}
