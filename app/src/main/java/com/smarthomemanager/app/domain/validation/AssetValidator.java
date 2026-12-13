package com.smarthomemanager.app.domain.validation;

import com.smarthomemanager.app.domain.model.Asset;

import java.util.List;

public final class AssetValidator {

    private AssetValidator() {
    }

    public static ValidationResult validateAsset(String name, long purchasePricePaise, long warrantyStart, long warrantyEnd) {
        if (name == null || name.trim().length() < 2) {
            return ValidationResult.invalid("Asset name must be at least 2 characters.");
        }
        if (purchasePricePaise < 0) {
            return ValidationResult.invalid("Purchase price cannot be negative.");
        }
        if (warrantyStart > 0 && warrantyEnd > 0 && warrantyEnd < warrantyStart) {
            return ValidationResult.invalid("Warranty expiry date cannot precede start date.");
        }
        return ValidationResult.valid();
    }

    public static boolean isDuplicateSerial(List<Asset> existingAssets, String serialNumber, String excludeAssetId) {
        if (existingAssets == null || serialNumber == null || serialNumber.trim().isEmpty()) {
            return false;
        }
        String normalized = serialNumber.trim().toLowerCase();
        for (Asset a : existingAssets) {
            if (excludeAssetId != null && excludeAssetId.equals(a.getAssetId())) {
                continue;
            }
            if (a.getSerialNumber() != null && normalized.equals(a.getSerialNumber().trim().toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
