package com.smarthomemanager.app.data.repository;

import android.net.Uri;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.smarthomemanager.app.core.preferences.AppPreferences;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.ActivityLogDao;
import com.smarthomemanager.app.data.local.dao.FloorDao;
import com.smarthomemanager.app.data.local.dao.HomeDao;
import com.smarthomemanager.app.data.local.dao.RoomDao;
import com.smarthomemanager.app.data.local.entity.ActivityLogEntity;
import com.smarthomemanager.app.data.local.entity.FloorEntity;
import com.smarthomemanager.app.data.local.entity.HomeEntity;
import com.smarthomemanager.app.data.local.entity.RoomEntity;
import com.smarthomemanager.app.data.remote.FirebaseStorageDataSource;
import com.smarthomemanager.app.data.remote.FirestoreHomeDataSource;
import com.smarthomemanager.app.domain.model.ActivityLog;
import com.smarthomemanager.app.domain.model.Floor;
import com.smarthomemanager.app.domain.model.Home;
import com.smarthomemanager.app.domain.model.HomeType;
import com.smarthomemanager.app.domain.model.OwnershipType;
import com.smarthomemanager.app.domain.model.RoomItem;
import com.smarthomemanager.app.domain.model.RoomType;
import com.smarthomemanager.app.domain.model.SyncStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

public class HomeRepository {

    private final FirestoreHomeDataSource remote;
    private final FirebaseStorageDataSource storage;
    private final HomeDao homeDao;
    private final FloorDao floorDao;
    private final RoomDao roomDao;
    private final ActivityLogDao activityLogDao;
    private final AppPreferences preferences;
    private final ExecutorService ioExecutor;

    public HomeRepository(
            FirestoreHomeDataSource remote,
            FirebaseStorageDataSource storage,
            HomeDao homeDao,
            FloorDao floorDao,
            RoomDao roomDao,
            ActivityLogDao activityLogDao,
            AppPreferences preferences,
            ExecutorService ioExecutor
    ) {
        this.remote = remote;
        this.storage = storage;
        this.homeDao = homeDao;
        this.floorDao = floorDao;
        this.roomDao = roomDao;
        this.activityLogDao = activityLogDao;
        this.preferences = preferences;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<Home>> observeHomes() {
        return Transformations.map(homeDao.observeAllHomes(), entities -> {
            List<Home> list = new ArrayList<>();
            if (entities != null) {
                for (HomeEntity e : entities) list.add(e.toDomain());
            }
            return list;
        });
    }

    public LiveData<Home> observeHome(String homeId) {
        return Transformations.map(homeDao.observeHome(homeId), e -> e == null ? null : e.toDomain());
    }

    public LiveData<List<Floor>> observeFloors(String homeId) {
        return Transformations.map(floorDao.observeFloors(homeId), entities -> {
            List<Floor> list = new ArrayList<>();
            if (entities != null) {
                for (FloorEntity e : entities) list.add(e.toDomain());
            }
            return list;
        });
    }

    public LiveData<List<RoomItem>> observeRooms(String homeId) {
        return Transformations.map(roomDao.observeRooms(homeId), entities -> {
            List<RoomItem> list = new ArrayList<>();
            if (entities != null) {
                for (RoomEntity e : entities) list.add(e.toDomain());
            }
            return list;
        });
    }

    public LiveData<List<ActivityLog>> observeActivityLogs(String homeId) {
        return Transformations.map(activityLogDao.observeLogs(homeId), entities -> {
            List<ActivityLog> list = new ArrayList<>();
            if (entities != null) {
                for (ActivityLogEntity e : entities) list.add(e.toDomain());
            }
            return list;
        });
    }

    public String getActiveHomeId() {
        return preferences.getActiveHomeId();
    }

    public void setActiveHomeId(String homeId) {
        preferences.setActiveHomeId(homeId);
    }

    public void syncUserHomes(String uid, RepositoryCallback<List<Home>> callback) {
        remote.fetchOwnedHomes(uid)
                .addOnSuccessListener(snapshot -> {
                    List<Home> homes = new ArrayList<>();
                    List<HomeEntity> entities = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Home h = mapHomeSnapshot(doc);
                        homes.add(h);
                        entities.add(HomeEntity.fromDomain(h));
                    }
                    ioExecutor.execute(() -> homeDao.upsertAll(entities));
                    if (preferences.getActiveHomeId() == null && !homes.isEmpty()) {
                        preferences.setActiveHomeId(homes.get(0).getHomeId());
                    }
                    callback.onResult(Resource.success(homes));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error(
                        "Unable to refresh homes: " + safeMsg(e), null)));
    }

