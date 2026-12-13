package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.AssetCategory;
import com.smarthomemanager.app.domain.model.AssetCondition;
import com.smarthomemanager.app.domain.model.AssetStatus;

@Entity(tableName = "assets")
public class AssetEntity {

    @PrimaryKey @NonNull public String assetId;
    @NonNull public String homeId;
    @NonNull public String assetName;
    @NonNull public String category;
    @NonNull public String brand;
    @NonNull public String modelNumber;
    @NonNull public String serialNumber;
    @Nullable public String description;
    public long purchaseDate;
    public long purchasePricePaise;
    public long estimatedValuePaise;
    public long warrantyStart;
    public long warrantyEnd;
    @Nullable public String supplier;
    @Nullable public String roomId;
    @Nullable public String floorId;
    @NonNull public String condition;
    @Nullable public String imageUrl;
    @Nullable public String invoiceUrl;
    @Nullable public String warrantyDocUrl;
    public int maintenanceFrequencyDays;
    public long lastMaintenanceDate;
    public long nextMaintenanceDate;
    @Nullable public String notes;
    @NonNull public String status;
    @NonNull public String createdBy;
    public long createdAt;
    public long updatedAt;

    public AssetEntity(
            @NonNull String assetId, @NonNull String homeId, @NonNull String assetName,
            @NonNull String category, @NonNull String brand, @NonNull String modelNumber,
            @NonNull String serialNumber, @Nullable String description, long purchaseDate,
            long purchasePricePaise, long estimatedValuePaise, long warrantyStart, long warrantyEnd,
            @Nullable String supplier, @Nullable String roomId, @Nullable String floorId,
            @NonNull String condition, @Nullable String imageUrl, @Nullable String invoiceUrl,
            @Nullable String warrantyDocUrl, int maintenanceFrequencyDays, long lastMaintenanceDate,
            long nextMaintenanceDate, @Nullable String notes, @NonNull String status,
            @NonNull String createdBy, long createdAt, long updatedAt
    ) {
        this.assetId = assetId;
        this.homeId = homeId;
        this.assetName = assetName;
        this.category = category;
        this.brand = brand;
        this.modelNumber = modelNumber;
        this.serialNumber = serialNumber;
        this.description = description;
        this.purchaseDate = purchaseDate;
        this.purchasePricePaise = purchasePricePaise;
        this.estimatedValuePaise = estimatedValuePaise;
        this.warrantyStart = warrantyStart;
        this.warrantyEnd = warrantyEnd;
        this.supplier = supplier;
        this.roomId = roomId;
        this.floorId = floorId;
        this.condition = condition;
        this.imageUrl = imageUrl;
        this.invoiceUrl = invoiceUrl;
        this.warrantyDocUrl = warrantyDocUrl;
        this.maintenanceFrequencyDays = maintenanceFrequencyDays;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.notes = notes;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Asset toDomain() {
        return new Asset(
                assetId, homeId, assetName, AssetCategory.fromString(category), brand, modelNumber,
                serialNumber, description, purchaseDate, purchasePricePaise, estimatedValuePaise,
                warrantyStart, warrantyEnd, supplier, roomId, floorId, AssetCondition.fromString(condition),
                imageUrl, invoiceUrl, warrantyDocUrl, maintenanceFrequencyDays, lastMaintenanceDate,
                nextMaintenanceDate, notes, AssetStatus.fromString(status), createdBy, createdAt, updatedAt
        );
    }

    public static AssetEntity fromDomain(Asset a) {
        return new AssetEntity(
                a.getAssetId(), a.getHomeId(), a.getAssetName(), a.getCategory().name(), a.getBrand(),
                a.getModelNumber(), a.getSerialNumber(), a.getDescription(), a.getPurchaseDate(),
                a.getPurchasePricePaise(), a.getEstimatedValuePaise(), a.getWarrantyStart(), a.getWarrantyEnd(),
                a.getSupplier(), a.getRoomId(), a.getFloorId(), a.getCondition().name(), a.getImageUrl(),
                a.getInvoiceUrl(), a.getWarrantyDocUrl(), a.getMaintenanceFrequencyDays(),
                a.getLastMaintenanceDate(), a.getNextMaintenanceDate(), a.getNotes(), a.getStatus().name(),
                a.getCreatedBy(), a.getCreatedAt(), a.getUpdatedAt()
        );
    }
}
