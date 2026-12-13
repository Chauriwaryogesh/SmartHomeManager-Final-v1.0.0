package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.ElectricityBill;

@Entity(tableName = "electricity_bills")
public class ElectricityBillEntity {
    @PrimaryKey @NonNull public String billId;
    @NonNull public String homeId;
    @NonNull public String meterId;
    @NonNull public String billNumber;
    public long billingPeriodStart;
    public long billingPeriodEnd;
    public double unitsConsumed;
    public long energyChargesPaise;
    public long fixedChargesPaise;
    public long taxesPaise;
    public long additionalChargesPaise;
    public long subsidyPaise;
    public long totalAmountPaise;
    public long dueDate;
    @NonNull public String paymentStatus;
    public long paymentDate;
    @Nullable public String billDocumentUrl;
    public boolean estimated;
    public long createdAt;

    public ElectricityBillEntity(
            @NonNull String billId, @NonNull String homeId, @NonNull String meterId,
            @NonNull String billNumber, long billingPeriodStart, long billingPeriodEnd,
            double unitsConsumed, long energyChargesPaise, long fixedChargesPaise, long taxesPaise,
            long additionalChargesPaise, long subsidyPaise, long totalAmountPaise, long dueDate,
            @NonNull String paymentStatus, long paymentDate, @Nullable String billDocumentUrl,
            boolean estimated, long createdAt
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

    public ElectricityBill toDomain() {
        return new ElectricityBill(billId, homeId, meterId, billNumber, billingPeriodStart, billingPeriodEnd,
                unitsConsumed, energyChargesPaise, fixedChargesPaise, taxesPaise, additionalChargesPaise,
                subsidyPaise, totalAmountPaise, dueDate, paymentStatus, paymentDate, billDocumentUrl,
                estimated, createdAt);
    }

    public static ElectricityBillEntity fromDomain(ElectricityBill b) {
        return new ElectricityBillEntity(b.getBillId(), b.getHomeId(), b.getMeterId(), b.getBillNumber(),
                b.getBillingPeriodStart(), b.getBillingPeriodEnd(), b.getUnitsConsumed(),
                b.getEnergyChargesPaise(), b.getFixedChargesPaise(), b.getTaxesPaise(),
                b.getAdditionalChargesPaise(), b.getSubsidyPaise(), b.getTotalAmountPaise(),
                b.getDueDate(), b.getPaymentStatus(), b.getPaymentDate(), b.getBillDocumentUrl(),
                b.isEstimated(), b.getCreatedAt());
    }
}
