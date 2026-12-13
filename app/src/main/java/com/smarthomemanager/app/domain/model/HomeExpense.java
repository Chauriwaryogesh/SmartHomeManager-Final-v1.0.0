package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class HomeExpense {

    @NonNull private final String expenseId;
    @NonNull private final String homeId;
    @NonNull private final String category;
    @NonNull private final String description;
    private final long amountPaise;
    private final long paymentDate;
    @NonNull private final String paymentMethod;
    @Nullable private final String vendor;
    @Nullable private final String assetId;
    @Nullable private final String repairId;
    @Nullable private final String maintenanceId;
    @Nullable private final String receiptUrl;
    @NonNull private final String paymentStatus;
    @Nullable private final String notes;
    private final long createdAt;

    public HomeExpense(
            @NonNull String expenseId,
            @NonNull String homeId,
            @NonNull String category,
            @NonNull String description,
            long amountPaise,
            long paymentDate,
            @NonNull String paymentMethod,
            @Nullable String vendor,
            @Nullable String assetId,
            @Nullable String repairId,
            @Nullable String maintenanceId,
            @Nullable String receiptUrl,
            @NonNull String paymentStatus,
            @Nullable String notes,
            long createdAt
    ) {
        this.expenseId = expenseId;
        this.homeId = homeId;
        this.category = category;
        this.description = description;
        this.amountPaise = amountPaise;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.vendor = vendor;
        this.assetId = assetId;
        this.repairId = repairId;
        this.maintenanceId = maintenanceId;
        this.receiptUrl = receiptUrl;
        this.paymentStatus = paymentStatus;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    @NonNull public String getExpenseId() { return expenseId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getCategory() { return category; }
    @NonNull public String getDescription() { return description; }
    public long getAmountPaise() { return amountPaise; }
    public long getPaymentDate() { return paymentDate; }
    @NonNull public String getPaymentMethod() { return paymentMethod; }
    @Nullable public String getVendor() { return vendor; }
    @Nullable public String getAssetId() { return assetId; }
    @Nullable public String getRepairId() { return repairId; }
    @Nullable public String getMaintenanceId() { return maintenanceId; }
    @Nullable public String getReceiptUrl() { return receiptUrl; }
    @NonNull public String getPaymentStatus() { return paymentStatus; }
    @Nullable public String getNotes() { return notes; }
    public long getCreatedAt() { return createdAt; }
}
