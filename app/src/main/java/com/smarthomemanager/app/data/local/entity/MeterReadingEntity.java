package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.MeterReading;

@Entity(tableName = "meter_readings")
public class MeterReadingEntity {
    @PrimaryKey @NonNull public String readingId;
    @NonNull public String homeId;
    @NonNull public String meterId;
    public double previousReading;
    public double currentReading;
    public double unitsConsumed;
    public long readingDate;
    @Nullable public String readingImageUrl;
    @NonNull public String readingType;
    public boolean meterResetAuthorized;
    @Nullable public String notes;
    @NonNull public String createdBy;
    public long createdAt;

    public MeterReadingEntity(
            @NonNull String readingId, @NonNull String homeId, @NonNull String meterId,
            double previousReading, double currentReading, double unitsConsumed, long readingDate,
            @Nullable String readingImageUrl, @NonNull String readingType, boolean meterResetAuthorized,
            @Nullable String notes, @NonNull String createdBy, long createdAt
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

    public MeterReading toDomain() {
        return new MeterReading(readingId, homeId, meterId, previousReading, currentReading, unitsConsumed,
                readingDate, readingImageUrl, readingType, meterResetAuthorized, notes, createdBy, createdAt);
    }

    public static MeterReadingEntity fromDomain(MeterReading r) {
        return new MeterReadingEntity(r.getReadingId(), r.getHomeId(), r.getMeterId(), r.getPreviousReading(),
                r.getCurrentReading(), r.getUnitsConsumed(), r.getReadingDate(), r.getReadingImageUrl(),
                r.getReadingType(), r.isMeterResetAuthorized(), r.getNotes(), r.getCreatedBy(), r.getCreatedAt());
    }
}
