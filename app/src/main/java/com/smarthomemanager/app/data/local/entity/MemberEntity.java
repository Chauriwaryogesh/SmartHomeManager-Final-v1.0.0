package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;

import com.smarthomemanager.app.domain.model.HomeMember;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;

@Entity(tableName = "home_members", primaryKeys = {"homeId", "userId"})
public class MemberEntity {

    @NonNull public String homeId;
    @NonNull public String userId;
    @NonNull public String displayName;
    @NonNull public String email;
    @NonNull public String role;
    @NonNull public String permissionsBits;
    @NonNull public String invitationStatus;
    public long joinedAt;
    @Nullable public String invitedBy;

    public MemberEntity(
            @NonNull String homeId,
            @NonNull String userId,
            @NonNull String displayName,
            @NonNull String email,
            @NonNull String role,
            @NonNull String permissionsBits,
            @NonNull String invitationStatus,
            long joinedAt,
            @Nullable String invitedBy
    ) {
        this.homeId = homeId;
        this.userId = userId;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
        this.permissionsBits = permissionsBits;
        this.invitationStatus = invitationStatus;
        this.joinedAt = joinedAt;
        this.invitedBy = invitedBy;
    }

    public HomeMember toDomain() {
        return new HomeMember(
                homeId, userId, displayName, email,
                HomeRole.fromString(role),
                MemberPermissions.fromCompactString(permissionsBits),
                invitationStatus, joinedAt, invitedBy
        );
    }

    public static MemberEntity fromDomain(HomeMember member) {
        return new MemberEntity(
                member.getHomeId(),
                member.getUserId(),
                member.getDisplayName(),
                member.getEmail(),
                member.getRole().name(),
                member.getPermissions().toCompactString(),
                member.getInvitationStatus(),
                member.getJoinedAt(),
                member.getInvitedBy()
        );
    }
}
