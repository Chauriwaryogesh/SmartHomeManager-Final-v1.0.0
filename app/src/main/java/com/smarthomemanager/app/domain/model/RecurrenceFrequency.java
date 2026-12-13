package com.smarthomemanager.app.domain.model;

public enum RecurrenceFrequency {
    NONE("One-Time"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    QUARTERLY("Quarterly"),
    YEARLY("Yearly");

    private final String label;
    RecurrenceFrequency(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static RecurrenceFrequency fromString(String s) {
        if (s == null) return NONE;
        try { return valueOf(s); } catch (IllegalArgumentException e) { return NONE; }
    }
}
