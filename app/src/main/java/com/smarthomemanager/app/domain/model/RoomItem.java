package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class RoomItem {

    @NonNull private final String roomId;
    @NonNull private final String homeId;
    @NonNull private final String floorId;
    @NonNull private final String roomName;
    @NonNull private final RoomType roomType;
    @Nullable private final String description;
    private final long createdAt;

    public RoomItem(
            @NonNull String roomId,
            @NonNull String homeId,
            @NonNull String floorId,
            @NonNull String roomName,
            @NonNull RoomType roomType,
            @Nullable String description,
            long createdAt
    ) {
        this.roomId = roomId;
        this.homeId = homeId;
        this.floorId = floorId;
        this.roomName = roomName;
        this.roomType = roomType;
        this.description = description;
        this.createdAt = createdAt;
    }

    @NonNull public String getRoomId() { return roomId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getFloorId() { return floorId; }
    @NonNull public String getRoomName() { return roomName; }
    @NonNull public RoomType getRoomType() { return roomType; }
    @Nullable public String getDescription() { return description; }
    public long getCreatedAt() { return createdAt; }
}
