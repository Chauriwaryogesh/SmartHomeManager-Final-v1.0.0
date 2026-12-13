package com.smarthomemanager.app.data.remote;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.smarthomemanager.app.domain.model.ActivityLog;
import com.smarthomemanager.app.domain.model.Floor;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;
import com.smarthomemanager.app.domain.model.RoomItem;

import java.util.HashMap;
import java.util.Map;

public class FirestoreHomeDataSource {

    public static final String COLLECTION_HOMES = "homes";
    public static final String SUB_MEMBERS = "members";
    public static final String SUB_FLOORS = "floors";
    public static final String SUB_ROOMS = "rooms";
    public static final String SUB_ACTIVITY_LOGS = "activityLogs";

    private final FirebaseFirestore firestore;

    public FirestoreHomeDataSource(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public Task<Void> createHomeWithOwner(
            Home home,
            String ownerName,
            String ownerEmail,
            String initialLogId
    ) {
        WriteBatch batch = firestore.batch();
        DocumentReference homeRef = firestore.collection(COLLECTION_HOMES).document(home.getHomeId());
        batch.set(homeRef, buildHomeMap(home, true));

        DocumentReference memberRef = homeRef.collection(SUB_MEMBERS).document(home.getOwnerId());
        Map<String, Object> memberData = new HashMap<>();
        memberData.put("userId", home.getOwnerId());
        memberData.put("homeId", home.getHomeId());
        memberData.put("displayName", ownerName);
        memberData.put("email", ownerEmail);
        memberData.put("role", HomeRole.OWNER.name());
        memberData.put("permissions", MemberPermissions.forRole(HomeRole.OWNER).toMap());
        memberData.put("invitationStatus", "ACCEPTED");
        memberData.put("joinedAt", FieldValue.serverTimestamp());
        memberData.put("invitedBy", home.getOwnerId());
        batch.set(memberRef, memberData);

        DocumentReference logRef = homeRef.collection(SUB_ACTIVITY_LOGS).document(initialLogId);
        Map<String, Object> logData = new HashMap<>();
        logData.put("logId", initialLogId);
        logData.put("homeId", home.getHomeId());
        logData.put("userId", home.getOwnerId());
        logData.put("action", "HOME_CREATED");
        logData.put("entityType", "HOME");
        logData.put("entityId", home.getHomeId());
        logData.put("details", "Created home "" + home.getHomeName() + """);
        logData.put("timestamp", FieldValue.serverTimestamp());
        batch.set(logRef, logData);

        return batch.commit();
    }

    public Task<Void> updateHome(Home home) {
        return firestore.collection(COLLECTION_HOMES)
                .document(home.getHomeId())
                .set(buildHomeMap(home, false), SetOptions.merge());
    }

    public Task<Void> archiveHome(String homeId, boolean archived) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", archived ? "ARCHIVED" : "ACTIVE");
        updates.put("updatedAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_HOMES).document(homeId).update(updates);
    }

    public Task<Void> deleteHome(String homeId) {
        return firestore.collection(COLLECTION_HOMES).document(homeId).delete();
    }

    public Task<QuerySnapshot> fetchOwnedHomes(String uid) {
        return firestore.collection(COLLECTION_HOMES)
                .whereEqualTo("ownerId", uid)
                .limit(50)
                .get();
    }

    public Task<QuerySnapshot> fetchUserMemberships(String uid) {
        return firestore.collectionGroup(SUB_MEMBERS)
                .whereEqualTo("userId", uid)
                .whereEqualTo("invitationStatus", "ACCEPTED")
                .limit(50)
                .get();
    }

    public Task<com.google.firebase.firestore.DocumentSnapshot> getHomeById(String homeId) {
        return firestore.collection(COLLECTION_HOMES).document(homeId).get();
    }

    public Task<Void> upsertFloor(Floor floor) {
        Map<String, Object> data = new HashMap<>();
        data.put("floorId", floor.getFloorId());
        data.put("homeId", floor.getHomeId());
        data.put("floorName", floor.getFloorName());
        data.put("floorNumber", floor.getFloorNumber());
        data.put("createdAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_HOMES)
                .document(floor.getHomeId())
                .collection(SUB_FLOORS)
                .document(floor.getFloorId())
                .set(data, SetOptions.merge());
    }

    public Task<Void> deleteFloor(String homeId, String floorId) {
        return firestore.collection(COLLECTION_HOMES)
                .document(homeId)
                .collection(SUB_FLOORS)
                .document(floorId)
                .delete();
    }

    public Task<QuerySnapshot> fetchFloors(String homeId) {
        return firestore.collection(COLLECTION_HOMES)
                .document(homeId)
                .collection(SUB_FLOORS)
                .orderBy("floorNumber", Query.Direction.ASCENDING)
                .limit(100)
                .get();
    }

    public Task<Void> upsertRoom(RoomItem room) {
        Map<String, Object> data = new HashMap<>();
        data.put("roomId", room.getRoomId());
        data.put("homeId", room.getHomeId());
        data.put("floorId", room.getFloorId());
        data.put("roomName", room.getRoomName());
        data.put("roomType", room.getRoomType().name());
        data.put("description", room.getDescription() == null ? "" : room.getDescription());
        data.put("createdAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_HOMES)
                .document(room.getHomeId())
                .collection(SUB_ROOMS)
                .document(room.getRoomId())
                .set(data, SetOptions.merge());
    }

    public Task<Void> deleteRoom(String homeId, String roomId) {
        return firestore.collection(COLLECTION_HOMES)
                .document(homeId)
                .collection(SUB_ROOMS)
                .document(roomId)
                .delete();
    }

    public Task<QuerySnapshot> fetchRooms(String homeId) {
        return firestore.collection(COLLECTION_HOMES)
                .document(homeId)
                .collection(SUB_ROOMS)
                .orderBy("roomName", Query.Direction.ASCENDING)
                .limit(200)
                .get();
    }

    public Task<Void> appendActivityLog(ActivityLog log) {
        Map<String, Object> data = new HashMap<>();
        data.put("logId", log.getLogId());
        data.put("homeId", log.getHomeId());
        data.put("userId", log.getUserId());
        data.put("action", log.getAction());
        data.put("entityType", log.getEntityType());
        data.put("entityId", log.getEntityId());
        data.put("details", log.getDetails());
        data.put("timestamp", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_HOMES)
                .document(log.getHomeId())
                .collection(SUB_ACTIVITY_LOGS)
                .document(log.getLogId())
                .set(data);
    }

    public Task<QuerySnapshot> fetchActivityLogs(String homeId) {
        return firestore.collection(COLLECTION_HOMES)
                .document(homeId)
                .collection(SUB_ACTIVITY_LOGS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(100)
                .get();
    }

    private Map<String, Object> buildHomeMap(Home home, boolean isCreate) {
        Map<String, Object> data = new HashMap<>();
        data.put("homeId", home.getHomeId());
        data.put("ownerId", home.getOwnerId());
        data.put("homeName", home.getHomeName());
        data.put("homeType", home.getHomeType().name());
        data.put("address", home.getAddress());
        data.put("city", home.getCity());
        data.put("state", home.getState());
        data.put("pinCode", home.getPinCode());
        data.put("country", home.getCountry());
        data.put("floorsCount", home.getFloorsCount());
        data.put("roomsCount", home.getRoomsCount());
        if (home.getConstructionYear() != null) {
            data.put("constructionYear", home.getConstructionYear());
        }
        if (home.getCarpetArea() != null) {
            data.put("carpetArea", home.getCarpetArea());
        }
        data.put("imageUrl", home.getImageUrl() == null ? "" : home.getImageUrl());
        data.put("ownershipType", home.getOwnershipType().name());
        data.put("electricityInfo", home.getElectricityInfo() == null ? "" : home.getElectricityInfo());
        data.put("status", home.getStatus());
        if (isCreate) {
            data.put("createdAt", FieldValue.serverTimestamp());
        }
        data.put("updatedAt", FieldValue.serverTimestamp());
        return data;
    }
}
