package com.smarthomemanager.app.domain.validation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.smarthomemanager.app.domain.model.Asset;
import com.smarthomemanager.app.domain.model.AssetCategory;
import com.smarthomemanager.app.domain.model.AssetCondition;
import com.smarthomemanager.app.domain.model.AssetStatus;

import org.junit.Test;

import java.util.Collections;

public class AssetValidatorAndDepreciationTest {

    @Test
    public void duplicateSerialCheck_detectsExistingSerial() {
        Asset existing = new Asset("A1", "H1", "LG TV", AssetCategory.ELECTRONICS, "LG", "C3", "SN-999",
                "", 0L, 5000000L, 5000000L, 0L, 0L, "", null, null, AssetCondition.EXCELLENT,
                null, null, null, 0, 0L, 0L, "", AssetStatus.ACTIVE, "u1", 0L, 0L);
        assertTrue(AssetValidator.isDuplicateSerial(Collections.singletonList(existing), "sn-999", "A2"));
        assertFalse(AssetValidator.isDuplicateSerial(Collections.singletonList(existing), "SN-999", "A1"));
    }

    @Test
    public void depreciation_reducesValueAfterTwoYears() {
        long purchase = 1_000_000_000_000L;
        long twoYearsLater = purchase + (long) (2 * 365.25 * 24 * 60 * 60 * 1000L);
        Asset a = new Asset("A1", "H1", "Sofa", AssetCategory.FURNITURE, "IKEA", "K", "S1",
                "", purchase, 1000000L, 1000000L, 0L, 0L, "", null, null, AssetCondition.GOOD,
                null, null, null, 0, 0L, 0L, "", AssetStatus.ACTIVE, "u1", 0L, 0L);
        assertEquals(800000L, a.calculateDepreciatedValuePaise(twoYearsLater, 0.10));
    }
}
