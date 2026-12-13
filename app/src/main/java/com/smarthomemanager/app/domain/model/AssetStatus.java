package com.smarthomemanager.app.domain.model;

public enum AssetStatus {
    ACTIVE("Active"),
    UNDER_REPAIR("Under Repair"),
    DISPOSED("Disposed"),
    SOLD("Sold"),
    ARCHIVED("Archived");

    private final String label;
    AssetStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static AssetStatus fromString(String s) {
        if (s == null) return ACTIVE;
        try { return valueOf(s); } catch (IllegalArgumentException e) { return ACTIVE; }
    }
}
