package com.liquidnutrition.common.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Tien ich parse/format ngay theo dinh dang dd/MM/yyyy. */
public final class DateUtil {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateUtil() {
    }

    /** Parse chuoi dd/MM/yyyy -> java.sql.Date. Nem IllegalArgumentException neu sai dinh dang. */
    public static Date parse(String text) {
        try {
            return Date.valueOf(LocalDate.parse(text.trim(), FMT));
        } catch (Exception e) {
            throw new IllegalArgumentException("Ngay phai theo dinh dang dd/MM/yyyy");
        }
    }

    public static String format(java.util.Date date) {
        if (date == null) return "";
        return FMT.format(((java.sql.Date) new java.sql.Date(date.getTime())).toLocalDate());
    }
}