    public void createHome(
            Home home,
            String ownerName,
            String ownerEmail,
            Uri coverPhotoUri,
            RepositoryCallback<Home> callback
    ) {
        if (coverPhotoUri != null) {
            storage.uploadHomeCoverPhoto(home.getHomeId(), coverPhotoUri)
                    .addOnSuccessListener(uri -> {
                        Home withImg = new Home(
                                home.getHomeId(), home.getOwnerId(), home.getHomeName(),
                                home.getHomeType(), home.getAddress(), home.getCity(),
                                home.getState(), home.getPinCode(), home.getCountry(),
                                home.getFloorsCount(), home.getRoomsCount(),
                                home.getConstructionYear(), home.getCarpetArea(),
                                uri.toString(), home.getOwnershipType(),
                                home.getElectricityInfo(), home.getStatus(),
                                home.getCreatedAt(), home.getUpdatedAt(), SyncStatus.PENDING_SYNC
                        );
                        persistNewHome(withImg, ownerName, ownerEmail, callback);
                    })
                    .addOnFailureListener(e -> callback.onResult(
                            Resource.error("Home photo upload failed: " + safeMsg(e), null)));
        } else {
            persistNewHome(home, ownerName, ownerEmail, callback);
        }
    }

    private void persistNewHome(
            Home home,
            String ownerName,
            String ownerEmail,
            RepositoryCallback<Home> callback
    ) {
        String logId = UUID.randomUUID().toString();
        ioExecutor.execute(() -> homeDao.upsert(HomeEntity.fromDomain(home)));

        remote.createHomeWithOwner(home, ownerName, ownerEmail, logId)
                .addOnSuccessListener(unused -> {
                    Home synced = withSyncStatus(home, SyncStatus.SYNCED);
                    ioExecutor.execute(() -> homeDao.upsert(HomeEntity.fromDomain(synced)));
                    preferences.setActiveHomeId(synced.getHomeId());
                    callback.onResult(Resource.success(synced));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to create home: " + safeMsg(e), home)));
    }

    public void updateHome(Home home, String actorUid, RepositoryCallback<Home> callback) {
        ioExecutor.execute(() -> homeDao.upsert(HomeEntity.fromDomain(home)));
        remote.updateHome(home)
                .addOnSuccessListener(unused -> {
                    Home synced = withSyncStatus(home, SyncStatus.SYNCED);
                    ioExecutor.execute(() -> homeDao.upsert(HomeEntity.fromDomain(synced)));
                    logActivity(home.getHomeId(), actorUid, "HOME_UPDATED", "HOME",
                            home.getHomeId(), "Updated home "" + home.getHomeName() + """);
                    callback.onResult(Resource.success(synced));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to update home: " + safeMsg(e), home)));
    }

    public void archiveHome(String homeId, boolean archive, String actorUid, RepositoryCallback<Void> callback) {
        remote.archiveHome(homeId, archive)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> {
                        HomeEntity existing = homeDao.getHomeSync(homeId);
                        if (existing != null) {
                            existing.status = archive ? "ARCHIVED" : "ACTIVE";
                            existing.updatedAt = System.currentTimeMillis();
                            homeDao.upsert(existing);
                        }
                    });
                    logActivity(homeId, actorUid, archive ? "HOME_ARCHIVED" : "HOME_RESTORED",
                            "HOME", homeId, archive ? "Archived home" : "Restored home");
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to update home status: " + safeMsg(e), null)));
    }

    public void deleteHome(String homeId, RepositoryCallback<Void> callback) {
        remote.deleteHome(homeId)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> {
                        homeDao.deleteById(homeId);
                        floorDao.deleteByHomeId(homeId);
                        roomDao.deleteByHomeId(homeId);
                        activityLogDao.deleteByHomeId(homeId);
                    });
                    if (homeId.equals(preferences.getActiveHomeId())) {
                        preferences.setActiveHomeId(null);
                    }
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to delete home: " + safeMsg(e), null)));
    }

    public void syncFloorsAndRooms(String homeId) {
        remote.fetchFloors(homeId).addOnSuccessListener(snap -> {
            List<FloorEntity> floors = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String fid = d.getString("floorId");
                if (fid == null) fid = d.getId();
                String fname = d.getString("floorName");
                Long fnum = d.getLong("floorNumber");
                Timestamp ts = d.getTimestamp("createdAt");
                floors.add(new FloorEntity(
                        fid, homeId, fname == null ? "" : fname,
                        fnum == null ? 0 : fnum.intValue(),
                        ts != null ? ts.toDate().getTime() : System.currentTimeMillis()
                ));
            }
            ioExecutor.execute(() -> floorDao.upsertAll(floors));
        });

        remote.fetchRooms(homeId).addOnSuccessListener(snap -> {
            List<RoomEntity> rooms = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String rid = d.getString("roomId");
                if (rid == null) rid = d.getId();
                String fid = d.getString("floorId");
                String rname = d.getString("roomName");
                String rtype = d.getString("roomType");
                String desc = d.getString("description");
                Timestamp ts = d.getTimestamp("createdAt");
                rooms.add(new RoomEntity(
                        rid, homeId, fid == null ? "" : fid,
                        rname == null ? "" : rname,
                        rtype == null ? RoomType.CUSTOM.name() : rtype,
                        desc,
                        ts != null ? ts.toDate().getTime() : System.currentTimeMillis()
                ));
            }
            ioExecutor.execute(() -> roomDao.upsertAll(rooms));
        });
    }

