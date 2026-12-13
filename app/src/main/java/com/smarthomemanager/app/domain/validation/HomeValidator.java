package com.smarthomemanager.app.domain.validation;

import java.util.regex.Pattern;

public final class HomeValidator {

    private static final Pattern PIN_PATTERN = Pattern.compile("^[A-Za-z0-9\\s-]{4,10}$");

    private HomeValidator() {
    }

    public static ValidationResult validateHomeName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.invalid("Home name is required.");
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2) {
            return ValidationResult.invalid("Home name must be at least 2 characters.");
        }
        if (trimmed.length() > 80) {
            return ValidationResult.invalid("Home name must not exceed 80 characters.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return ValidationResult.invalid("Address is required.");
        }
        if (address.trim().length() < 5) {
            return ValidationResult.invalid("Please enter a complete address.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateCityOrState(String value, String fieldLabel) {
        if (value == null || value.trim().isEmpty()) {
            return ValidationResult.invalid(fieldLabel + " is required.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validatePinCode(String pinCode) {
        if (pinCode == null || pinCode.trim().isEmpty()) {
            return ValidationResult.invalid("PIN / postal code is required.");
        }
        if (!PIN_PATTERN.matcher(pinCode.trim()).matches()) {
            return ValidationResult.invalid("Enter a valid PIN / postal code.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateFloorsCount(int floorsCount) {
        if (floorsCount < 1 || floorsCount > 100) {
            return ValidationResult.invalid("Floors count must be between 1 and 100.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateRoomsCount(int roomsCount) {
        if (roomsCount < 1 || roomsCount > 500) {
            return ValidationResult.invalid("Rooms count must be between 1 and 500.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateOptionalConstructionYear(Integer year, int currentYear) {
        if (year == null) {
            return ValidationResult.valid();
        }
        if (year < 1800 || year > currentYear + 5) {
            return ValidationResult.invalid("Enter a valid construction year.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateOptionalCarpetArea(Double area) {
        if (area == null) {
            return ValidationResult.valid();
        }
        if (area <= 0 || area > 1000000) {
            return ValidationResult.invalid("Carpet area must be a positive number.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateFloorName(String floorName) {
        if (floorName == null || floorName.trim().isEmpty()) {
            return ValidationResult.invalid("Floor name is required.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateRoomName(String roomName) {
        if (roomName == null || roomName.trim().isEmpty()) {
            return ValidationResult.invalid("Room name is required.");
        }
        return ValidationResult.valid();
    }
}
