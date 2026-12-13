package com.smarthomemanager.app.data.remote;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.smarthomemanager.app.domain.model.UserProfile;

import java.util.HashMap;
import java.util.Map;

public class FirestoreUserDataSource {

    public static final String COLLECTION_USERS = "users";

    private final FirebaseFirestore firestore;

    public FirestoreUserDataSource(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public Task<DocumentSnapshot> getUserDocument(String uid) {
        return firestore.collection(COLLECTION_USERS).document(uid).get();
    }

    public Task<Void> createUserDocument(UserProfile profile) {
        Map<String, Object> data = new HashMap<>();
        data.put("uid", profile.getUid());
        data.put("name", profile.getName());
        data.put("email", profile.getEmail());
        data.put("phone", profile.getPhone() == null ? "" : profile.getPhone());
        data.put("photoUrl", profile.getPhotoUrl() == null ? "" : profile.getPhotoUrl());
        data.put("accountStatus", profile.getAccountStatus());
        data.put("termsAccepted", profile.isTermsAccepted());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_USERS)
                .document(profile.getUid())
                .set(data, SetOptions.merge());
    }

    public Task<Void> updateUserProfile(String uid, String name, String phone, String photoUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("phone", phone == null ? "" : phone);
        if (photoUrl != null) {
            updates.put("photoUrl", photoUrl);
        }
        updates.put("updatedAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update(updates);
    }

    public Task<Void> deleteUserDocument(String uid) {
        return firestore.collection(COLLECTION_USERS).document(uid).delete();
    }
}
