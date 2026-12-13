package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.ElectricityBillEntity;
import com.smarthomemanager.app.data.local.entity.MeterEntity;
import com.smarthomemanager.app.data.local.entity.MeterReadingEntity;

import java.util.List;

@Dao
public interface ElectricityDao {
    @Query("SELECT * FROM meters WHERE homeId = :homeId ORDER BY createdAt DESC")
    LiveData<List<MeterEntity>> observeMeters(String homeId);

    @Query("SELECT * FROM meter_readings WHERE homeId = :homeId ORDER BY readingDate DESC")
    LiveData<List<MeterReadingEntity>> observeReadings(String homeId);

    @Query("SELECT * FROM electricity_bills WHERE homeId = :homeId ORDER BY billingPeriodEnd DESC")
    LiveData<List<ElectricityBillEntity>> observeBills(String homeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertMeter(MeterEntity meter);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertMeters(List<MeterEntity> meters);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertReading(MeterReadingEntity reading);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertReadings(List<MeterReadingEntity> readings);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertBill(ElectricityBillEntity bill);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertBills(List<ElectricityBillEntity> bills);

    @Query("DELETE FROM meters")
    void clearMeters();

    @Query("DELETE FROM meter_readings")
    void clearReadings();

    @Query("DELETE FROM electricity_bills")
    void clearBills();
}
