package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.HomeExpense;

@Entity(tableName = "expenses")
public class ExpenseEntity {
    @PrimaryKey @NonNull public String expenseId;
    @NonNull public String homeId;
    @NonNull public String category;
    @NonNull public String description;
    public long amountPaise;
    public long paymentDate;
    @NonNull public String paymentMethod;
    @Nullable public String vendor;
    @Nullable public String assetId;
    @Nullable public String repairId;
    @Nullable public String maintenanceId;
    @Nullable public String receiptUrl;
    @NonNull public String paymentStatus;
    @Nullable public String notes;
    public long createdAt;

    public ExpenseEntity(
            @NonNull String expenseId, @NonNull String homeId, @NonNull String category,
            @NonNull String description, long amountPaise, long paymentDate, @NonNull String paymentMethod,
            @Nullable String vendor, @Nullable String assetId, @Nullable String repairId,
            @Nullable String maintenanceId, @Nullable String receiptUrl, @NonNull String paymentStatus,
            @Nullable String notes, long createdAt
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

    public HomeExpense toDomain() {
        return new HomeExpense(expenseId, homeId, category, description, amountPaise, paymentDate,
                paymentMethod, vendor, assetId, repairId, maintenanceId, receiptUrl, paymentStatus,
                notes, createdAt);
    }

    public static ExpenseEntity fromDomain(HomeExpense e) {
        return new ExpenseEntity(e.getExpenseId(), e.getHomeId(), e.getCategory(), e.getDescription(),
                e.getAmountPaise(), e.getPaymentDate(), e.getPaymentMethod(), e.getVendor(),
                e.getAssetId(), e.getRepairId(), e.getMaintenanceId(), e.getReceiptUrl(),
                e.getPaymentStatus(), e.getNotes(), e.getCreatedAt());
    }
}
