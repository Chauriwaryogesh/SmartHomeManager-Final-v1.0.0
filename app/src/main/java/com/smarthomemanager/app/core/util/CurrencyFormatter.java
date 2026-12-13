package com.smarthomemanager.app.core.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyFormatter {

    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private CurrencyFormatter() {
    }

    public static String formatPaise(long paise) {
        double rupees = paise / 100.0;
        NumberFormat nf = NumberFormat.getCurrencyInstance(INDIA_LOCALE);
        return nf.format(rupees);
    }

    public static long rupeesToPaise(String input) {
        if (input == null || input.trim().isEmpty()) return 0L;
        try {
            double val = Double.parseDouble(input.trim());
            return Math.round(val * 100.0);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
