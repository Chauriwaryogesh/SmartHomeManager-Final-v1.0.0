package com.smarthomemanager.app.sync;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smarthomemanager.app.data.local.AppDatabase;
import com.smarthomemanager.app.data.local.dao.SyncQueueDao;
import com.smarthomemanager.app.data.local.entity.SyncQueueEntity;
import com.smarthomemanager.app.data.remote.FirestoreUserDataSource;
import com.smarthomemanager.app.data.repository.UserRepository;
import com.smarthomemanager.app.domain.model.SyncStatus;

import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class SyncWorker extends Worker {

    private static final int MAX_RETRIES = 5;

    public SyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        AppDatabase db = AppDatabase.getInstance(getApplicationContext());
        SyncQueueDao queueDao = db.syncQueueDao();
        FirestoreUserDataSource userDataSource = new FirestoreUserDataSource(FirebaseFirestore.getInstance());

        List<SyncQueueEntity> pending = queueDao.getPendingOperations();
        boolean needsRetry = false;

        for (SyncQueueEntity item : pending) {
            try {
                if (UserRepository.ENTITY_TYPE_USER_PROFILE.equals(item.entityType)) {
                    JSONObject payload = new JSONObject(item.payloadJson);
                    String uid = payload.getString("uid");
                    String name = payload.optString("name", "");
                    String phone = payload.optString("phone", "");
                    String photoUrl = payload.optString("photoUrl", "");

                    Tasks.await(
                            userDataSource.updateUserProfile(uid, name, phone, photoUrl),
                            15,
                            TimeUnit.SECONDS
                    );
                    queueDao.deleteById(item.operationId);
                }
            } catch (Exception e) {
                int nextRetry = item.retryCount + 1;
                SyncStatus newStatus = nextRetry >= MAX_RETRIES
                        ? SyncStatus.SYNC_FAILED
                        : SyncStatus.PENDING_SYNC;
                queueDao.updateStatus(
                        item.operationId,
                        newStatus,
                        nextRetry,
                        e.getMessage(),
                        System.currentTimeMillis()
                );
                if (newStatus == SyncStatus.PENDING_SYNC) {
                    needsRetry = true;
                }
            }
        }

        return needsRetry ? Result.retry() : Result.success();
    }
}
