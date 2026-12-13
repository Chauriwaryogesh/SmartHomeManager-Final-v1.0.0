package com.smarthomemanager.app.data.local;

import androidx.room.TypeConverter;

import com.smarthomemanager.app.domain.model.SyncStatus;

public class Converters {

    @TypeConverter
    public static String fromSyncStatus(SyncStatus status) {
        return status == null ? SyncStatus.SYNCED.name() : status.name();
    }

    @TypeConverter
    public static SyncStatus toSyncStatus(String value) {
        if (value == null) {
            return SyncStatus.SYNCED;
        }
        try {
            return SyncStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return SyncStatus.SYNCED;
        }
    }
}
