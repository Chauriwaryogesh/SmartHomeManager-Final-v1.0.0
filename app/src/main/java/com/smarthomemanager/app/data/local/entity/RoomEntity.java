package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.RoomItem;
import com.smarthomemanager.app.domain.model.RoomType;

@Entity(tableName = "rooms")
public class RoomEntity {

    @PrimaryKey
    @NonNull public String roomId;
    @NonNull public String homeId;
    @NonNull public String floorId;
    @NonNull public String roomName;
    @NonNull public String roomType;
    @Nullable public String description;
    public long createdAt;

    public RoomEntity(
            @NonNull String roomId,
            @NonNull String homeId,
            @NonNull String floorId,
            @NonNull String roomName,
            @NonNull String roomType,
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

    public RoomItem toDomain() {
        return new RoomItem(roomId, homeId, floorId, roomName, RoomType.fromString(roomType), description, createdAt);
    }

    public static RoomEntity fromDomain(RoomItem room) {
        return new RoomEntity(
                room.getRoomId(),
                room.getHomeId(),
                room.getFloorId(),
                room.getRoomName(),
                room.getRoomType().name(),
                room.getDescription(),
                room.getCreatedAt()
        );
    }
}
