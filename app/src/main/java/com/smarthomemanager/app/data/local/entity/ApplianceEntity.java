package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.Appliance;

@Entity(tableName = "appliances")
public class ApplianceEntity {
    @PrimaryKey @NonNull public String applianceId;
    @NonNull public String homeId;
    @NonNull public String name;
    @NonNull public String applianceType;
    @NonNull public String brand;
    @NonNull public String model;
    @NonNull public String serialNumber;
    @Nullable public String roomId;
    public long purchaseDate;
    public long purchasePricePaise;
    public long warrantyEnd;
    public long installationDate;
    @Nullable public String serviceProvider;
    @Nullable public String serviceContact;
    public int serviceIntervalDays;
    public long lastServiceDate;
    public long nextServiceDate;
    @NonNull public String condition;
    @Nullable public String imageUrl;
    @Nullable public String notes;
    @NonNull public String status;
    public long createdAt;

    public ApplianceEntity(
            @NonNull String applianceId, @NonNull String homeId, @NonNull String name,
            @NonNull String applianceType, @NonNull String brand, @NonNull String model,
            @NonNull String serialNumber, @Nullable String roomId, long purchaseDate,
            long purchasePricePaise, long warrantyEnd, long installationDate,
            @Nullable String serviceProvider, @Nullable String serviceContact, int serviceIntervalDays,
            long lastServiceDate, long nextServiceDate, @NonNull String condition,
            @Nullable String imageUrl, @Nullable String notes, @NonNull String status, long createdAt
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

    public Appliance toDomain() {
        return new Appliance(applianceId, homeId, name, applianceType, brand, model, serialNumber,
                roomId, purchaseDate, purchasePricePaise, warrantyEnd, installationDate, serviceProvider,
                serviceContact, serviceIntervalDays, lastServiceDate, nextServiceDate, condition,
                imageUrl, notes, status, createdAt);
    }

    public static ApplianceEntity fromDomain(Appliance a) {
        return new ApplianceEntity(a.getApplianceId(), a.getHomeId(), a.getName(), a.getApplianceType(),
                a.getBrand(), a.getModel(), a.getSerialNumber(), a.getRoomId(), a.getPurchaseDate(),
                a.getPurchasePricePaise(), a.getWarrantyEnd(), a.getInstallationDate(),
                a.getServiceProvider(), a.getServiceContact(), a.getServiceIntervalDays(),
                a.getLastServiceDate(), a.getNextServiceDate(), a.getCondition(), a.getImageUrl(),
                a.getNotes(), a.getStatus(), a.getCreatedAt());
    }
}
