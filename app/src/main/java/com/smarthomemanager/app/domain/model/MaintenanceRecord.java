package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MaintenanceRecord {

    @NonNull private final String maintenanceId;
    @NonNull private final String homeId;
    @Nullable private final String assetId;
    @Nullable private final String applianceId;
    @NonNull private final String title;
    @NonNull private final String category;
    @Nullable private final String description;
    private final long scheduledDate;
    private final long completedDate;
    @NonNull private final RecurrenceFrequency frequency;
    @Nullable private final String assignedTo;
    @Nullable private final String serviceProvider;
    private final long estimatedCostPaise;
    private final long actualCostPaise;
    @NonNull private final String status; // UPCOMING, PENDING, IN_PROGRESS, COMPLETED, OVERDUE, CANCELLED
    @Nullable private final String receiptUrl;
    @Nullable private final String notes;
    private final long createdAt;

    public MaintenanceRecord(
            @NonNull String maintenanceId,
            @NonNull String homeId,
            @Nullable String assetId,
            @Nullable String applianceId,
            @NonNull String title,
            @NonNull String category,
            @Nullable String description,
            long scheduledDate,
            long completedDate,
            @NonNull RecurrenceFrequency frequency,
            @Nullable String assignedTo,
            @Nullable String serviceProvider,
            long estimatedCostPaise,
            long actualCostPaise,
            @NonNull String status,
            @Nullable String receiptUrl,
            @Nullable String notes,
            long createdAt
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

    @NonNull public String getMaintenanceId() { return maintenanceId; }
    @NonNull public String getHomeId() { return homeId; }
    @Nullable public String getAssetId() { return assetId; }
    @Nullable public String getApplianceId() { return applianceId; }
    @NonNull public String getTitle() { return title; }
    @NonNull public String getCategory() { return category; }
    @Nullable public String getDescription() { return description; }
    public long getScheduledDate() { return scheduledDate; }
    public long getCompletedDate() { return completedDate; }
    @NonNull public RecurrenceFrequency getFrequency() { return frequency; }
    @Nullable public String getAssignedTo() { return assignedTo; }
    @Nullable public String getServiceProvider() { return serviceProvider; }
    public long getEstimatedCostPaise() { return estimatedCostPaise; }
    public long getActualCostPaise() { return actualCostPaise; }
    @NonNull public String getStatus() { return status; }
    @Nullable public String getReceiptUrl() { return receiptUrl; }
    @Nullable public String getNotes() { return notes; }
    public long getCreatedAt() { return createdAt; }
}
