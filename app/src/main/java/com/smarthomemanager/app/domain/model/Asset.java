package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Asset {

    @NonNull private final String assetId;
    @NonNull private final String homeId;
    @NonNull private final String assetName;
    @NonNull private final AssetCategory category;
    @NonNull private final String brand;
    @NonNull private final String modelNumber;
    @NonNull private final String serialNumber;
    @Nullable private final String description;
    private final long purchaseDate;
    private final long purchasePricePaise;
    private final long estimatedValuePaise;
    private final long warrantyStart;
    private final long warrantyEnd;
    @Nullable private final String supplier;
    @Nullable private final String roomId;
    @Nullable private final String floorId;
    @NonNull private final AssetCondition condition;
    @Nullable private final String imageUrl;
    @Nullable private final String invoiceUrl;
    @Nullable private final String warrantyDocUrl;
    private final int maintenanceFrequencyDays;
    private final long lastMaintenanceDate;
    private final long nextMaintenanceDate;
    @Nullable private final String notes;
    @NonNull private final AssetStatus status;
    @NonNull private final String createdBy;
    private final long createdAt;
    private final long updatedAt;

    public Asset(
            @NonNull String assetId,
            @NonNull String homeId,
            @NonNull String assetName,
            @NonNull AssetCategory category,
            @NonNull String brand,
            @NonNull String modelNumber,
            @NonNull String serialNumber,
            @Nullable String description,
            long purchaseDate,
            long purchasePricePaise,
            long estimatedValuePaise,
            long warrantyStart,
            long warrantyEnd,
            @Nullable String supplier,
            @Nullable String roomId,
            @Nullable String floorId,
            @NonNull AssetCondition condition,
            @Nullable String imageUrl,
            @Nullable String invoiceUrl,
            @Nullable String warrantyDocUrl,
            int maintenanceFrequencyDays,
            long lastMaintenanceDate,
            long nextMaintenanceDate,
            @Nullable String notes,
            @NonNull AssetStatus status,
            @NonNull String createdBy,
            long createdAt,
            long updatedAt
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

    @NonNull public String getAssetId() { return assetId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getAssetName() { return assetName; }
    @NonNull public AssetCategory getCategory() { return category; }
    @NonNull public String getBrand() { return brand; }
    @NonNull public String getModelNumber() { return modelNumber; }
    @NonNull public String getSerialNumber() { return serialNumber; }
    @Nullable public String getDescription() { return description; }
    public long getPurchaseDate() { return purchaseDate; }
    public long getPurchasePricePaise() { return purchasePricePaise; }
    public long getEstimatedValuePaise() { return estimatedValuePaise; }
    public long getWarrantyStart() { return warrantyStart; }
    public long getWarrantyEnd() { return warrantyEnd; }
    @Nullable public String getSupplier() { return supplier; }
    @Nullable public String getRoomId() { return roomId; }
    @Nullable public String getFloorId() { return floorId; }
    @NonNull public AssetCondition getCondition() { return condition; }
    @Nullable public String getImageUrl() { return imageUrl; }
    @Nullable public String getInvoiceUrl() { return invoiceUrl; }
    @Nullable public String getWarrantyDocUrl() { return warrantyDocUrl; }
    public int getMaintenanceFrequencyDays() { return maintenanceFrequencyDays; }
    public long getLastMaintenanceDate() { return lastMaintenanceDate; }
    public long getNextMaintenanceDate() { return nextMaintenanceDate; }
    @Nullable public String getNotes() { return notes; }
    @NonNull public AssetStatus getStatus() { return status; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }

    public boolean isWarrantyActive(long nowMillis) {
        return warrantyEnd > 0 && warrantyEnd >= nowMillis;
    }

    public boolean isWarrantyExpiringWithinDays(long nowMillis, int days) {
        if (warrantyEnd <= nowMillis) return false;
        long threshold = nowMillis + (days * 24L * 60L * 60L * 1000L);
        return warrantyEnd <= threshold;
    }

    /**
     * Straight-line annual depreciation estimation (default 10% per year, floored at 10% salvage value).
     */
    public long calculateDepreciatedValuePaise(long nowMillis, double annualRate) {
        if (purchasePricePaise <= 0 || purchaseDate <= 0 || nowMillis <= purchaseDate) {
            return purchasePricePaise;
        }
        double yearsElapsed = (nowMillis - purchaseDate) / (365.25 * 24.0 * 60.0 * 60.0 * 1000.0);
        double factor = Math.max(0.10, 1.0 - (yearsElapsed * annualRate));
        return Math.round(purchasePricePaise * factor);
    }
}
