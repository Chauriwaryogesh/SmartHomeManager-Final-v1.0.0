package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeType;
import com.smarthomemanager.app.domain.model.OwnershipType;
import com.smarthomemanager.app.domain.model.SyncStatus;

@Entity(tableName = "homes")
public class HomeEntity {

    @PrimaryKey
    @NonNull public String homeId;
    @NonNull public String ownerId;
    @NonNull public String homeName;
    @NonNull public String homeType;
    @NonNull public String address;
    @NonNull public String city;
    @NonNull public String state;
    @NonNull public String pinCode;
    @NonNull public String country;
    public int floorsCount;
    public int roomsCount;
    @Nullable public Integer constructionYear;
    @Nullable public Double carpetArea;
    @Nullable public String imageUrl;
    @NonNull public String ownershipType;
    @Nullable public String electricityInfo;
    @NonNull public String status;
    public long createdAt;
    public long updatedAt;
    @NonNull public SyncStatus syncStatus;

    public HomeEntity(
            @NonNull String homeId,
            @NonNull String ownerId,
            @NonNull String homeName,
            @NonNull String homeType,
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
            @NonNull String ownershipType,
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

    public Home toDomain() {
        return new Home(
                homeId, ownerId, homeName, HomeType.fromString(homeType),
                address, city, state, pinCode, country,
                floorsCount, roomsCount, constructionYear, carpetArea,
                imageUrl, OwnershipType.fromString(ownershipType),
                electricityInfo, status, createdAt, updatedAt, syncStatus
        );
    }

    public static HomeEntity fromDomain(Home home) {
        return new HomeEntity(
                home.getHomeId(),
                home.getOwnerId(),
                home.getHomeName(),
                home.getHomeType().name(),
                home.getAddress(),
                home.getCity(),
                home.getState(),
                home.getPinCode(),
                home.getCountry(),
                home.getFloorsCount(),
                home.getRoomsCount(),
                home.getConstructionYear(),
                home.getCarpetArea(),
                home.getImageUrl(),
                home.getOwnershipType().name(),
                home.getElectricityInfo(),
                home.getStatus(),
                home.getCreatedAt(),
                home.getUpdatedAt(),
                home.getSyncStatus()
        );
    }
}