    public void addFloor(String homeId, String floorName, int floorNumber, String actorUid, RepositoryCallback<Floor> callback) {
        Floor floor = new Floor(UUID.randomUUID().toString(), homeId, floorName.trim(), floorNumber, System.currentTimeMillis());
        ioExecutor.execute(() -> floorDao.upsert(FloorEntity.fromDomain(floor)));
        remote.upsertFloor(floor)
                .addOnSuccessListener(unused -> {
                    logActivity(homeId, actorUid, "FLOOR_ADDED", "FLOOR", floor.getFloorId(),
                            "Added floor "" + floor.getFloorName() + """);
                    callback.onResult(Resource.success(floor));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Failed to save floor: " + safeMsg(e), null)));
    }

    public void deleteFloor(String homeId, String floorId, String actorUid, RepositoryCallback<Void> callback) {
        remote.deleteFloor(homeId, floorId)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> floorDao.deleteById(floorId));
                    logActivity(homeId, actorUid, "FLOOR_DELETED", "FLOOR", floorId, "Removed floor");
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Failed to delete floor: " + safeMsg(e), null)));
    }

    public void addRoom(
            String homeId,
            String floorId,
            String roomName,
            RoomType roomType,
            String description,
            String actorUid,
            RepositoryCallback<RoomItem> callback
    ) {
        RoomItem room = new RoomItem(
                UUID.randomUUID().toString(), homeId, floorId, roomName.trim(),
                roomType, description == null ? "" : description.trim(), System.currentTimeMillis()
        );
        ioExecutor.execute(() -> roomDao.upsert(RoomEntity.fromDomain(room)));
        remote.upsertRoom(room)
                .addOnSuccessListener(unused -> {
                    logActivity(homeId, actorUid, "ROOM_ADDED", "ROOM", room.getRoomId(),
                            "Added room "" + room.getRoomName() + "" (" + roomType.getLabel() + ")");
                    callback.onResult(Resource.success(room));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Failed to save room: " + safeMsg(e), null)));
    }

    public void deleteRoom(String homeId, String roomId, String actorUid, RepositoryCallback<Void> callback) {
        remote.deleteRoom(homeId, roomId)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> roomDao.deleteById(roomId));
                    logActivity(homeId, actorUid, "ROOM_DELETED", "ROOM", roomId, "Removed room");
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(Resource.error("Failed to delete room: " + safeMsg(e), null)));
    }

    public void syncActivityLogs(String homeId) {
        remote.fetchActivityLogs(homeId).addOnSuccessListener(snap -> {
            List<ActivityLogEntity> logs = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String id = d.getString("logId");
                if (id == null) id = d.getId();
                Timestamp ts = d.getTimestamp("timestamp");
                logs.add(new ActivityLogEntity(
                        id,
                        homeId,
                        nonNull(d.getString("userId")),
                        nonNull(d.getString("action")),
                        nonNull(d.getString("entityType")),
                        nonNull(d.getString("entityId")),
                        nonNull(d.getString("details")),
                        ts != null ? ts.toDate().getTime() : System.currentTimeMillis()
                ));
            }
            ioExecutor.execute(() -> activityLogDao.upsertAll(logs));
        });
    }

