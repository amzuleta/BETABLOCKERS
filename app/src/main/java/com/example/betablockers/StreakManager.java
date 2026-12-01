package com.example.betablockers;

import java.util.TimeZone;

public final class StreakManager {

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private StreakManager() {}

    public static long epochDay(long millis) {
        long local = millis + TimeZone.getDefault().getOffset(millis);
        return Math.floorDiv(local, DAY_MS);
    }

    public static long today() {
        return epochDay(System.currentTimeMillis());
    }

    public static boolean recordReading(User user, long day) {
        if (user.lastReadDay == day && user.streak > 0) {
            return false; // already counted today
        }
        if (user.lastReadDay == day - 1 && user.streak > 0) {
            user.streak += 1;
        } else {
            user.streak = 1;
        }
        user.lastReadDay = day;
        return true;
    }

    public static int currentStreak(User user, long today) {
        if (user == null || user.streak <= 0) return 0;
        return (user.lastReadDay >= today - 1) ? user.streak : 0;
    }

    public static void recordReadingToday(AppDatabase db, String username) {
        User user = db.userDao().findByUsername(username);
        if (user != null && recordReading(user, today())) {
            db.userDao().update(user);
        }
    }
}
