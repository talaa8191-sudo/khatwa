package com.abdulrhman.khatwa;

import java.time.LocalDate;
import java.util.Set;

/** اختبارات سلسلة الأيام، تُشغَّل على JVM مباشرة. */
public class StreaksTest {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 12, 12);
        check(0, Streaks.currentStreak(Set.of(), today), "فارغ");
        check(1, Streaks.currentStreak(Set.of("2026-12-12"), today), "اليوم فقط");
        // اليوم لم يُنجز بعد: السلسلة من أمس لا تنكسر
        check(3, Streaks.currentStreak(
                Set.of("2026-12-09", "2026-12-10", "2026-12-11"), today), "حتى أمس");
        check(4, Streaks.currentStreak(Set.of(
                "2026-12-09", "2026-12-10", "2026-12-11", "2026-12-12"), today), "متصلة");
        check(1, Streaks.currentStreak(
                Set.of("2026-12-08", "2026-12-12"), today), "فجوة تكسر");
        check(0, Streaks.currentStreak(Set.of("2026-12-08"), today), "قديمة");
        System.out.println("StreaksTest: كل الاختبارات نجحت ✓");
    }

    private static void check(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": توقعت " + expected + " وجاء " + actual);
        }
    }
}
