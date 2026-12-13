package com.smarthomemanager.app.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smarthomemanager.app.data.local.entity.ApplianceEntity;
import com.smarthomemanager.app.data.local.entity.DocumentEntity;
import com.smarthomemanager.app.data.local.entity.ExpenseEntity;
import com.smarthomemanager.app.data.local.entity.MaintenanceEntity;
import com.smarthomemanager.app.data.local.entity.NotificationEntity;
import com.smarthomemanager.app.data.local.entity.RepairEntity;
import com.smarthomemanager.app.data.local.entity.TaskEntity;

import java.util.List;

@Dao
public interface OperationsDao {
    // Appliances
    @Query("SELECT * FROM appliances WHERE homeId = :homeId ORDER BY createdAt DESC")
    LiveData<List<ApplianceEntity>> observeAppliances(String homeId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertAppliance(ApplianceEntity a);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertAppliances(List<ApplianceEntity> list);

    // Maintenance
    @Query("SELECT * FROM maintenance_records WHERE homeId = :homeId ORDER BY scheduledDate ASC")
    LiveData<List<MaintenanceEntity>> observeMaintenance(String homeId);
    @Query("SELECT * FROM maintenance_records WHERE status != 'COMPLETED' AND status != 'CANCELLED'")
    List<MaintenanceEntity> getActiveMaintenanceSync();
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertMaintenance(MaintenanceEntity m);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertMaintenances(List<MaintenanceEntity> list);

    // Repairs
    @Query("SELECT * FROM repairs WHERE homeId = :homeId ORDER BY reportedDate DESC")
    LiveData<List<RepairEntity>> observeRepairs(String homeId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertRepair(RepairEntity r);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertRepairs(List<RepairEntity> list);

    // Tasks
    @Query("SELECT * FROM household_tasks WHERE homeId = :homeId ORDER BY dueDate ASC")
    LiveData<List<TaskEntity>> observeTasks(String homeId);
    @Query("SELECT * FROM household_tasks WHERE status != 'COMPLETED' AND status != 'CANCELLED'")
    List<TaskEntity> getActiveTasksSync();
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertTask(TaskEntity t);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertTasks(List<TaskEntity> list);

    // Expenses
    @Query("SELECT * FROM expenses WHERE homeId = :homeId ORDER BY paymentDate DESC")
    LiveData<List<ExpenseEntity>> observeExpenses(String homeId);
    @Query("SELECT * FROM expenses ORDER BY paymentDate DESC")
    LiveData<List<ExpenseEntity>> observeAllHomesExpenses();
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertExpense(ExpenseEntity e);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertExpenses(List<ExpenseEntity> list);

    // Documents
    @Query("SELECT * FROM documents WHERE homeId = :homeId ORDER BY uploadedAt DESC")
    LiveData<List<DocumentEntity>> observeDocuments(String homeId);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertDocument(DocumentEntity d);
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertDocuments(List<DocumentEntity> list);
    @Query("DELETE FROM documents WHERE documentId = :documentId") void deleteDocument(String documentId);

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC LIMIT 100")
    LiveData<List<NotificationEntity>> observeNotifications();
    @Insert(onConflict = OnConflictStrategy.REPLACE) void upsertNotification(NotificationEntity n);
    @Query("UPDATE notifications SET read = 1 WHERE notificationId = :notificationId") void markNotificationRead(String notificationId);

    @Query("DELETE FROM appliances") void clearAppliances();
    @Query("DELETE FROM maintenance_records") void clearMaintenance();
    @Query("DELETE FROM repairs") void clearRepairs();
    @Query("DELETE FROM household_tasks") void clearTasks();
    @Query("DELETE FROM expenses") void clearExpenses();
    @Query("DELETE FROM documents") void clearDocuments();
    @Query("DELETE FROM notifications") void clearNotifications();
}
