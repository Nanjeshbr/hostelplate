package com.hostelplate.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Util {
    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String timeLeft(long safeUntil) {
        long ms = safeUntil - System.currentTimeMillis();
        if (ms <= 0) return "Expired";
        long mins = ms / 60000;
        return (mins / 60) + "h " + (mins % 60) + "m left";
    }
}
