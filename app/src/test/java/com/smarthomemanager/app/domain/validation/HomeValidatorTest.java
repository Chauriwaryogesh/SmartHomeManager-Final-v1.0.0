package com.smarthomemanager.app.domain.validation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HomeValidatorTest {

    @Test
    public void validateHomeName_checksLengthAndBlank() {
        assertTrue(HomeValidator.validateHomeName("Pune Residence").isValid());
        assertFalse(HomeValidator.validateHomeName("").isValid());
        assertFalse(HomeValidator.validateHomeName("A").isValid());
    }

    @Test
    public void validatePinCode_acceptsIndianAndInternationalPostalCodes() {
        assertTrue(HomeValidator.validatePinCode("411001").isValid());
        assertTrue(HomeValidator.validatePinCode("SW1A 1AA").isValid());
        assertFalse(HomeValidator.validatePinCode("12").isValid());
        assertFalse(HomeValidator.validatePinCode("").isValid());
    }

    @Test
    public void validateFloorsAndRooms_enforceBounds() {
        assertTrue(HomeValidator.validateFloorsCount(2).isValid());
        assertFalse(HomeValidator.validateFloorsCount(0).isValid());
        assertTrue(HomeValidator.validateRoomsCount(6).isValid());
        assertFalse(HomeValidator.validateRoomsCount(0).isValid());
    }

    @Test
    public void validateOptionalYearAndArea_acceptNullOrValidRanges() {
        assertTrue(HomeValidator.validateOptionalConstructionYear(null, 2026).isValid());
        assertTrue(HomeValidator.validateOptionalConstructionYear(2018, 2026).isValid());
        assertFalse(HomeValidator.validateOptionalConstructionYear(1700, 2026).isValid());
        assertTrue(HomeValidator.validateOptionalCarpetArea(null).isValid());
        assertTrue(HomeValidator.validateOptionalCarpetArea(1450.5).isValid());
        assertFalse(HomeValidator.validateOptionalCarpetArea(-10.0).isValid());
    }
}
