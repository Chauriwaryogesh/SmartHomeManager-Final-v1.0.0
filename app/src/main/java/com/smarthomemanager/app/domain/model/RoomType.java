package com.smarthomemanager.app.domain.model;

public enum RoomType {
    BEDROOM("Bedroom"),
    KITCHEN("Kitchen"),
    BATHROOM("Bathroom"),
    LIVING_ROOM("Living Room"),
    BALCONY("Balcony"),
    GARAGE("Garage"),
    STORE_ROOM("Store Room"),
    CUSTOM("Custom");

    private final String label;

    RoomType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static RoomType fromString(String value) {
        if (value == null) return CUSTOM;
        try {
            return RoomType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return CUSTOM;
        }
    }
}
