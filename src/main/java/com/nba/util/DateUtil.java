package com.nba.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtil {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DateUtil() {
    }

    public static LocalDate parseDisplayDate(String date) {
        try {
            return LocalDate.parse(date.trim(), DISPLAY);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Use DD/MM/YYYY (e.g. 22/10/2024).", e
            );
        }
    }

    public static String formatDisplayDate(LocalDate date) {
        return date.format(DISPLAY);
    }

    public static boolean isOnOrBefore(String gameDate, String endDate) {
        return !parseDisplayDate(gameDate).isAfter(parseDisplayDate(endDate));
    }
}
