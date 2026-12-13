package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;

public class ElectricityMeter {

    @NonNull private final String meterId;
    @NonNull private final String homeId;
    @NonNull private final String provider;
    @NonNull private final String consumerNumber;
    @NonNull private final String meterNumber;
    @NonNull private final String meterType;
    @NonNull private final String connectionType; // SINGLE_PHASE or THREE_PHASE
    private final double sanctionedLoadKw;
    @NonNull private final String tariffCategory;
    @NonNull private final String billingCycle;
    private final long createdAt;

    public ElectricityMeter(
            @NonNull String meterId,
            @NonNull String homeId,
            @NonNull String provider,
            @NonNull String consumerNumber,
            @NonNull String meterNumber,
            @NonNull String meterType,
            @NonNull String connectionType,
            double sanctionedLoadKw,
            @NonNull String tariffCategory,
            @NonNull String billingCycle,
            long createdAt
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

    @NonNull public String getMeterId() { return meterId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getProvider() { return provider; }
    @NonNull public String getConsumerNumber() { return consumerNumber; }
    @NonNull public String getMeterNumber() { return meterNumber; }
    @NonNull public String getMeterType() { return meterType; }
    @NonNull public String getConnectionType() { return connectionType; }
    public double getSanctionedLoadKw() { return sanctionedLoadKw; }
    @NonNull public String getTariffCategory() { return tariffCategory; }
    @NonNull public String getBillingCycle() { return billingCycle; }
    public long getCreatedAt() { return createdAt; }
}
