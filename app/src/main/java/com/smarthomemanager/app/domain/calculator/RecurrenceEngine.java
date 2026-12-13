package com.smarthomemanager.app.domain.calculator;

import com.smarthomemanager.app.domain.model.RecurrenceFrequency;

import java.util.Calendar;

public final class RecurrenceEngine {

    private RecurrenceEngine() {
    }

    public static long computeNextOccurrence(long currentMillis, RecurrenceFrequency frequency) {
        if (frequency == null || frequency == RecurrenceFrequency.NONE) {
            return 0L;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(currentMillis);
        switch (frequency) {
            case DAILY:
                cal.add(Calendar.DAY_OF_YEAR, 1);
                break;
            case WEEKLY:
                cal.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case MONTHLY:
                cal.add(Calendar.MONTH, 1);
                break;
            case QUARTERLY:
                cal.add(Calendar.MONTH, 3);
                break;
            case YEARLY:
                cal.add(Calendar.YEAR, 1);
                break;
            default:
                return 0L;
        }
        return cal.getTimeInMillis();
    }

    /**
     * Deterministic occurrence ID prevents duplicate recurring tasks during offline/online sync.
     */
    public static String deterministicOccurrenceId(String seriesId, long dueDateMillis) {
        long epochDay = dueDateMillis / (24L * 60L * 60L * 1000L);
        return seriesId + "_day_" + epochDay;
    }
}
