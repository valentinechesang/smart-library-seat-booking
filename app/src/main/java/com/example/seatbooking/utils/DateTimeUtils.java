package com.example.seatbooking.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DateTimeUtils {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public static String formatDate(long timeMs) {
        return DATE_FORMAT.format(new Date(timeMs));
    }

    public static String formatTime(long timeMs) {
        return TIME_FORMAT.format(new Date(timeMs));
    }

    public static String formatDateTime(long timeMs) {
        return DATE_TIME_FORMAT.format(new Date(timeMs));
    }

    public static String formatTimeSlot(long startMs, long endMs) {
        return TIME_FORMAT.format(new Date(startMs)) + " - " + TIME_FORMAT.format(new Date(endMs));
    }

    public static String getRemainingTimeText(long endTimeMs) {
        long remainingMs = endTimeMs - System.currentTimeMillis();
        if (remainingMs <= 0) {
            return "Expired";
        }
        long minutes = (remainingMs / (1000 * 60)) % 60;
        long hours = remainingMs / (1000 * 60 * 60);
        if (hours > 0) {
            return hours + "h " + minutes + "m remaining";
        } else {
            return minutes + " mins remaining";
        }
    }
}
