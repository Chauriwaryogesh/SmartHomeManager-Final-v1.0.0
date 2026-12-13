package com.smarthomemanager.app.domain.calculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.smarthomemanager.app.domain.model.RecurrenceFrequency;

import org.junit.Test;

public class RecurrenceEngineTest {

    @Test
    public void deterministicOccurrenceId_preventsDuplicatesForSameDay() {
        long due = 1_750_000_000_000L;
        String id1 = RecurrenceEngine.deterministicOccurrenceId("series-42", due);
        String id2 = RecurrenceEngine.deterministicOccurrenceId("series-42", due + 1000L);
        assertEquals(id1, id2);
    }

    @Test
    public void computeNextOccurrence_advancesProperly() {
        long start = 1_750_000_000_000L;
        assertTrue(RecurrenceEngine.computeNextOccurrence(start, RecurrenceFrequency.DAILY) > start);
        assertTrue(RecurrenceEngine.computeNextOccurrence(start, RecurrenceFrequency.WEEKLY) > start);
        assertTrue(RecurrenceEngine.computeNextOccurrence(start, RecurrenceFrequency.MONTHLY) > start);
    }
}
