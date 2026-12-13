package com.smarthomemanager.app.domain.model;

public enum OwnershipType {
    OWNED("Owned"),
    RENTED("Rented"),
    FAMILY_SHARED("Family Shared"),
    OTHER("Other");

    private final String label;

    OwnershipType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static OwnershipType fromString(String value) {
        if (value == null) return OWNED;
        try {
            return OwnershipType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}
