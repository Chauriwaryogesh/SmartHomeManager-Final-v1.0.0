package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.Floor;

@Entity(tableName = "floors")
public class FloorEntity {

    @PrimaryKey
    @NonNull public String floorId;
    @NonNull public String homeId;
    @NonNull public String floorName;
    public int floorNumber;
    public long createdAt;

    public FloorEntity(
            @NonNull String floorId,
            @NonNull String homeId,
            @NonNull String floorName,
            int floorNumber,
            long createdAt
    ) {
        this.floorId = floorId;
        this.homeId = homeId;
        this.floorName = floorName;
        this.floorNumber = floorNumber;
        this.createdAt = createdAt;
    }

    public Floor toDomain() {
        return new Floor(floorId, homeId, floorName, floorNumber, createdAt);
    }

    public static FloorEntity fromDomain(Floor floor) {
        return new FloorEntity(
                floor.getFloorId(),
                floor.getHomeId(),
                floor.getFloorName(),
                floor.getFloorNumber(),
                floor.getCreatedAt()
        );
    }
}
