package com.smarthomemanager.app.data.local.entity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.smarthomemanager.app.domain.model.SyncStatus;
import com.smarthomemanager.app.domain.model.UserProfile;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey
    @NonNull
    public String uid;
    @NonNull
    public String name;
    @NonNull
    public String email;
    @Nullable
    public String phone;
    @Nullable
    public String photoUrl;
    @NonNull
    public String accountStatus;
    public boolean emailVerified;
    public boolean termsAccepted;
    public long createdAt;
    public long updatedAt;
    @NonNull
    public SyncStatus syncStatus;

    public UserEntity(
            @NonNull String uid,
            @NonNull String name,
            @NonNull String email,
            @Nullable String phone,
            @Nullable String photoUrl,
            @NonNull String accountStatus,
            boolean emailVerified,
            boolean termsAccepted,
            long createdAt,
            long updatedAt,
            @NonNull SyncStatus syncStatus
    ) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.photoUrl = photoUrl;
        this.accountStatus = accountStatus;
        this.emailVerified = emailVerified;
        this.termsAccepted = termsAccepted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.syncStatus = syncStatus;
    }

    public UserProfile toDomain() {
        return new UserProfile(
                uid, name, email, phone, photoUrl, accountStatus,
                emailVerified, termsAccepted, createdAt, updatedAt, syncStatus
        );
    }

    public static UserEntity fromDomain(UserProfile profile) {
        return new UserEntity(
                profile.getUid(),
                profile.getName(),
                profile.getEmail(),
                profile.getPhone(),
                profile.getPhotoUrl(),
                profile.getAccountStatus(),
                profile.isEmailVerified(),
                profile.isTermsAccepted(),
                profile.getCreatedAt(),
                profile.getUpdatedAt(),
                profile.getSyncStatus()
        );
    }
}
