package com.smarthomemanager.app.domain.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MemberPermissionsTest {

    @Test
    public void ownerRole_hasAllPermissions() {
        MemberPermissions p = MemberPermissions.forRole(HomeRole.OWNER);
        assertTrue(p.canManageAssets);
        assertTrue(p.canManageElectricity);
        assertTrue(p.canViewFinancials);
        assertTrue(p.canManageExpenses);
        assertTrue(p.canUploadDocuments);
    }

    @Test
    public void viewerRole_hasReadOnlyPermissions() {
        MemberPermissions p = MemberPermissions.forRole(HomeRole.VIEWER);
        assertFalse(p.canManageAssets);
        assertFalse(p.canAddElectricityReadings);
        assertFalse(p.canViewFinancials);
        assertFalse(p.canUploadDocuments);
    }

    @Test
    public void caretakerRole_canReportMaintenanceAndReadingsButNotFinancials() {
        MemberPermissions p = MemberPermissions.forRole(HomeRole.CARETAKER);
        assertTrue(p.canAddElectricityReadings);
        assertTrue(p.canManageMaintenance);
        assertTrue(p.canManageRepairs);
        assertFalse(p.canViewFinancials);
        assertFalse(p.canManageExpenses);
    }

    @Test
    public void compactBitString_roundTripsAccurately() {
        MemberPermissions original = MemberPermissions.forRole(HomeRole.FAMILY_MEMBER);
        String bits = original.toCompactString();
        MemberPermissions restored = MemberPermissions.fromCompactString(bits);
        assertEquals(original.toCompactString(), restored.toCompactString());
    }
}
