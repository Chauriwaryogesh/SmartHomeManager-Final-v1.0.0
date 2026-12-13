package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class HomeMember {

    @NonNull private final String homeId;
    @NonNull private final String userId;
    @NonNull private final String displayName;
    @NonNull private final String email;
    @NonNull private final HomeRole role;
    @NonNull private final MemberPermissions permissions;
    @NonNull private final String invitationStatus;
    private final long joinedAt;
    @Nullable private final String invitedBy;

    public HomeMember(
            @NonNull String homeId,
            @NonNull String userId,
            @NonNull String displayName,
            @NonNull String email,
            @NonNull HomeRole role,
            @NonNull MemberPermissions permissions,
            @NonNull String invitationStatus,
            long joinedAt,
            @Nullable String invitedBy
    ) {
        this.homeId = homeId;
        this.userId = userId;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
        this.permissions = permissions;
        this.invitationStatus = invitationStatus;
        this.joinedAt = joinedAt;
        this.invitedBy = invitedBy;
    }

    @NonNull public String getHomeId() { return homeId; }
    @NonNull public String getUserId() { return userId; }
    @NonNull public String getDisplayName() { return displayName; }
    @NonNull public String getEmail() { return email; }
    @NonNull public HomeRole getRole() { return role; }
    @NonNull public MemberPermissions getPermissions() { return permissions; }
    @NonNull public String getInvitationStatus() { return invitationStatus; }
    public long getJoinedAt() { return joinedAt; }
    @Nullable public String getInvitedBy() { return invitedBy; }
}
