package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.AppNotification;

@Entity(tableName = "notifications")
public class NotificationEntity {
    @PrimaryKey @NonNull public String notificationId;
    @NonNull public String homeId;
    @NonNull public String title;
    @NonNull public String message;
    @NonNull public String notificationType;
    @Nullable public String relatedEntityId;
    @NonNull public String recipientId;
    public boolean read;
    public long scheduledAt;
    public long createdAt;

    public NotificationEntity(
            @NonNull String notificationId, @NonNull String homeId, @NonNull String title,
            @NonNull String message, @NonNull String notificationType, @Nullable String relatedEntityId,
            @NonNull String recipientId, boolean read, long scheduledAt, long createdAt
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

    public AppNotification toDomain() {
        return new AppNotification(notificationId, homeId, title, message, notificationType,
                relatedEntityId, recipientId, read, scheduledAt, createdAt);
    }

    public static NotificationEntity fromDomain(AppNotification n) {
        return new NotificationEntity(n.getNotificationId(), n.getHomeId(), n.getTitle(), n.getMessage(),
                n.getNotificationType(), n.getRelatedEntityId(), n.getRecipientId(), n.isRead(),
                n.getScheduledAt(), n.getCreatedAt());
    }
}
