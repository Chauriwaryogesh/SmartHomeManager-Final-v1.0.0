package com.smarthomemanager.app.domain.calculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ElectricityCalculatorTest {

    @Test
    public void readingValidation_rejectsLowerReadingUnlessResetAuthorized() {
        assertFalse(ElectricityCalculator.validateMeterReading(500, 450, false).isValid());
        assertTrue(ElectricityCalculator.validateMeterReading(500, 450, true).isValid());
        assertEquals(150.0, ElectricityCalculator.calculateUnitsConsumed(500, 650, false), 0.01);
        assertEquals(40.0, ElectricityCalculator.calculateUnitsConsumed(500, 40, true), 0.01);
    }

    @Test
    public void slabBilling_calculatesProgressiveTiersAccurately() {
        // 0-100 @ 450p = 45000p; 100-250 (150 units) @ 850p = 127500p => 172500p
        long energy = ElectricityCalculator.calculateSlabEnergyChargesPaise(
                250.0, ElectricityCalculator.defaultConfigurableSlabs());
        assertEquals(172500L, energy);
    }

    @Test
    public void highConsumptionAlert_flagsAbove25PercentSpike() {
        assertTrue(ElectricityCalculator.isHighConsumption(320, 250));
        assertFalse(ElectricityCalculator.isHighConsumption(280, 250));
    }
}
