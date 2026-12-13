package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Home {

    @NonNull private final String homeId;
    @NonNull private final String ownerId;
    @NonNull private final String homeName;
    @NonNull private final HomeType homeType;
    @NonNull private final String address;
    @NonNull private final String city;
    @NonNull private final String state;
    @NonNull private final String pinCode;
    @NonNull private final String country;
    private final int floorsCount;
    private final int roomsCount;
    @Nullable private final Integer constructionYear;
    @Nullable private final Double carpetArea;
    @Nullable private final String imageUrl;
    @NonNull private final OwnershipType ownershipType;
    @Nullable private final String electricityInfo;
    @NonNull private final String status;
    private final long createdAt;
    private final long updatedAt;
    @NonNull private final SyncStatus syncStatus;

    public Home(
            @NonNull String homeId,
            @NonNull String ownerId,
            @NonNull String homeName,
            @NonNull HomeType homeType,
            @NonNull String address,
            @NonNull String city,
            @NonNull String state,
            @NonNull String pinCode,
            @NonNull String country,
            int floorsCount,
            int roomsCount,
            @Nullable Integer constructionYear,
            @Nullable Double carpetArea,
            @Nullable String imageUrl,
            @NonNull OwnershipType ownershipType,
            @Nullable String electricityInfo,
            @NonNull String status,
            long createdAt,
            long updatedAt,
            @NonNull SyncStatus syncStatus
    ) {
        this.homeId = homeId;
        this.ownerId = ownerId;
        this.homeName = homeName;
        this.homeType = homeType;
        this.address = address;
        this.city = city;
        this.state = state;
        this.pinCode = pinCode;
        this.country = country;
        this.floorsCount = floorsCount;
        this.roomsCount = roomsCount;
        this.constructionYear = constructionYear;
        this.carpetArea = carpetArea;
        this.imageUrl = imageUrl;
        this.ownershipType = ownershipType;
        this.electricityInfo = electricityInfo;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.syncStatus = syncStatus;
    }

    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getOwnerId() { return ownerId; }
    @NonNull public String getHomeName() { return homeName; }
    @NonNull public HomeType getHomeType() { return homeType; }
    @NonNull public String getAddress() { return address; }
    @NonNull public String getCity() { return city; }
    @NonNull public String getState() { return state; }
    @NonNull public String getPinCode() { return pinCode; }
    @NonNull public String getCountry() { return country; }
    public int getFloorsCount() { return floorsCount; }
    public int getRoomsCount() { return roomsCount; }
    @Nullable public Integer getConstructionYear() { return constructionYear; }
    @Nullable public Double getCarpetArea() { return carpetArea; }
    @Nullable public String getImageUrl() { return imageUrl; }
    @NonNull public OwnershipType getOwnershipType() { return ownershipType; }
    @Nullable public String getElectricityInfo() { return electricityInfo; }
    @NonNull public String getStatus() { return status; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    @NonNull public SyncStatus getSyncStatus() { return syncStatus; }

    public boolean isArchived() {
        return "ARCHIVED".equalsIgnoreCase(status);
    }

    public String getFormattedLocation() {
        StringBuilder sb = new StringBuilder();
        if (!city.isEmpty()) sb.append(city);
        if (!state.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(state);
        }
        if (!pinCode.isEmpty()) {
            if (sb.length() > 0) sb.append(" - ");
            sb.append(pinCode);
        }
        return sb.toString();
    }
}
