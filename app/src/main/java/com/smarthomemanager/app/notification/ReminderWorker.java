package com.smarthomemanager.app.notification;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.smarthomemanager.app.data.local.AppDatabase;
import com.smarthomemanager.app.data.local.entity.MaintenanceEntity;
import com.smarthomemanager.app.data.local.entity.NotificationEntity;
import com.smarthomemanager.app.data.local.entity.TaskEntity;

import java.util.List;

/**
 * Local offline-capable reminder worker that inserts idempotent overdue alerts
 * into the in-app Notification Center when offline.
 */
public class ReminderWorker extends Worker {

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return Result.success();
        long now = System.currentTimeMillis();
        long epochDay = now / (24L * 60L * 60L * 1000L);
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());

        List<TaskEntity> tasks = db.operationsDao().getActiveTasksSync();
        for (TaskEntity t : tasks) {
            if (t.dueDate > 0 && t.dueDate < now) {
                String id = "overdue_task_" + t.taskId + "_" + epochDay;
                db.operationsDao().upsertNotification(new NotificationEntity(
                        id, t.homeId, "Overdue Task: " + t.title,
                        "This household task is past its due date.",
                        "TASK_OVERDUE", t.taskId, user.getUid(), false, now, now
                ));
            }
        }

        List<MaintenanceEntity> maintenances = db.operationsDao().getActiveMaintenanceSync();
        for (MaintenanceEntity m : maintenances) {
            if (m.scheduledDate > 0 && m.scheduledDate < now) {
                String id = "overdue_maint_" + m.maintenanceId + "_" + epochDay;
                db.operationsDao().upsertNotification(new NotificationEntity(
                        id, m.homeId, "Maintenance Overdue: " + m.title,
                        "Scheduled preventive maintenance requires attention.",
                        "MAINTENANCE_OVERDUE", m.maintenanceId, user.getUid(), false, now, now
                ));
            }
        }
        return Result.success();
    }
}
