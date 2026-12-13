package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.RepairRecord;

@Entity(tableName = "repairs")
public class RepairEntity {
    @PrimaryKey @NonNull public String repairId;
    @NonNull public String homeId;
    @Nullable public String assetId;
    @Nullable public String applianceId;
    @NonNull public String problemTitle;
    @Nullable public String description;
    public long reportedDate;
    @NonNull public String category;
    @Nullable public String technicianName;
    @Nullable public String technicianPhone;
    @Nullable public String serviceCenter;
    @Nullable public String diagnosis;
    @Nullable public String partsReplaced;
    public long labourCostPaise;
    public long partsCostPaise;
    public long additionalCostPaise;
    public long totalCostPaise;
    public long repairDate;
    public long completionDate;
    public long repairWarrantyEnd;
    @Nullable public String receiptUrl;
    @NonNull public String status;
    @NonNull public String reportedBy;
    public long createdAt;

    public RepairEntity(
            @NonNull String repairId, @NonNull String homeId, @Nullable String assetId,
            @Nullable String applianceId, @NonNull String problemTitle, @Nullable String description,
            long reportedDate, @NonNull String category, @Nullable String technicianName,
            @Nullable String technicianPhone, @Nullable String serviceCenter, @Nullable String diagnosis,
            @Nullable String partsReplaced, long labourCostPaise, long partsCostPaise,
            long additionalCostPaise, long totalCostPaise, long repairDate, long completionDate,
            long repairWarrantyEnd, @Nullable String receiptUrl, @NonNull String status,
            @NonNull String reportedBy, long createdAt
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

    public RepairRecord toDomain() {
        return new RepairRecord(repairId, homeId, assetId, applianceId, problemTitle, description,
                reportedDate, category, technicianName, technicianPhone, serviceCenter, diagnosis,
                partsReplaced, labourCostPaise, partsCostPaise, additionalCostPaise, totalCostPaise,
                repairDate, completionDate, repairWarrantyEnd, receiptUrl, status, reportedBy, createdAt);
    }

    public static RepairEntity fromDomain(RepairRecord r) {
        return new RepairEntity(r.getRepairId(), r.getHomeId(), r.getAssetId(), r.getApplianceId(),
                r.getProblemTitle(), r.getDescription(), r.getReportedDate(), r.getCategory(),
                r.getTechnicianName(), r.getTechnicianPhone(), r.getServiceCenter(), r.getDiagnosis(),
                r.getPartsReplaced(), r.getLabourCostPaise(), r.getPartsCostPaise(), r.getAdditionalCostPaise(),
                r.getTotalCostPaise(), r.getRepairDate(), r.getCompletionDate(), r.getRepairWarrantyEnd(),
                r.getReceiptUrl(), r.getStatus(), r.getReportedBy(), r.getCreatedAt());
    }
}
