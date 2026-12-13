package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;

@Entity(tableName = "maintenance_records")
public class MaintenanceEntity {
    @PrimaryKey @NonNull public String maintenanceId;
    @NonNull public String homeId;
    @Nullable public String assetId;
    @Nullable public String applianceId;
    @NonNull public String title;
    @NonNull public String category;
    @Nullable public String description;
    public long scheduledDate;
    public long completedDate;
    @NonNull public String frequency;
    @Nullable public String assignedTo;
    @Nullable public String serviceProvider;
    public long estimatedCostPaise;
    public long actualCostPaise;
    @NonNull public String status;
    @Nullable public String receiptUrl;
    @Nullable public String notes;
    public long createdAt;

    public MaintenanceEntity(
            @NonNull String maintenanceId, @NonNull String homeId, @Nullable String assetId,
            @Nullable String applianceId, @NonNull String title, @NonNull String category,
            @Nullable String description, long scheduledDate, long completedDate,
            @NonNull String frequency, @Nullable String assignedTo, @Nullable String serviceProvider,
            long estimatedCostPaise, long actualCostPaise, @NonNull String status,
            @Nullable String receiptUrl, @Nullable String notes, long createdAt
    ) {
        this.maintenanceId = maintenanceId;
        this.homeId = homeId;
        this.assetId = assetId;
        this.applianceId = applianceId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.scheduledDate = scheduledDate;
        this.completedDate = completedDate;
        this.frequency = frequency;
        this.assignedTo = assignedTo;
        this.serviceProvider = serviceProvider;
        this.estimatedCostPaise = estimatedCostPaise;
        this.actualCostPaise = actualCostPaise;
        this.status = status;
        this.receiptUrl = receiptUrl;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public MaintenanceRecord toDomain() {
        return new MaintenanceRecord(maintenanceId, homeId, assetId, applianceId, title, category,
                description, scheduledDate, completedDate, RecurrenceFrequency.fromString(frequency),
                assignedTo, serviceProvider, estimatedCostPaise, actualCostPaise, status,
                receiptUrl, notes, createdAt);
    }

    public static MaintenanceEntity fromDomain(MaintenanceRecord m) {
        return new MaintenanceEntity(m.getMaintenanceId(), m.getHomeId(), m.getAssetId(), m.getApplianceId(),
                m.getTitle(), m.getCategory(), m.getDescription(), m.getScheduledDate(), m.getCompletedDate(),
                m.getFrequency().name(), m.getAssignedTo(), m.getServiceProvider(), m.getEstimatedCostPaise(),
                m.getActualCostPaise(), m.getStatus(), m.getReceiptUrl(), m.getNotes(), m.getCreatedAt());
    }
}
