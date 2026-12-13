package com.smarthomemanager.app.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.smarthomemanager.app.data.local.entity.UserEntity;

import org.junit.Test;

public class UserProfileTest {

    @Test
    public void userEntityRoundTrip_preservesAllFields() {
        UserProfile original = new UserProfile(
                "uid-123",
                "Aarav Sharma",
                "aarav@example.com",
                "+919876543210",
                "https://example.com/avatar.jpg",
                "ACTIVE",
                true,
                true,
                1000L,
                2000L,
                SyncStatus.SYNCED
        );
        UserEntity entity = UserEntity.fromDomain(original);
        UserProfile restored = entity.toDomain();

        assertEquals(original.getUid(), restored.getUid());
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getEmail(), restored.getEmail());
        assertEquals(original.getPhone(), restored.getPhone());
        assertEquals(original.getPhotoUrl(), restored.getPhotoUrl());
        assertEquals(original.getSyncStatus(), restored.getSyncStatus());
        assertTrue(restored.isProfileComplete());
    }

    @Test
    public void profileComplete_returnsFalseWhenTermsNotAccepted() {
        UserProfile incomplete = new UserProfile(
                "uid-456",
                "Test User",
                "test@example.com",
                null,
                null,
                "ACTIVE",
                false,
                false,
                1000L,
                1000L,
                SyncStatus.PENDING_SYNC
        );
        assertFalse(incomplete.isProfileComplete());
    }
}
