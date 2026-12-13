package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MeterReading {

    @NonNull private final String readingId;
    @NonNull private final String homeId;
    @NonNull private final String meterId;
    private final double previousReading;
    private final double currentReading;
    private final double unitsConsumed;
    private final long readingDate;
    @Nullable private final String readingImageUrl;
    @NonNull private final String readingType; // MANUAL or IMPORTED
    private final boolean meterResetAuthorized;
    @Nullable private final String notes;
    @NonNull private final String createdBy;
    private final long createdAt;

    public MeterReading(
            @NonNull String readingId,
            @NonNull String homeId,
            @NonNull String meterId,
            double previousReading,
            double currentReading,
            double unitsConsumed,
            long readingDate,
            @Nullable String readingImageUrl,
            @NonNull String readingType,
            boolean meterResetAuthorized,
            @Nullable String notes,
            @NonNull String createdBy,
            long createdAt
    ) {
        this.readingId = readingId;
        this.homeId = homeId;
        this.meterId = meterId;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.unitsConsumed = unitsConsumed;
        this.readingDate = readingDate;
        this.readingImageUrl = readingImageUrl;
        this.readingType = readingType;
        this.meterResetAuthorized = meterResetAuthorized;
        this.notes = notes;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    @NonNull public String getReadingId() { return readingId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getMeterId() { return meterId; }
    public double getPreviousReading() { return previousReading; }
    public double getCurrentReading() { return currentReading; }
    public double getUnitsConsumed() { return unitsConsumed; }
    public long getReadingDate() { return readingDate; }
    @Nullable public String getReadingImageUrl() { return readingImageUrl; }
    @NonNull public String getReadingType() { return readingType; }
    public boolean isMeterResetAuthorized() { return meterResetAuthorized; }
    @Nullable public String getNotes() { return notes; }
    @NonNull public String getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }
}
