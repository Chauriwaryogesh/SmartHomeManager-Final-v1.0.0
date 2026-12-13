package com.smarthomemanager.app.domain.model;

public enum HomeRole {
    OWNER("Owner"),
    FAMILY_MEMBER("Family Member"),
    CARETAKER("Caretaker / Staff"),
    VIEWER("Viewer");

    private final String displayName;

    HomeRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static HomeRole fromString(String value) {
        if (value == null) return VIEWER;
        try {
            return HomeRole.valueOf(value);
        } catch (IllegalArgumentException e) {
            return VIEWER;
        }
    }
}
