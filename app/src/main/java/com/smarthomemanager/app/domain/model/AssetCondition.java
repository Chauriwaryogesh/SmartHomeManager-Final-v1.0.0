package com.smarthomemanager.app.domain.model;

public enum AssetCondition {
    EXCELLENT("Excellent"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor"),
    NEEDS_REPAIR("Needs Repair");

    private final String label;
    AssetCondition(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static AssetCondition fromString(String s) {
        if (s == null) return GOOD;
        try { return valueOf(s); } catch (IllegalArgumentException e) { return GOOD; }
    }
}
