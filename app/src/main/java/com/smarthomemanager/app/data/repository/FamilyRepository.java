package com.smarthomemanager.app.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.smarthomemanager.app.core.result.Resource;
import com.smarthomemanager.app.data.local.dao.InvitationDao;
import com.smarthomemanager.app.data.local.dao.MemberDao;
import com.smarthomemanager.app.data.local.entity.InvitationEntity;
import com.smarthomemanager.app.data.local.entity.MemberEntity;
import com.smarthomemanager.app.data.remote.FirestoreFamilyDataSource;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.HomeMember;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

public class FamilyRepository {

    private static final long SEVEN_DAYS_MILLIS = 7L * 24L * 60L * 60L * 1000L;

    private final FirestoreFamilyDataSource remote;
    private final HomeRepository homeRepository;
    private final MemberDao memberDao;
    private final InvitationDao invitationDao;
    private final ExecutorService ioExecutor;

    public FamilyRepository(
            FirestoreFamilyDataSource remote,
            HomeRepository homeRepository,
            MemberDao memberDao,
            InvitationDao invitationDao,
            ExecutorService ioExecutor
    ) {
        this.remote = remote;
        this.homeRepository = homeRepository;
        this.memberDao = memberDao;
        this.invitationDao = invitationDao;
        this.ioExecutor = ioExecutor;
    }

    public LiveData<List<HomeMember>> observeMembers(String homeId) {
        return Transformations.map(memberDao.observeMembers(homeId), list -> {
            List<HomeMember> result = new ArrayList<>();
            if (list != null) {
                for (MemberEntity e : list) result.add(e.toDomain());
            }
            return result;
        });
    }

    public LiveData<List<HomeInvitation>> observePendingInvitations() {
        return Transformations.map(invitationDao.observePendingInvitations(), list -> {
            List<HomeInvitation> result = new ArrayList<>();
            long now = System.currentTimeMillis();
            if (list != null) {
                for (InvitationEntity e : list) {
                    HomeInvitation inv = e.toDomain();
                    if (inv.canBeAccepted(now)) {
                        result.add(inv);
                    }
                }
            }
            return result;
        });
    }

