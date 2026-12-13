package com.smarthomemanager.app.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.SyncQueueDao;
import com.smarthomemanager.app.data.local.dao.UserDao;
import com.smarthomemanager.app.data.local.entity.SyncQueueEntity;
import com.smarthomemanager.app.data.local.entity.UserEntity;
import com.smarthomemanager.app.data.remote.FirebaseStorageDataSource;
import com.smarthomemanager.app.data.remote.FirestoreUserDataSource;
import com.smarthomemanager.app.domain.model.SyncStatus;
import com.smarthomemanager.app.domain.model.UserProfile;
import com.smarthomemanager.app.sync.SyncScheduler;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;

public class UserRepository {

    public static final String ENTITY_TYPE_USER_PROFILE = "USER_PROFILE";
    public static final String OP_UPDATE = "UPDATE";

    private final Context appContext;
    private final FirestoreUserDataSource remoteDataSource;
    private final FirebaseStorageDataSource storageDataSource;
    private final UserDao userDao;
    private final SyncQueueDao syncQueueDao;
    private final ExecutorService ioExecutor;

    public UserRepository(
            Context appContext,
            FirestoreUserDataSource remoteDataSource,
            FirebaseStorageDataSource storageDataSource,
            UserDao userDao,
            SyncQueueDao syncQueueDao,
            ExecutorService ioExecutor
    ) {
        this.appContext = appContext.getApplicationContext();
        this.remoteDataSource = remoteDataSource;
        this.storageDataSource = storageDataSource;
        this.userDao = userDao;
        this.syncQueueDao = syncQueueDao;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<UserProfile> observeUserProfile(String uid) {
        return Transformations.map(userDao.observeUser(uid), entity ->
                entity == null ? null : entity.toDomain()
        );
    }

    public void createOrSyncUserProfile(UserProfile profile, RepositoryCallback<UserProfile> callback) {
        ioExecutor.execute(() -> userDao.upsert(UserEntity.fromDomain(profile)));

        remoteDataSource.createUserDocument(profile)
                .addOnSuccessListener(unused -> {
                    UserProfile synced = new UserProfile(
                            profile.getUid(), profile.getName(), profile.getEmail(),
                            profile.getPhone(), profile.getPhotoUrl(), profile.getAccountStatus(),
                            profile.isEmailVerified(), profile.isTermsAccepted(),
                            profile.getCreatedAt(), System.currentTimeMillis(), SyncStatus.SYNCED
                    );
                    ioExecutor.execute(() -> userDao.upsert(UserEntity.fromDomain(synced)));
                    callback.onResult(Resource.success(synced));
                })
                .addOnFailureListener(e -> {
                    enqueueProfileUpdate(profile);
                    callback.onResult(Resource.error(
                            "Saved locally. Will sync when online: " + safeMessage(e), profile));
                });
    }

    public void fetchAndCacheUserProfile(
            String uid,
            boolean emailVerified,
            RepositoryCallback<UserProfile> callback
    ) {
        remoteDataSource.getUserDocument(uid)
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        UserProfile profile = mapSnapshot(snapshot, emailVerified);
                        ioExecutor.execute(() -> userDao.upsert(UserEntity.fromDomain(profile)));
                        callback.onResult(Resource.success(profile));
                    } else {
                        callback.onResult(Resource.success(null));
                    }
                })
                .addOnFailureListener(e -> ioExecutor.execute(() -> {
                    UserEntity cached = userDao.getUserSync(uid);
                    if (cached != null) {
                        callback.onResult(Resource.success(cached.toDomain()));
                    } else {
                        callback.onResult(Resource.error(
                                "Unable to load profile: " + safeMessage(e), null));
                    }
                }));
    }

    public void updateProfile(
            String uid,
            String name,
            String phone,
            Uri newPhotoUri,
            RepositoryCallback<UserProfile> callback
    ) {
        if (newPhotoUri != null) {
            storageDataSource.uploadProfilePhoto(uid, newPhotoUri)
                    .addOnSuccessListener(downloadUri ->
                            performProfileUpdate(uid, name, phone, downloadUri.toString(), callback))
                    .addOnFailureListener(e -> callback.onResult(
                            Resource.error("Photo upload failed: " + safeMessage(e), null)));
        } else {
            performProfileUpdate(uid, name, phone, null, callback);
        }
    }

    private void performProfileUpdate(
            String uid,
            String name,
            String phone,
            String photoUrl,
            RepositoryCallback<UserProfile> callback
    ) {
        ioExecutor.execute(() -> {
            UserEntity existing = userDao.getUserSync(uid);
            long now = System.currentTimeMillis();
            String resolvedPhoto = photoUrl != null ? photoUrl
                    : (existing != null ? existing.photoUrl : "");
            String email = existing != null ? existing.email : "";
            boolean verified = existing != null && existing.emailVerified;
            boolean terms = existing != null && existing.termsAccepted;
            long createdAt = existing != null ? existing.createdAt : now;

            UserProfile pendingProfile = new UserProfile(
                    uid, name, email, phone, resolvedPhoto, "ACTIVE",
                    verified, terms, createdAt, now, SyncStatus.PENDING_SYNC
            );
            userDao.upsert(UserEntity.fromDomain(pendingProfile));

            remoteDataSource.updateUserProfile(uid, name, phone, resolvedPhoto)
                    .addOnSuccessListener(unused -> {
                        UserProfile synced = new UserProfile(
                                uid, name, email, phone, resolvedPhoto, "ACTIVE",
                                verified, terms, createdAt, System.currentTimeMillis(),
                                SyncStatus.SYNCED
                        );
                        ioExecutor.execute(() -> userDao.upsert(UserEntity.fromDomain(synced)));
                        callback.onResult(Resource.success(synced));
                    })
                    .addOnFailureListener(e -> {
                        enqueueProfileUpdate(pendingProfile);
                        callback.onResult(Resource.success(pendingProfile));
                    });
        });
    }

    public void deleteUserProfile(String uid, RepositoryCallback<Void> callback) {
        remoteDataSource.deleteUserDocument(uid)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> userDao.deleteByUid(uid));
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to remove profile data: " + safeMessage(e), null)));
    }

    private void enqueueProfileUpdate(UserProfile profile) {
        ioExecutor.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("uid", profile.getUid());
                json.put("name", profile.getName());
                json.put("phone", profile.getPhone() == null ? "" : profile.getPhone());
                json.put("photoUrl", profile.getPhotoUrl() == null ? "" : profile.getPhotoUrl());

                long now = System.currentTimeMillis();
                // Deterministic operation ID prevents duplicate queue rows for same entity
                String opId = ENTITY_TYPE_USER_PROFILE + "_" + profile.getUid();
                SyncQueueEntity item = new SyncQueueEntity(
                        opId,
                        ENTITY_TYPE_USER_PROFILE,
                        profile.getUid(),
                        OP_UPDATE,
                        json.toString(),
                        SyncStatus.PENDING_SYNC,
                        0,
                        null,
                        now,
                        now
                );
                syncQueueDao.enqueue(item);
                SyncScheduler.enqueueImmediateSync(appContext);
            } catch (JSONException ignored) {
                // Serialization of known primitive fields cannot fail
            }
        });
    }

    private UserProfile mapSnapshot(DocumentSnapshot doc, boolean emailVerified) {
        String uid = doc.getString("uid");
        if (uid == null) uid = doc.getId();
        String name = doc.getString("name");
        if (name == null) name = "";
        String email = doc.getString("email");
        if (email == null) email = "";
        String phone = doc.getString("phone");
        String photoUrl = doc.getString("photoUrl");
        String status = doc.getString("accountStatus");
        if (status == null) status = "ACTIVE";
        Boolean terms = doc.getBoolean("termsAccepted");
        Timestamp createdTs = doc.getTimestamp("createdAt");
        Timestamp updatedTs = doc.getTimestamp("updatedAt");
        long now = System.currentTimeMillis();

        return new UserProfile(
                uid,
                name,
                email,
                phone,
                photoUrl,
                status,
                emailVerified,
                Boolean.TRUE.equals(terms),
                createdTs != null ? createdTs.toDate().getTime() : now,
                updatedTs != null ? updatedTs.toDate().getTime() : now,
                SyncStatus.SYNCED
        );
    }

    private String safeMessage(Exception e) {
        return e != null && e.getLocalizedMessage() != null
                ? e.getLocalizedMessage()
                : "Unexpected error.";
    }
}
