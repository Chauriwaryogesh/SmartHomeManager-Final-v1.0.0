package com.smarthomemanager.app.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class UserProfile {

    @NonNull
    private final String uid;
    @NonNull
    private final String name;
    @NonNull
    private final String email;
    @Nullable
    private final String phone;
    @Nullable
    private final String photoUrl;
    @NonNull
    private final String accountStatus;
    private final boolean emailVerified;
    private final boolean termsAccepted;
    private final long createdAt;
    private final long updatedAt;
    @NonNull
    private final SyncStatus syncStatus;

    public UserProfile(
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

    @NonNull public String getUid() { return uid; }
    @NonNull public String getName() { return name; }
    @NonNull public String getEmail() { return email; }
    @Nullable public String getPhone() { return phone; }
    @Nullable public String getPhotoUrl() { return photoUrl; }
    @NonNull public String getAccountStatus() { return accountStatus; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isTermsAccepted() { return termsAccepted; }
    public long getCreatedAt() { return createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    @NonNull public SyncStatus getSyncStatus() { return syncStatus; }

    public boolean isProfileComplete() {
        return !name.trim().isEmpty() && termsAccepted;
    }
}
