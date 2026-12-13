package com.smarthomemanager.app.domain.calculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.smarthomemanager.app.domain.model.RepairRecord;

import org.junit.Test;

import java.util.Arrays;
import java.util.Map;

public class RepairAnalyticsCalculatorTest {

    @Test
    public void repeatedFailures_detectsAppliancesWithMultipleRepairs() {
        RepairRecord r1 = new RepairRecord("R1", "H1", null, "AC-1", "Gas Leak", "", 1L, "AC",
                "Raj", "", "", "", "", 50000L, 100000L, 0L, 150000L, 1L, 1L, 0L, null, "COMPLETED", "u1", 1L);
        RepairRecord r2 = new RepairRecord("R2", "H1", null, "AC-1", "Capacitor", "", 2L, "AC",
                "Raj", "", "", "", "", 30000L, 40000L, 0L, 70000L, 2L, 2L, 0L, null, "COMPLETED", "u1", 2L);

        Map<String, Integer> repeated = RepairAnalyticsCalculator.detectRepeatedFailures(Arrays.asList(r1, r2), 2);
        assertTrue(repeated.containsKey("AC-1"));
        assertEquals(Integer.valueOf(2), repeated.get("AC-1"));

        Map<String, Long> costs = RepairAnalyticsCalculator.totalCostPerAppliance(Arrays.asList(r1, r2));
        assertEquals(Long.valueOf(220000L), costs.get("AC-1"));
    }
}
