package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;

public class HomeInvitation {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_DECLINED = "DECLINED";
    public static final String STATUS_EXPIRED = "EXPIRED";

    @NonNull private final String invitationId;
    @NonNull private final String homeId;
    @NonNull private final String homeName;
    @NonNull private final String inviteeEmail;
    @NonNull private final HomeRole role;
    @NonNull private final MemberPermissions permissions;
    @NonNull private final String invitedBy;
    @NonNull private final String invitedByName;
    @NonNull private final String status;
    private final long expiresAt;
    private final long createdAt;

    public HomeInvitation(
            @NonNull String invitationId,
            @NonNull String homeId,
            @NonNull String homeName,
            @NonNull String inviteeEmail,
            @NonNull HomeRole role,
            @NonNull MemberPermissions permissions,
            @NonNull String invitedBy,
            @NonNull String invitedByName,
            @NonNull String status,
            long expiresAt,
            long createdAt
    ) {
        this.invitationId = invitationId;
        this.homeId = homeId;
        this.homeName = homeName;
        this.inviteeEmail = inviteeEmail;
        this.role = role;
        this.permissions = permissions;
        this.invitedBy = invitedBy;
        this.invitedByName = invitedByName;
        this.status = status;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    @NonNull public String getInvitationId() { return invitationId; }
    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getHomeName() { return homeName; }
    @NonNull public String getInviteeEmail() { return inviteeEmail; }
    @NonNull public HomeRole getRole() { return role; }
    @NonNull public MemberPermissions getPermissions() { return permissions; }
    @NonNull public String getInvitedBy() { return invitedBy; }
    @NonNull public String getInvitedByName() { return invitedByName; }
    @NonNull public String getStatus() { return status; }
    public long getExpiresAt() { return expiresAt; }
    public long getCreatedAt() { return createdAt; }

    public boolean isExpired(long nowMillis) {
        return nowMillis > expiresAt;
    }

    public boolean canBeAccepted(long nowMillis) {
        return STATUS_PENDING.equals(status) && !isExpired(nowMillis);
    }
}