    public void logActivity(
            String homeId,
            String userId,
            String action,
            String entityType,
            String entityId,
            String details
    ) {
        ActivityLog log = new ActivityLog(
                UUID.randomUUID().toString(), homeId, userId, action, entityType, entityId, details,
                System.currentTimeMillis()
        );
        ioExecutor.execute(() -> activityLogDao.upsert(ActivityLogEntity.fromDomain(log)));
        remote.appendActivityLog(log);
    }

    private Home mapHomeSnapshot(DocumentSnapshot d) {
        String id = d.getString("homeId");
        if (id == null) id = d.getId();
        Long floors = d.getLong("floorsCount");
        Long rooms = d.getLong("roomsCount");
        Long year = d.getLong("constructionYear");
        Double area = d.getDouble("carpetArea");
        Timestamp cTs = d.getTimestamp("createdAt");
        Timestamp uTs = d.getTimestamp("updatedAt");
        long now = System.currentTimeMillis();

        return new Home(
                id,
                nonNull(d.getString("ownerId")),
                nonNull(d.getString("homeName")),
                HomeType.fromString(d.getString("homeType")),
                nonNull(d.getString("address")),
                nonNull(d.getString("city")),
                nonNull(d.getString("state")),
                nonNull(d.getString("pinCode")),
                nonNull(d.getString("country")),
                floors == null ? 1 : floors.intValue(),
                rooms == null ? 1 : rooms.intValue(),
                year == null ? null : year.intValue(),
                area,
                d.getString("imageUrl"),
                OwnershipType.fromString(d.getString("ownershipType")),
                d.getString("electricityInfo"),
                d.getString("status") == null ? "ACTIVE" : d.getString("status"),
                cTs != null ? cTs.toDate().getTime() : now,
                uTs != null ? uTs.toDate().getTime() : now,
                SyncStatus.SYNCED
        );
    }

    private Home withSyncStatus(Home h, SyncStatus status) {
        return new Home(
                h.getHomeId(), h.getOwnerId(), h.getHomeName(), h.getHomeType(),
                h.getAddress(), h.getCity(), h.getState(), h.getPinCode(), h.getCountry(),
                h.getFloorsCount(), h.getRoomsCount(), h.getConstructionYear(), h.getCarpetArea(),
                h.getImageUrl(), h.getOwnershipType(), h.getElectricityInfo(), h.getStatus(),
                h.getCreatedAt(), System.currentTimeMillis(), status
        );
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }

    private String safeMsg(Exception e) {
        return e != null && e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Unexpected error.";
    }
}
