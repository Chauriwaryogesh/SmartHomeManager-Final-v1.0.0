package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Appliance {

    @NonNull private final String applianceId;
    @NonNull private final String homeId;
    @NonNull private final String name;
    @NonNull private final String applianceType;
    @NonNull private final String brand;
    @NonNull private final String model;
    @NonNull private final String serialNumber;
    @Nullable private final String roomId;
    private final long purchaseDate;
    private final long purchasePricePaise;
    private final long warrantyEnd;
    private final long installationDate;
    @Nullable private final String serviceProvider;
    @Nullable private final String serviceContact;
    private final int serviceIntervalDays;
    private final long lastServiceDate;
    private final long nextServiceDate;
    @NonNull private final String condition;
    @Nullable private final String imageUrl;
    @Nullable private final String notes;
    @NonNull private final String status;
    private final long createdAt;

    public Appliance(
            @NonNull String applianceId,
            @NonNull String homeId,
            @NonNull String name,
            @NonNull String applianceType,
            @NonNull String brand,
            @NonNull String model,
            @NonNull String serialNumber,
            @Nullable String roomId,
            long purchaseDate,
            long purchasePricePaise,
            long warrantyEnd,
            long installationDate,
            @Nullable String serviceProvider,
            @Nullable String serviceContact,
            int serviceIntervalDays,
            long lastServiceDate,
            long nextServiceDate,
            @NonNull String condition,
            @Nullable String imageUrl,
            @Nullable String notes,
            @NonNull String status,
            long createdAt
    ) {
        this.applianceId = applianceId;
        this.homeId = homeId;
        this.name = name;
        this.applianceType = applianceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.roomId = roomId;
        this.purchaseDate = purchaseDate;
        this.purchasePricePaise = purchasePricePaise;
        this.warrantyEnd = warrantyEnd;
        this.installationDate = installationDate;
        this.serviceProvider = serviceProvider;
        this.serviceContact = serviceContact;
        this.serviceIntervalDays = serviceIntervalDays;
        this.lastServiceDate = lastServiceDate;
        this.nextServiceDate = nextServiceDate;
        this.condition = condition;
        this.imageUrl = imageUrl;
        this.notes = notes;
        this.status = status;
        this.createdAt = createdAt;
    }

    @NonNull public String getApplianceId() { return applianceId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getName() { return name; }
    @NonNull public String getApplianceType() { return applianceType; }
    @NonNull public String getBrand() { return brand; }
    @NonNull public String getModel() { return model; }
    @NonNull public String getSerialNumber() { return serialNumber; }
    @Nullable public String getRoomId() { return roomId; }
    public long getPurchaseDate() { return purchaseDate; }
    public long getPurchasePricePaise() { return purchasePricePaise; }
    public long getWarrantyEnd() { return warrantyEnd; }
    public long getInstallationDate() { return installationDate; }
    @Nullable public String getServiceProvider() { return serviceProvider; }
    @Nullable public String getServiceContact() { return serviceContact; }
    public int getServiceIntervalDays() { return serviceIntervalDays; }
    public long getLastServiceDate() { return lastServiceDate; }
    public long getNextServiceDate() { return nextServiceDate; }
    @NonNull public String getCondition() { return condition; }
    @Nullable public String getImageUrl() { return imageUrl; }
    @Nullable public String getNotes() { return notes; }
    @NonNull public String getStatus() { return status; }
    public long getCreatedAt() { return createdAt; }
}
