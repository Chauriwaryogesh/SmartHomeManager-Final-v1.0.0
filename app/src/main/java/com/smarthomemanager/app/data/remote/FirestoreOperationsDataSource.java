package com.smarthomemanager.app.data.remote;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;

import java.util.Map;

public class FirestoreOperationsDataSource {

    private final FirebaseFirestore firestore;

    public FirestoreOperationsDataSource(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public CollectionReference homeCollection(String homeId, String subcollection) {
        return firestore.collection(FirestoreHomeDataSource.COLLECTION_HOMES)
                .document(homeId)
                .collection(subcollection);
    }

    public Task<Void> upsertDoc(String homeId, String subcollection, String docId, Map<String, Object> data) {
        data.put("updatedAt", FieldValue.serverTimestamp());
        return homeCollection(homeId, subcollection)
                .document(docId)
                .set(data, SetOptions.merge());
    }

    public Task<Void> deleteDoc(String homeId, String subcollection, String docId) {
        return homeCollection(homeId, subcollection).document(docId).delete();
    }

    public Task<QuerySnapshot> fetchCollection(String homeId, String subcollection, int limit) {
        return homeCollection(homeId, subcollection).limit(limit).get();
    }

    public Task<Void> upsertMeterReading(String homeId, String meterId, String readingId, Map<String, Object> data) {
        data.put("createdAt", FieldValue.serverTimestamp());
        return homeCollection(homeId, "meters")
                .document(meterId)
                .collection("readings")
                .document(readingId)
                .set(data, SetOptions.merge());
    }

    public Task<Void> registerFcmToken(String uid, String tokenId, String token) {
        java.util.HashMap<String, Object> map = new java.util.HashMap<>();
        map.put("token", token);
        map.put("updatedAt", FieldValue.serverTimestamp());
        return firestore.collection(FirestoreUserDataSource.COLLECTION_USERS)
                .document(uid)
                .collection("deviceTokens")
                .document(tokenId)
                .set(map, SetOptions.merge());
    }
}
