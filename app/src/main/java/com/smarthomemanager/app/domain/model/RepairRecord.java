package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class RepairRecord {

    @NonNull private final String repairId;
    @NonNull private final String homeId;
    @Nullable private final String assetId;
    @Nullable private final String applianceId;
    @NonNull private final String problemTitle;
    @Nullable private final String description;
    private final long reportedDate;
    @NonNull private final String category;
    @Nullable private final String technicianName;
    @Nullable private final String technicianPhone;
    @Nullable private final String serviceCenter;
    @Nullable private final String diagnosis;
    @Nullable private final String partsReplaced;
    private final long labourCostPaise;
    private final long partsCostPaise;
    private final long additionalCostPaise;
    private final long totalCostPaise;
    private final long repairDate;
    private final long completionDate;
    private final long repairWarrantyEnd;
    @Nullable private final String receiptUrl;
    @NonNull private final String status; // REPORTED, ASSIGNED, INSPECTION, QUOTATION_RECEIVED, APPROVED, IN_PROGRESS, COMPLETED, CANCELLED
    @NonNull private final String reportedBy;
    private final long createdAt;

    public RepairRecord(
            @NonNull String repairId,
            @NonNull String homeId,
            @Nullable String assetId,
            @Nullable String applianceId,
            @NonNull String problemTitle,
            @Nullable String description,
            long reportedDate,
            @NonNull String category,
            @Nullable String technicianName,
            @Nullable String technicianPhone,
            @Nullable String serviceCenter,
            @Nullable String diagnosis,
            @Nullable String partsReplaced,
            long labourCostPaise,
            long partsCostPaise,
            long additionalCostPaise,
            long totalCostPaise,
            long repairDate,
            long completionDate,
            long repairWarrantyEnd,
            @Nullable String receiptUrl,
            @NonNull String status,
            @NonNull String reportedBy,
            long createdAt
    ) {
        this.repairId = repairId;
        this.homeId = homeId;
        this.assetId = assetId;
        this.applianceId = applianceId;
        this.problemTitle = problemTitle;
        this.description = description;
        this.reportedDate = reportedDate;
        this.category = category;
        this.technicianName = technicianName;
        this.technicianPhone = technicianPhone;
        this.serviceCenter = serviceCenter;
        this.diagnosis = diagnosis;
        this.partsReplaced = partsReplaced;
        this.labourCostPaise = labourCostPaise;
        this.partsCostPaise = partsCostPaise;
        this.additionalCostPaise = additionalCostPaise;
        this.totalCostPaise = totalCostPaise;
        this.repairDate = repairDate;
        this.completionDate = completionDate;
        this.repairWarrantyEnd = repairWarrantyEnd;
        this.receiptUrl = receiptUrl;
        this.status = status;
        this.reportedBy = reportedBy;
        this.createdAt = createdAt;
    }

    @NonNull public String getRepairId() { return repairId; }
    @NonNull public String getHomeId() { return homeId; }
    @Nullable public String getAssetId() { return assetId; }
    @Nullable public String getApplianceId() { return applianceId; }
    @NonNull public String getProblemTitle() { return problemTitle; }
    @Nullable public String getDescription() { return description; }
    public long getReportedDate() { return reportedDate; }
    @NonNull public String getCategory() { return category; }
    @Nullable public String getTechnicianName() { return technicianName; }
    @Nullable public String getTechnicianPhone() { return technicianPhone; }
    @Nullable public String getServiceCenter() { return serviceCenter; }
    @Nullable public String getDiagnosis() { return diagnosis; }
    @Nullable public String getPartsReplaced() { return partsReplaced; }
    public long getLabourCostPaise() { return labourCostPaise; }
    public long getPartsCostPaise() { return partsCostPaise; }
    public long getAdditionalCostPaise() { return additionalCostPaise; }
    public long getTotalCostPaise() { return totalCostPaise; }
    public long getRepairDate() { return repairDate; }
    public long getCompletionDate() { return completionDate; }
    public long getRepairWarrantyEnd() { return repairWarrantyEnd; }
    @Nullable public String getReceiptUrl() { return receiptUrl; }
    @NonNull public String getStatus() { return status; }
    @NonNull public String getReportedBy() { return reportedBy; }
    public long getCreatedAt() { return createdAt; }
}
