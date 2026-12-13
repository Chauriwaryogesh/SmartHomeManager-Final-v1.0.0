package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ElectricityBill {

    @NonNull private final String billId;
    @NonNull private final String homeId;
    @NonNull private final String meterId;
    @NonNull private final String billNumber;
    private final long billingPeriodStart;
    private final long billingPeriodEnd;
    private final double unitsConsumed;
    private final long energyChargesPaise;
    private final long fixedChargesPaise;
    private final long taxesPaise;
    private final long additionalChargesPaise;
    private final long subsidyPaise;
    private final long totalAmountPaise;
    private final long dueDate;
    @NonNull private final String paymentStatus; // UNPAID, PAID, OVERDUE
    private final long paymentDate;
    @Nullable private final String billDocumentUrl;
    private final boolean estimated;
    private final long createdAt;

    public ElectricityBill(
            @NonNull String billId,
            @NonNull String homeId,
            @NonNull String meterId,
            @NonNull String billNumber,
            long billingPeriodStart,
            long billingPeriodEnd,
            double unitsConsumed,
            long energyChargesPaise,
            long fixedChargesPaise,
            long taxesPaise,
            long additionalChargesPaise,
            long subsidyPaise,
            long totalAmountPaise,
            long dueDate,
            @NonNull String paymentStatus,
            long paymentDate,
            @Nullable String billDocumentUrl,
            boolean estimated,
            long createdAt
    ) {
        this.billId = billId;
        this.homeId = homeId;
        this.meterId = meterId;
        this.billNumber = billNumber;
        this.billingPeriodStart = billingPeriodStart;
        this.billingPeriodEnd = billingPeriodEnd;
        this.unitsConsumed = unitsConsumed;
        this.energyChargesPaise = energyChargesPaise;
        this.fixedChargesPaise = fixedChargesPaise;
        this.taxesPaise = taxesPaise;
        this.additionalChargesPaise = additionalChargesPaise;
        this.subsidyPaise = subsidyPaise;
        this.totalAmountPaise = totalAmountPaise;
        this.dueDate = dueDate;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
        this.billDocumentUrl = billDocumentUrl;
        this.estimated = estimated;
        this.createdAt = createdAt;
    }

    @NonNull public String getBillId() { return billId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getMeterId() { return meterId; }
    @NonNull public String getBillNumber() { return billNumber; }
    public long getBillingPeriodStart() { return billingPeriodStart; }
    public long getBillingPeriodEnd() { return billingPeriodEnd; }
    public double getUnitsConsumed() { return unitsConsumed; }
    public long getEnergyChargesPaise() { return energyChargesPaise; }
    public long getFixedChargesPaise() { return fixedChargesPaise; }
    public long getTaxesPaise() { return taxesPaise; }
    public long getAdditionalChargesPaise() { return additionalChargesPaise; }
    public long getSubsidyPaise() { return subsidyPaise; }
    public long getTotalAmountPaise() { return totalAmountPaise; }
    public long getDueDate() { return dueDate; }
    @NonNull public String getPaymentStatus() { return paymentStatus; }
    public long getPaymentDate() { return paymentDate; }
    @Nullable public String getBillDocumentUrl() { return billDocumentUrl; }
    public boolean isEstimated() { return estimated; }
    public long getCreatedAt() { return createdAt; }
}
