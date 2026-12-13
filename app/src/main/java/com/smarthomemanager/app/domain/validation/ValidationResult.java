package com.smarthomemanager.app.domain.validation;

import androidx.annotation.Nullable;

public final class ValidationResult {

    private final boolean valid;
    @Nullable
    private final String errorMessage;

    private ValidationResult(boolean valid, @Nullable String errorMessage) {
        this.valid = valid;
        this.errorMessage = errorMessage;
    }

    public static ValidationResult valid() {
        return new ValidationResult(true, null);
    }

    public static ValidationResult invalid(String errorMessage) {
        return new ValidationResult(false, errorMessage);
    }

    public boolean isValid() {
        return valid;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }
}
