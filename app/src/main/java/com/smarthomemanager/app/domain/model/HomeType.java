package com.smarthomemanager.app.domain.model;

public enum HomeType {
    APARTMENT("Apartment"),
    INDEPENDENT_HOUSE("Independent House"),
    VILLA("Villa"),
    FARMHOUSE("Farmhouse"),
    RENTAL_PROPERTY("Rental Property"),
    OTHER("Other");

    private final String label;

    HomeType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static HomeType fromString(String value) {
        if (value == null) return APARTMENT;
        try {
            return HomeType.valueOf(value);
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }
}
