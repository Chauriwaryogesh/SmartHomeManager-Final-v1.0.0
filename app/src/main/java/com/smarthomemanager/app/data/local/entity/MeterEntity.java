package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.ElectricityMeter;

@Entity(tableName = "meters")
public class MeterEntity {
    @PrimaryKey @NonNull public String meterId;
    @NonNull public String homeId;
    @NonNull public String provider;
    @NonNull public String consumerNumber;
    @NonNull public String meterNumber;
    @NonNull public String meterType;
    @NonNull public String connectionType;
    public double sanctionedLoadKw;
    @NonNull public String tariffCategory;
    @NonNull public String billingCycle;
    public long createdAt;

    public MeterEntity(
            @NonNull String meterId, @NonNull String homeId, @NonNull String provider,
            @NonNull String consumerNumber, @NonNull String meterNumber, @NonNull String meterType,
            @NonNull String connectionType, double sanctionedLoadKw, @NonNull String tariffCategory,
            @NonNull String billingCycle, long createdAt
    ) {
        this.meterId = meterId;
        this.homeId = homeId;
        this.provider = provider;
        this.consumerNumber = consumerNumber;
        this.meterNumber = meterNumber;
        this.meterType = meterType;
        this.connectionType = connectionType;
        this.sanctionedLoadKw = sanctionedLoadKw;
        this.tariffCategory = tariffCategory;
        this.billingCycle = billingCycle;
        this.createdAt = createdAt;
    }

    public ElectricityMeter toDomain() {
        return new ElectricityMeter(meterId, homeId, provider, consumerNumber, meterNumber, meterType,
                connectionType, sanctionedLoadKw, tariffCategory, billingCycle, createdAt);
    }

    public static MeterEntity fromDomain(ElectricityMeter m) {
        return new MeterEntity(m.getMeterId(), m.getHomeId(), m.getProvider(), m.getConsumerNumber(),
                m.getMeterNumber(), m.getMeterType(), m.getConnectionType(), m.getSanctionedLoadKw(),
                m.getTariffCategory(), m.getBillingCycle(), m.getCreatedAt());
    }
}
