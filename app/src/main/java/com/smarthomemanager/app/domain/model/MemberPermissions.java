package com.smarthomemanager.app.domain.model;

import java.util.HashMap;
import java.util.Map;

public class MemberPermissions {

    public final boolean canManageAssets;
    public final boolean canManageElectricity;
    public final boolean canAddElectricityReadings;
    public final boolean canViewFinancials;
    public final boolean canManageExpenses;
    public final boolean canManageMaintenance;
    public final boolean canManageRepairs;
    public final boolean canUploadDocuments;

    public MemberPermissions(
            boolean canManageAssets,
            boolean canManageElectricity,
            boolean canAddElectricityReadings,
            boolean canViewFinancials,
            boolean canManageExpenses,
            boolean canManageMaintenance,
            boolean canManageRepairs,
            boolean canUploadDocuments
    ) {
        this.canManageAssets = canManageAssets;
        this.canManageElectricity = canManageElectricity;
        this.canAddElectricityReadings = canAddElectricityReadings;
        this.canViewFinancials = canViewFinancials;
        this.canManageExpenses = canManageExpenses;
        this.canManageMaintenance = canManageMaintenance;
        this.canManageRepairs = canManageRepairs;
        this.canUploadDocuments = canUploadDocuments;
    }

    public static MemberPermissions forRole(HomeRole role) {
        if (role == null) {
            return new MemberPermissions(false, false, false, false, false, false, false, false);
        }
        switch (role) {
            case OWNER:
                return new MemberPermissions(true, true, true, true, true, true, true, true);
            case FAMILY_MEMBER:
                return new MemberPermissions(true, false, true, true, false, true, true, true);
            case CARETAKER:
                return new MemberPermissions(false, false, true, false, false, true, true, false);
            case VIEWER:
            default:
                return new MemberPermissions(false, false, false, false, false, false, false, false);
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("canManageAssets", canManageAssets);
        map.put("canManageElectricity", canManageElectricity);
        map.put("canAddElectricityReadings", canAddElectricityReadings);
        map.put("canViewFinancials", canViewFinancials);
        map.put("canManageExpenses", canManageExpenses);
        map.put("canManageMaintenance", canManageMaintenance);
        map.put("canManageRepairs", canManageRepairs);
        map.put("canUploadDocuments", canUploadDocuments);
        return map;
    }

    @SuppressWarnings("unchecked")
    public static MemberPermissions fromMap(Map<String, Object> map) {
        if (map == null) {
            return forRole(HomeRole.VIEWER);
        }
        return new MemberPermissions(
                Boolean.TRUE.equals(map.get("canManageAssets")),
                Boolean.TRUE.equals(map.get("canManageElectricity")),
                Boolean.TRUE.equals(map.get("canAddElectricityReadings")),
                Boolean.TRUE.equals(map.get("canViewFinancials")),
                Boolean.TRUE.equals(map.get("canManageExpenses")),
                Boolean.TRUE.equals(map.get("canManageMaintenance")),
                Boolean.TRUE.equals(map.get("canManageRepairs")),
                Boolean.TRUE.equals(map.get("canUploadDocuments"))
        );
    }

    public String toCompactString() {
        return (canManageAssets ? "1" : "0")
                + (canManageElectricity ? "1" : "0")
                + (canAddElectricityReadings ? "1" : "0")
                + (canViewFinancials ? "1" : "0")
                + (canManageExpenses ? "1" : "0")
                + (canManageMaintenance ? "1" : "0")
                + (canManageRepairs ? "1" : "0")
                + (canUploadDocuments ? "1" : "0");
    }

    public static MemberPermissions fromCompactString(String bits) {
        if (bits == null || bits.length() != 8) {
            return forRole(HomeRole.VIEWER);
        }
        return new MemberPermissions(
                bits.charAt(0) == '1',
                bits.charAt(1) == '1',
                bits.charAt(2) == '1',
                bits.charAt(3) == '1',
                bits.charAt(4) == '1',
                bits.charAt(5) == '1',
                bits.charAt(6) == '1',
                bits.charAt(7) == '1'
        );
    }
}
