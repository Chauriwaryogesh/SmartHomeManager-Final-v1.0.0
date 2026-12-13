package com.smarthomemanager.app.data.repository;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.OperationsDao;
import com.smarthomemanager.app.data.local.entity.ApplianceEntity;
import com.smarthomemanager.app.data.local.entity.DocumentEntity;
import com.smarthomemanager.app.data.local.entity.ExpenseEntity;
import com.smarthomemanager.app.data.local.entity.MaintenanceEntity;
import com.smarthomemanager.app.data.local.entity.NotificationEntity;
import com.smarthomemanager.app.data.local.entity.RepairEntity;
import com.smarthomemanager.app.data.local.entity.TaskEntity;
import com.smarthomemanager.app.data.remote.FirebaseStorageDataSource;
import com.smarthomemanager.app.data.remote.FirestoreOperationsDataSource;
import com.smarthomemanager.app.domain.calculator.RecurrenceEngine;
import com.smarthomemanager.app.domain.model.AppNotification;
import com.smarthomemanager.app.domain.model.Appliance;
import com.smarthomemanager.app.domain.model.HomeDocument;
import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.HouseholdTask;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;
import com.smarthomemanager.app.domain.model.RepairRecord;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

public class OperationsRepository {

    private final FirestoreOperationsDataSource remote;
    private final FirebaseStorageDataSource storage;
    private final OperationsDao dao;
    private final ExecutorService ioExecutor;

