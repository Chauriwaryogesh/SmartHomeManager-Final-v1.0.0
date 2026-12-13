package com.smarthomemanager.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.ElectricityDao;
import com.smarthomemanager.app.data.local.entity.ElectricityBillEntity;
import com.smarthomemanager.app.data.local.entity.MeterEntity;
import com.smarthomemanager.app.data.local.entity.MeterReadingEntity;
import com.smarthomemanager.app.data.remote.FirestoreOperationsDataSource;
import com.smarthomemanager.app.domain.calculator.ElectricityCalculator;
import com.smarthomemanager.app.domain.model.ElectricityBill;
import com.smarthomemanager.app.domain.model.ElectricityMeter;
import com.smarthomemanager.app.domain.model.MeterReading;
import com.smarthomemanager.app.domain.validation.ValidationResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

public class ElectricityRepository {

    private final FirestoreOperationsDataSource remote;
    private final ElectricityDao dao;
    private final ExecutorService ioExecutor;

    public ElectricityRepository(
            FirestoreOperationsDataSource remote,
            ElectricityDao dao,
            ExecutorService ioExecutor
    ) {
        this.remote = remote;
        this.dao = dao;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<ElectricityMeter>> observeMeters(String homeId) {
        return Transformations.map(dao.observeMeters(homeId), list -> {
            List<ElectricityMeter> res = new ArrayList<>();
            if (list != null) for (MeterEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<MeterReading>> observeReadings(String homeId) {
        return Transformations.map(dao.observeReadings(homeId), list -> {
            List<MeterReading> res = new ArrayList<>();
            if (list != null) for (MeterReadingEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<ElectricityBill>> observeBills(String homeId) {
        return Transformations.map(dao.observeBills(homeId), list -> {
            List<ElectricityBill> res = new ArrayList<>();
            if (list != null) for (ElectricityBillEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public void saveMeter(ElectricityMeter meter, RepositoryCallback<ElectricityMeter> callback) {
        ioExecutor.execute(() -> dao.upsertMeter(MeterEntity.fromDomain(meter)));
        Map<String, Object> data = new HashMap<>();
        data.put("meterId", meter.getMeterId());
        data.put("provider", meter.getProvider());
        data.put("consumerNumber", meter.getConsumerNumber());
        data.put("meterNumber", meter.getMeterNumber());
        data.put("connectionType", meter.getConnectionType());
        data.put("sanctionedLoadKw", meter.getSanctionedLoadKw());
        data.put("billingCycle", meter.getBillingCycle());
        remote.upsertDoc(meter.getHomeId(), "meters", meter.getMeterId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(meter)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(meter)));
    }

    public void saveReading(MeterReading reading, RepositoryCallback<MeterReading> callback) {
        ValidationResult v = ElectricityCalculator.validateMeterReading(
                reading.getPreviousReading(), reading.getCurrentReading(), reading.isMeterResetAuthorized());
        if (!v.isValid()) {
            callback.onResult(Resource.error(v.getErrorMessage(), null));
            return;
        }
        ioExecutor.execute(() -> dao.upsertReading(MeterReadingEntity.fromDomain(reading)));
        Map<String, Object> data = new HashMap<>();
        data.put("previousReading", reading.getPreviousReading());
        data.put("currentReading", reading.getCurrentReading());
        data.put("unitsConsumed", reading.getUnitsConsumed());
        data.put("readingDate", reading.getReadingDate());
        data.put("readingType", reading.getReadingType());
        data.put("createdBy", reading.getCreatedBy());
        remote.upsertMeterReading(reading.getHomeId(), reading.getMeterId(), reading.getReadingId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(reading)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(reading)));
    }

    public void saveBill(ElectricityBill bill, RepositoryCallback<ElectricityBill> callback) {
        ioExecutor.execute(() -> dao.upsertBill(ElectricityBillEntity.fromDomain(bill)));
        Map<String, Object> data = new HashMap<>();
        data.put("billNumber", bill.getBillNumber());
        data.put("meterId", bill.getMeterId());
        data.put("unitsConsumed", bill.getUnitsConsumed());
        data.put("totalAmountPaise", bill.getTotalAmountPaise());
        data.put("dueDate", bill.getDueDate());
        data.put("paymentStatus", bill.getPaymentStatus());
        data.put("estimated", bill.isEstimated());
        remote.upsertDoc(bill.getHomeId(), "electricityBills", bill.getBillId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(bill)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(bill)));
    }
}
