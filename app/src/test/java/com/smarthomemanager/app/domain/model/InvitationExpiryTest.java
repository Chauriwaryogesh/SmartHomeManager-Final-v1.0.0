package com.smarthomemanager.app.domain.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InvitationExpiryTest {

    @Test
    public void pendingInvitation_beforeExpiry_canBeAccepted() {
        long now = 1_700_000_000_000L;
        HomeInvitation inv = new HomeInvitation(
                "inv-1", "home-1", "Main Villa", "member@example.com",
                HomeRole.FAMILY_MEMBER, MemberPermissions.forRole(HomeRole.FAMILY_MEMBER),
                "owner-1", "Owner", HomeInvitation.STATUS_PENDING,
                now + 60_000L, now
        );
        assertFalse(inv.isExpired(now));
        assertTrue(inv.canBeAccepted(now));
    }

    @Test
    public void pendingInvitation_afterExpiry_cannotBeAccepted() {
        long now = 1_700_000_000_000L;
        HomeInvitation inv = new HomeInvitation(
                "inv-2", "home-1", "Main Villa", "member@example.com",
                HomeRole.VIEWER, MemberPermissions.forRole(HomeRole.VIEWER),
                "owner-1", "Owner", HomeInvitation.STATUS_PENDING,
                now - 1_000L, now - 10_000L
        );
        assertTrue(inv.isExpired(now));
        assertFalse(inv.canBeAccepted(now));
    }
}
