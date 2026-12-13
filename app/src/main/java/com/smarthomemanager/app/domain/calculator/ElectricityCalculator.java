package com.smarthomemanager.app.domain.calculator;

import com.smarthomemanager.app.domain.model.TariffSlab;
import com.smarthomemanager.app.domain.validation.ValidationResult;

import java.util.Arrays;
import java.util.List;

public final class ElectricityCalculator {

    private ElectricityCalculator() {
    }

    public static ValidationResult validateMeterReading(
            double previousReading,
            double currentReading,
            boolean meterResetAuthorized
    ) {
        if (previousReading < 0 || currentReading < 0) {
            return ValidationResult.invalid("Meter readings cannot be negative.");
        }
        if (currentReading < previousReading && !meterResetAuthorized) {
            return ValidationResult.invalid(
                    "Current reading cannot be lower than previous reading unless meter replacement/reset is authorized.");
        }
        return ValidationResult.valid();
    }

    public static double calculateUnitsConsumed(
            double previousReading,
            double currentReading,
            boolean meterResetAuthorized
    ) {
        if (currentReading < previousReading && meterResetAuthorized) {
            return currentReading;
        }
        return Math.max(0.0, currentReading - previousReading);
    }

    /**
     * Progressive slab-based energy charge calculation in paise.
     */
    public static long calculateSlabEnergyChargesPaise(double unitsConsumed, List<TariffSlab> slabs) {
        if (unitsConsumed <= 0 || slabs == null || slabs.isEmpty()) {
            return 0L;
        }
        double totalPaise = 0.0;
        for (TariffSlab slab : slabs) {
            if (unitsConsumed <= slab.fromUnits) {
                continue;
            }
            double upper = Math.min(unitsConsumed, slab.toUnits);
            double unitsInSlab = Math.max(0.0, upper - slab.fromUnits);
            totalPaise += unitsInSlab * slab.ratePerUnitPaise;
        }
        return Math.round(totalPaise);
    }

    public static long calculateEstimatedBillPaise(
            double unitsConsumed,
            List<TariffSlab> slabs,
            long fixedChargesPaise,
            double taxPercent,
            long subsidyPaise
    ) {
        long energyPaise = calculateSlabEnergyChargesPaise(unitsConsumed, slabs);
        long subtotal = energyPaise + fixedChargesPaise;
        long taxPaise = Math.round(subtotal * (taxPercent / 100.0));
        return Math.max(0L, subtotal + taxPaise - subsidyPaise);
    }

    public static boolean isHighConsumption(double latestUnits, double historicalMonthlyAverage) {
        return historicalMonthlyAverage > 0 && latestUnits > (historicalMonthlyAverage * 1.25);
    }

    public static List<TariffSlab> defaultConfigurableSlabs() {
        return Arrays.asList(
                new TariffSlab(0, 100, 450),
                new TariffSlab(100, 300, 850),
                new TariffSlab(300, 500, 1150),
                new TariffSlab(500, Double.MAX_VALUE, 1350)
        );
    }
}
