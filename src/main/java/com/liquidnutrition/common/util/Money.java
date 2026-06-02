package com.liquidnutrition.common.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Tien ich dinh dang tien te VND. */
public final class Money {
    private static final DecimalFormat FMT =
            new DecimalFormat("#,###", new DecimalFormatSymbols(Locale.US));

    private Money() {
    }

    public static String vnd(double amount) {
        return FMT.format(amount) + " VND";
    }
}