    @SuppressWarnings("unchecked")
    public void syncMembers(String homeId) {
        remote.fetchHomeMembers(homeId).addOnSuccessListener(snap -> {
            List<MemberEntity> members = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String uid = d.getString("userId");
                if (uid == null) uid = d.getId();
                Map<String, Object> permMap = (Map<String, Object>) d.get("permissions");
                MemberPermissions perms = MemberPermissions.fromMap(permMap);
                Timestamp ts = d.getTimestamp("joinedAt");
                members.add(new MemberEntity(
                        homeId,
                        uid,
                        nonNull(d.getString("displayName")),
                        nonNull(d.getString("email")),
                        d.getString("role") == null ? HomeRole.VIEWER.name() : d.getString("role"),
                        perms.toCompactString(),
                        d.getString("invitationStatus") == null ? "ACCEPTED" : d.getString("invitationStatus"),
                        ts != null ? ts.toDate().getTime() : System.currentTimeMillis(),
                        d.getString("invitedBy")
                ));
            }
            ioExecutor.execute(() -> memberDao.upsertAll(members));
        });
    }

    @SuppressWarnings("unchecked")
    public void syncPendingInvitations(String email) {
        if (email == null || email.trim().isEmpty()) return;
        remote.fetchPendingInvitationsForEmail(email.trim()).addOnSuccessListener(snap -> {
            List<InvitationEntity> list = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String id = d.getString("invitationId");
                if (id == null) id = d.getId();
                Map<String, Object> permMap = (Map<String, Object>) d.get("permissions");
                MemberPermissions perms = MemberPermissions.fromMap(permMap);
                Long expiresAt = d.getLong("expiresAt");
                Timestamp createdAt = d.getTimestamp("createdAt");
                list.add(new InvitationEntity(
                        id,
                        nonNull(d.getString("homeId")),
                        nonNull(d.getString("homeName")),
                        nonNull(d.getString("inviteeEmail")),
                        d.getString("role") == null ? HomeRole.FAMILY_MEMBER.name() : d.getString("role"),
                        perms.toCompactString(),
                        nonNull(d.getString("invitedBy")),
                        nonNull(d.getString("invitedByName")),
                        d.getString("status") == null ? HomeInvitation.STATUS_PENDING : d.getString("status"),
                        expiresAt != null ? expiresAt : System.currentTimeMillis() + SEVEN_DAYS_MILLIS,
                        createdAt != null ? createdAt.toDate().getTime() : System.currentTimeMillis()
                ));
            }
            ioExecutor.execute(() -> invitationDao.upsertAll(list));
        });
    }

    public void inviteMember(
            String homeId,
            String homeName,
            String inviteeEmail,
            HomeRole role,
            String inviterUid,
            String inviterName,
            RepositoryCallback<HomeInvitation> callback
    ) {
        long now = System.currentTimeMillis();
        HomeInvitation invitation = new HomeInvitation(
                UUID.randomUUID().toString(),
                homeId,
                homeName,
                inviteeEmail.trim().toLowerCase(),
                role,
                MemberPermissions.forRole(role),
                inviterUid,
                inviterName,
                HomeInvitation.STATUS_PENDING,
                now + SEVEN_DAYS_MILLIS,
                now
        );
        remote.createInvitation(invitation)
                .addOnSuccessListener(unused -> {
                    homeRepository.logActivity(homeId, inviterUid, "MEMBER_INVITED", "INVITATION",
                            invitation.getInvitationId(),
                            "Invited " + invitation.getInviteeEmail() + " as " + role.getDisplayName());
                    callback.onResult(Resource.success(invitation));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to send invitation: " + safeMsg(e), null)));
    }

    public void acceptInvitation(
            HomeInvitation invitation,
            String userId,
            String displayName,
            String email,
            RepositoryCallback<Void> callback
    ) {
        if (!invitation.canBeAccepted(System.currentTimeMillis())) {
            callback.onResult(Resource.error("This invitation has expired or is no longer active.", null));
            return;
        }
        remote.acceptInvitation(invitation, userId, displayName, email)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> invitationDao.deleteById(invitation.getInvitationId()));
                    homeRepository.logActivity(invitation.getHomeId(), userId, "MEMBER_JOINED", "MEMBER",
                            userId, displayName + " joined as " + invitation.getRole().getDisplayName());
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Could not accept invitation: " + safeMsg(e), null)));
    }

    public void declineInvitation(String invitationId, RepositoryCallback<Void> callback) {
        remote.declineInvitation(invitationId)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> invitationDao.deleteById(invitationId));
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Could not decline invitation: " + safeMsg(e), null)));
    }

    public void updateMemberPermissions(
            String homeId,
            String targetUserId,
            HomeRole newRole,
            MemberPermissions newPermissions,
            String actorUid,
            RepositoryCallback<Void> callback
    ) {
        if (newRole == HomeRole.OWNER) {
            callback.onResult(Resource.error("Ownership transfer requires dedicated owner transfer flow.", null));
            return;
        }
        remote.updateMemberRoleAndPermissions(homeId, targetUserId, newRole, newPermissions)
                .addOnSuccessListener(unused -> {
                    syncMembers(homeId);
                    homeRepository.logActivity(homeId, actorUid, "MEMBER_PERMISSIONS_UPDATED", "MEMBER",
                            targetUserId, "Updated member role to " + newRole.getDisplayName());
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to update permissions: " + safeMsg(e), null)));
    }

    public void removeMember(String homeId, String targetUserId, String actorUid, RepositoryCallback<Void> callback) {
        remote.removeMember(homeId, targetUserId)
                .addOnSuccessListener(unused -> {
                    ioExecutor.execute(() -> memberDao.deleteMember(homeId, targetUserId));
                    homeRepository.logActivity(homeId, actorUid, "MEMBER_REMOVED", "MEMBER",
                            targetUserId, "Revoked member access");
                    callback.onResult(Resource.success(null));
                })
                .addOnFailureListener(e -> callback.onResult(
                        Resource.error("Failed to remove member: " + safeMsg(e), null)));
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }

    private String safeMsg(Exception e) {
        return e != null && e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Unexpected error.";
    }
}
