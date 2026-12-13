package com.smarthomemanager.app.data.remote;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;

import java.util.HashMap;
import java.util.Map;

public class FirestoreFamilyDataSource {

    public static final String COLLECTION_INVITATIONS = "invitations";

    private final FirebaseFirestore firestore;

    public FirestoreFamilyDataSource(FirebaseFirestore firestore) {
        this.firestore = firestore;
    }

    public Task<QuerySnapshot> fetchHomeMembers(String homeId) {
        return firestore.collection(FirestoreHomeDataSource.COLLECTION_HOMES)
                .document(homeId)
                .collection(FirestoreHomeDataSource.SUB_MEMBERS)
                .limit(100)
                .get();
    }

    public Task<Void> createInvitation(HomeInvitation invitation) {
        Map<String, Object> data = new HashMap<>();
        data.put("invitationId", invitation.getInvitationId());
        data.put("homeId", invitation.getHomeId());
        data.put("homeName", invitation.getHomeName());
        data.put("inviteeEmail", invitation.getInviteeEmail().toLowerCase());
        data.put("role", invitation.getRole().name());
        data.put("permissions", invitation.getPermissions().toMap());
        data.put("invitedBy", invitation.getInvitedBy());
        data.put("invitedByName", invitation.getInvitedByName());
        data.put("status", HomeInvitation.STATUS_PENDING);
        data.put("expiresAt", invitation.getExpiresAt());
        data.put("createdAt", FieldValue.serverTimestamp());
        return firestore.collection(COLLECTION_INVITATIONS)
                .document(invitation.getInvitationId())
                .set(data);
    }

    public Task<QuerySnapshot> fetchPendingInvitationsForEmail(String email) {
        return firestore.collection(COLLECTION_INVITATIONS)
                .whereEqualTo("inviteeEmail", email.toLowerCase())
                .whereEqualTo("status", HomeInvitation.STATUS_PENDING)
                .limit(50)
                .get();
    }

    public Task<Void> acceptInvitation(
            HomeInvitation invitation,
            String userId,
            String displayName,
            String email
    ) {
        WriteBatch batch = firestore.batch();
        DocumentReference invRef = firestore.collection(COLLECTION_INVITATIONS)
                .document(invitation.getInvitationId());
        batch.update(invRef, "status", HomeInvitation.STATUS_ACCEPTED);

        DocumentReference memberRef = firestore.collection(FirestoreHomeDataSource.COLLECTION_HOMES)
                .document(invitation.getHomeId())
                .collection(FirestoreHomeDataSource.SUB_MEMBERS)
                .document(userId);
        Map<String, Object> memberData = new HashMap<>();
        memberData.put("userId", userId);
        memberData.put("homeId", invitation.getHomeId());
        memberData.put("displayName", displayName);
        memberData.put("email", email);
        memberData.put("role", invitation.getRole().name());
        memberData.put("permissions", invitation.getPermissions().toMap());
        memberData.put("invitationStatus", "ACCEPTED");
        memberData.put("joinedAt", FieldValue.serverTimestamp());
        memberData.put("invitedBy", invitation.getInvitedBy());
        batch.set(memberRef, memberData);

        return batch.commit();
    }

    public Task<Void> declineInvitation(String invitationId) {
        return firestore.collection(COLLECTION_INVITATIONS)
                .document(invitationId)
                .update("status", HomeInvitation.STATUS_DECLINED);
    }

    public Task<Void> updateMemberRoleAndPermissions(
            String homeId,
            String userId,
            HomeRole role,
            MemberPermissions permissions
    ) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("role", role.name());
        updates.put("permissions", permissions.toMap());
        return firestore.collection(FirestoreHomeDataSource.COLLECTION_HOMES)
                .document(homeId)
                .collection(FirestoreHomeDataSource.SUB_MEMBERS)
                .document(userId)
                .update(updates);
    }

    public Task<Void> removeMember(String homeId, String userId) {
        return firestore.collection(FirestoreHomeDataSource.COLLECTION_HOMES)
                .document(homeId)
                .collection(FirestoreHomeDataSource.SUB_MEMBERS)
                .document(userId)
                .delete();
    }
}
