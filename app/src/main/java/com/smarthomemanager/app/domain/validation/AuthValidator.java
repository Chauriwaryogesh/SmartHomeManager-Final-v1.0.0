package com.smarthomemanager.app.domain.validation;

import java.util.regex.Pattern;

public final class AuthValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[0-9]{10,15}$"
    );

    private AuthValidator() {
    }

    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.invalid("Full name is required.");
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2) {
            return ValidationResult.invalid("Name must be at least 2 characters.");
        }
        if (trimmed.length() > 100) {
            return ValidationResult.invalid("Name must not exceed 100 characters.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return ValidationResult.invalid("Email address is required.");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return ValidationResult.invalid("Enter a valid email address.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return ValidationResult.invalid("Password is required.");
        }
        if (password.length() < 8) {
            return ValidationResult.invalid("Password must be at least 8 characters.");
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasUpper || !hasLower || !hasDigit) {
            return ValidationResult.invalid(
                    "Password must include uppercase, lowercase, and a number.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateConfirmPassword(String password, String confirmPassword) {
        if (confirmPassword == null || confirmPassword.isEmpty()) {
            return ValidationResult.invalid("Please confirm your password.");
        }
        if (!confirmPassword.equals(password)) {
            return ValidationResult.invalid("Passwords do not match.");
        }
        return ValidationResult.valid();
    }

    public static ValidationResult validateOptionalPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return ValidationResult.valid();
        }
        String normalized = phone.trim().replaceAll("[\\s-()]", "");
        if (!PHONE_PATTERN.matcher(normalized).matches()) {
            return ValidationResult.invalid("Enter a valid phone number (10-15 digits).");
        }
        return ValidationResult.valid();
    }
}