    public OperationsRepository(
            FirestoreOperationsDataSource remote,
            FirebaseStorageDataSource storage,
            OperationsDao dao,
            ExecutorService ioExecutor
    ) {
        this.remote = remote;
        this.storage = storage;
        this.dao = dao;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Appliance>> observeAppliances(String homeId) {
        return Transformations.map(dao.observeAppliances(homeId), list -> {
            List<Appliance> res = new ArrayList<>();
            if (list != null) for (ApplianceEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<MaintenanceRecord>> observeMaintenance(String homeId) {
        return Transformations.map(dao.observeMaintenance(homeId), list -> {
            List<MaintenanceRecord> res = new ArrayList<>();
            if (list != null) for (MaintenanceEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<RepairRecord>> observeRepairs(String homeId) {
        return Transformations.map(dao.observeRepairs(homeId), list -> {
            List<RepairRecord> res = new ArrayList<>();
            if (list != null) for (RepairEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<HouseholdTask>> observeTasks(String homeId) {
        return Transformations.map(dao.observeTasks(homeId), list -> {
            List<HouseholdTask> res = new ArrayList<>();
            if (list != null) for (TaskEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<HomeExpense>> observeExpenses(String homeId) {
        return Transformations.map(dao.observeExpenses(homeId), list -> {
            List<HomeExpense> res = new ArrayList<>();
            if (list != null) for (ExpenseEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<HomeExpense>> observeAllHomesExpenses() {
        return Transformations.map(dao.observeAllHomesExpenses(), list -> {
            List<HomeExpense> res = new ArrayList<>();
            if (list != null) for (ExpenseEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<HomeDocument>> observeDocuments(String homeId) {
        return Transformations.map(dao.observeDocuments(homeId), list -> {
            List<HomeDocument> res = new ArrayList<>();
            if (list != null) for (DocumentEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public LiveData<List<AppNotification>> observeNotifications() {
        return Transformations.map(dao.observeNotifications(), list -> {
            List<AppNotification> res = new ArrayList<>();
            if (list != null) for (NotificationEntity e : list) res.add(e.toDomain());
            return res;
        });
    }

    public void saveAppliance(Appliance a, RepositoryCallback<Appliance> callback) {
        ioExecutor.execute(() -> dao.upsertAppliance(ApplianceEntity.fromDomain(a)));
        Map<String, Object> data = new HashMap<>();
        data.put("name", a.getName());
        data.put("applianceType", a.getApplianceType());
        data.put("brand", a.getBrand());
        data.put("model", a.getModel());
        data.put("warrantyEnd", a.getWarrantyEnd());
        data.put("nextServiceDate", a.getNextServiceDate());
        data.put("status", a.getStatus());
        remote.upsertDoc(a.getHomeId(), "appliances", a.getApplianceId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(a)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(a)));
    }

    public void saveMaintenance(MaintenanceRecord m, RepositoryCallback<MaintenanceRecord> callback) {
        ioExecutor.execute(() -> dao.upsertMaintenance(MaintenanceEntity.fromDomain(m)));
        Map<String, Object> data = new HashMap<>();
        data.put("title", m.getTitle());
        data.put("category", m.getCategory());
        data.put("scheduledDate", m.getScheduledDate());
        data.put("frequency", m.getFrequency().name());
        data.put("estimatedCostPaise", m.getEstimatedCostPaise());
        data.put("actualCostPaise", m.getActualCostPaise());
        data.put("status", m.getStatus());
        remote.upsertDoc(m.getHomeId(), "maintenance", m.getMaintenanceId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(m)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(m)));
    }

    public void completeMaintenance(MaintenanceRecord m, long actualCostPaise, RepositoryCallback<Void> callback) {
        long now = System.currentTimeMillis();
        MaintenanceRecord completed = new MaintenanceRecord(
                m.getMaintenanceId(), m.getHomeId(), m.getAssetId(), m.getApplianceId(),
                m.getTitle(), m.getCategory(), m.getDescription(), m.getScheduledDate(), now,
                m.getFrequency(), m.getAssignedTo(), m.getServiceProvider(), m.getEstimatedCostPaise(),
                actualCostPaise, "COMPLETED", m.getReceiptUrl(), m.getNotes(), m.getCreatedAt()
        );
        saveMaintenance(completed, r -> {
            if (m.getFrequency() != RecurrenceFrequency.NONE) {
                long nextDate = RecurrenceEngine.computeNextOccurrence(m.getScheduledDate(), m.getFrequency());
                if (nextDate > 0) {
                    MaintenanceRecord next = new MaintenanceRecord(
                            RecurrenceEngine.deterministicOccurrenceId(m.getMaintenanceId(), nextDate),
                            m.getHomeId(), m.getAssetId(), m.getApplianceId(), m.getTitle(),
                            m.getCategory(), m.getDescription(), nextDate, 0L, m.getFrequency(),
                            m.getAssignedTo(), m.getServiceProvider(), m.getEstimatedCostPaise(),
                            0L, "UPCOMING", null, m.getNotes(), now
                    );
                    saveMaintenance(next, nr -> {});
                }
            }
            if (actualCostPaise > 0) {
                HomeExpense linked = new HomeExpense(
                        "exp_maint_" + m.getMaintenanceId(), m.getHomeId(), "Maintenance",
                        m.getTitle(), actualCostPaise, now, "UPI/Cash", m.getServiceProvider(),
                        m.getAssetId(), null, m.getMaintenanceId(), m.getReceiptUrl(), "PAID",
                        "Linked to maintenance", now
                );
                saveExpense(linked, er -> {});
            }
            callback.onResult(Resource.success(null));
        });
    }

    public void saveRepair(RepairRecord r, RepositoryCallback<RepairRecord> callback) {
        ioExecutor.execute(() -> dao.upsertRepair(RepairEntity.fromDomain(r)));
        Map<String, Object> data = new HashMap<>();
        data.put("problemTitle", r.getProblemTitle());
        data.put("category", r.getCategory());
        data.put("technicianName", r.getTechnicianName() == null ? "" : r.getTechnicianName());
        data.put("totalCostPaise", r.getTotalCostPaise());
        data.put("status", r.getStatus());
        data.put("reportedBy", r.getReportedBy());
        remote.upsertDoc(r.getHomeId(), "repairs", r.getRepairId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(r)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(r)));
    }

    public void saveTask(HouseholdTask t, RepositoryCallback<HouseholdTask> callback) {
        ioExecutor.execute(() -> dao.upsertTask(TaskEntity.fromDomain(t)));
        Map<String, Object> data = new HashMap<>();
        data.put("seriesId", t.getSeriesId());
        data.put("title", t.getTitle());
        data.put("category", t.getCategory());
        data.put("priority", t.getPriority());
        data.put("assignedTo", t.getAssignedTo() == null ? "" : t.getAssignedTo());
        data.put("dueDate", t.getDueDate());
        data.put("recurrence", t.getRecurrence().name());
        data.put("status", t.getStatus());
        data.put("createdBy", t.getCreatedBy());
        remote.upsertDoc(t.getHomeId(), "tasks", t.getTaskId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(t)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(t)));
    }

    public void completeTask(HouseholdTask t, String notes, RepositoryCallback<Void> callback) {
        long now = System.currentTimeMillis();
        HouseholdTask completed = new HouseholdTask(
                t.getTaskId(), t.getSeriesId(), t.getHomeId(), t.getTitle(), t.getDescription(),
                t.getCategory(), t.getPriority(), t.getAssignedTo(), t.getStartDate(), t.getDueDate(),
                t.getDueTime(), t.getRecurrence(), "COMPLETED", now, notes, t.getCreatedBy(), t.getCreatedAt()
        );
        saveTask(completed, r -> {
            if (t.getRecurrence() != RecurrenceFrequency.NONE) {
                long nextDue = RecurrenceEngine.computeNextOccurrence(t.getDueDate(), t.getRecurrence());
                if (nextDue > 0) {
                    String nextId = RecurrenceEngine.deterministicOccurrenceId(t.getSeriesId(), nextDue);
                    HouseholdTask nextTask = new HouseholdTask(
                            nextId, t.getSeriesId(), t.getHomeId(), t.getTitle(), t.getDescription(),
                            t.getCategory(), t.getPriority(), t.getAssignedTo(), now, nextDue,
                            t.getDueTime(), t.getRecurrence(), "PENDING", 0L, null, t.getCreatedBy(), now
                    );
                    saveTask(nextTask, nr -> {});
                }
            }
            callback.onResult(Resource.success(null));
        });
    }

    public void saveExpense(HomeExpense e, RepositoryCallback<HomeExpense> callback) {
        ioExecutor.execute(() -> dao.upsertExpense(ExpenseEntity.fromDomain(e)));
        Map<String, Object> data = new HashMap<>();
        data.put("category", e.getCategory());
        data.put("description", e.getDescription());
        data.put("amountPaise", e.getAmountPaise());
        data.put("paymentDate", e.getPaymentDate());
        data.put("paymentMethod", e.getPaymentMethod());
        data.put("paymentStatus", e.getPaymentStatus());
        remote.upsertDoc(e.getHomeId(), "expenses", e.getExpenseId(), data)
                .addOnSuccessListener(u -> callback.onResult(Resource.success(e)))
                .addOnFailureListener(err -> callback.onResult(Resource.success(e)));
    }

    public void uploadDocument(
            String homeId,
            String category,
            String fileName,
            String mimeType,
            Uri fileUri,
            String uploadedBy,
            RepositoryCallback<HomeDocument> callback
    ) {
        if (!HomeDocument.isAllowedMimeType(mimeType)) {
            callback.onResult(Resource.error("Only PDF, JPEG, PNG, and WebP files are allowed.", null));
            return;
        }
        String docId = UUID.randomUUID().toString();
        String storageFileName = docId + "_" + fileName.replaceAll("[^A-Za-z0-9._-]", "_");
        String storagePath = "homes/" + homeId + "/" + category + "/" + storageFileName;

        storage.uploadHomeFile(homeId, category, storageFileName, fileUri, mimeType)
                .addOnSuccessListener(downloadUri -> {
                    HomeDocument doc = new HomeDocument(
                            docId, homeId, fileName, mimeType, storagePath, downloadUri.toString(),
                            category, null, null, uploadedBy, System.currentTimeMillis()
                    );
                    ioExecutor.execute(() -> dao.upsertDocument(DocumentEntity.fromDomain(doc)));
                    Map<String, Object> meta = new HashMap<>();
                    meta.put("fileName", doc.getFileName());
                    meta.put("fileType", doc.getFileType());
                    meta.put("storagePath", doc.getStoragePath());
                    meta.put("downloadUrl", doc.getDownloadUrl());
                    meta.put("category", doc.getCategory());
                    meta.put("uploadedBy", doc.getUploadedBy());
                    remote.upsertDoc(homeId, "documents", docId, meta);
                    callback.onResult(Resource.success(doc));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Document upload failed.", null)));
    }

    public void deleteDocument(HomeDocument doc, RepositoryCallback<Void> callback) {
        ioExecutor.execute(() -> dao.deleteDocument(doc.getDocumentId()));
        remote.deleteDoc(doc.getHomeId(), "documents", doc.getDocumentId());
        storage.deleteByPath(doc.getStoragePath())
                .addOnSuccessListener(u -> callback.onResult(Resource.success(null)))
                .addOnFailureListener(e -> callback.onResult(Resource.success(null)));
    }

    public void markNotificationRead(String notificationId) {
        ioExecutor.execute(() -> dao.markNotificationRead(notificationId));
    }
}
