package com.smarthomemanager.app.domain.calculator;

import static org.junit.Assert.assertEquals;

import com.smarthomemanager.app.domain.model.HomeExpense;
import com.smarthomemanager.app.domain.model.MaintenanceRecord;
import com.smarthomemanager.app.domain.model.RecurrenceFrequency;
import com.smarthomemanager.app.domain.model.RepairRecord;

import org.junit.Test;

import java.util.Collections;

public class ExpenseAggregatorTest {

    @Test
    public void deduplicatedTotal_neverDoubleCountsLinkedMaintenanceOrRepair() {
        MaintenanceRecord maint = new MaintenanceRecord(
                "M1", "H1", null, null, "AC Service", "AC", "", 1L, 2L,
                RecurrenceFrequency.NONE, null, null, 100000L, 120000L, "COMPLETED", null, "", 1L);
        HomeExpense linkedExp = new HomeExpense(
                "E1", "H1", "Maintenance", "AC Service", 120000L, 2L, "UPI", null,
                null, null, "M1", null, "PAID", "", 2L);
        RepairRecord unlinkedRepair = new RepairRecord(
                "R1", "H1", null, null, "Pipe Fix", "", 1L, "Plumbing", null, null, null, null, null,
                50000L, 0L, 0L, 50000L, 1L, 2L, 0L, null, "COMPLETED", "u1", 1L);

        long total = ExpenseAggregator.computeDeduplicatedTotalPaise(
                Collections.singletonList(linkedExp),
                Collections.singletonList(maint),
                Collections.singletonList(unlinkedRepair)
        );
        // 120000 (linked maintenance counted once) + 50000 (unlinked repair) = 170000
        assertEquals(170000L, total);
    }
}
