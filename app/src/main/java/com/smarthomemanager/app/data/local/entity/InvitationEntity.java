package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.HomeInvitation;
import com.smarthomemanager.app.domain.model.HomeRole;
import com.smarthomemanager.app.domain.model.MemberPermissions;

@Entity(tableName = "invitations")
public class InvitationEntity {

    @PrimaryKey
    @NonNull public String invitationId;
    @NonNull public String homeId;
    @NonNull public String homeName;
    @NonNull public String inviteeEmail;
    @NonNull public String role;
    @NonNull public String permissionsBits;
    @NonNull public String invitedBy;
    @NonNull public String invitedByName;
    @NonNull public String status;
    public long expiresAt;
    public long createdAt;

    public InvitationEntity(
            @NonNull String invitationId,
            @NonNull String homeId,
            @NonNull String homeName,
            @NonNull String inviteeEmail,
            @NonNull String role,
            @NonNull String permissionsBits,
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
        this.permissionsBits = permissionsBits;
        this.invitedBy = invitedBy;
        this.invitedByName = invitedByName;
        this.status = status;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    public HomeInvitation toDomain() {
        return new HomeInvitation(
                invitationId, homeId, homeName, inviteeEmail,
                HomeRole.fromString(role),
                MemberPermissions.fromCompactString(permissionsBits),
                invitedBy, invitedByName, status, expiresAt, createdAt
        );
    }

    public static InvitationEntity fromDomain(HomeInvitation inv) {
        return new InvitationEntity(
                inv.getInvitationId(),
                inv.getHomeId(),
                inv.getHomeName(),
                inv.getInviteeEmail(),
                inv.getRole().name(),
                inv.getPermissions().toCompactString(),
                inv.getInvitedBy(),
                inv.getInvitedByName(),
                inv.getStatus(),
                inv.getExpiresAt(),
                inv.getCreatedAt()
        );
    }
}
