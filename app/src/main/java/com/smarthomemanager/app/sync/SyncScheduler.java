package com.smarthomemanager.app.sync;

import android.content.Context;

import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.smarthomemanager.app.notification.ReminderWorker;

import java.util.concurrent.TimeUnit;

public final class SyncScheduler {

    private static final String PERIODIC_SYNC_WORK = "smart_home_periodic_sync";
    private static final String IMMEDIATE_SYNC_WORK = "smart_home_immediate_sync";
    private static final String PERIODIC_REMINDER_WORK = "smart_home_periodic_reminders";

    private SyncScheduler() {
    }

    public static void schedulePeriodicSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest syncReq = new PeriodicWorkRequest.Builder(
                SyncWorker.class, 30, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build();

        WorkManager wm = WorkManager.getInstance(context.getApplicationContext());
        wm.enqueueUniquePeriodicWork(PERIODIC_SYNC_WORK, ExistingPeriodicWorkPolicy.KEEP, syncReq);

        PeriodicWorkRequest reminderReq = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, 6, TimeUnit.HOURS)
                .build();
        wm.enqueueUniquePeriodicWork(PERIODIC_REMINDER_WORK, ExistingPeriodicWorkPolicy.KEEP, reminderReq);
    }

    public static void enqueueImmediateSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SyncWorker.class)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniqueWork(IMMEDIATE_SYNC_WORK, ExistingWorkPolicy.REPLACE, request);
    }
}
