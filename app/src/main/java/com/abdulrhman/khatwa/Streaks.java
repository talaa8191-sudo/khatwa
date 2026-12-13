package com.abdulrhman.khatwa;

import java.time.LocalDate;
import java.util.Set;

/**
 * حساب سلسلة الأيام المتتالية (streak).
 *
 * قاعدة مهمة اكتشفناها في اليوم الأول: إذا لم تُنجز عادة اليوم بعد،
 * فالسلسلة لا تنكسر فوراً؛ اليوم لم ينتهِ. نبدأ العد من اليوم إن
 * كان منجزاً، وإلا من أمس، ونمشي للخلف ما دامت الأيام متصلة.
 */
public final class Streaks {
    private Streaks() {}

    public static int currentStreak(Set<String> doneDays, LocalDate today) {
        LocalDate cursor = doneDays.contains(today.toString())
                ? today
                : today.minusDays(1);
        int streak = 0;
        while (doneDays.contains(cursor.toString())) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }
}
