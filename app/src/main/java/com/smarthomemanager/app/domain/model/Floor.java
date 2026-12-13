package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;

public class Floor {

    @NonNull private final String floorId;
    @NonNull private final String homeId;
    @NonNull private final String floorName;
    private final int floorNumber;
    private final long createdAt;

    public Floor(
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

    @NonNull public String getFloorId() { return floorId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getFloorName() { return floorName; }
    public int getFloorNumber() { return floorNumber; }
    public long getCreatedAt() { return createdAt; }
}
