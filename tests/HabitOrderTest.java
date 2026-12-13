package com.abdulrhman.khatwa;

import java.util.ArrayList;
import java.util.List;

/** اختبارات ترتيب العادات بالسحب، تُشغَّل على JVM مباشرة. */
public class HabitOrderTest {
    public static void main(String[] args) {
        checkMove(List.of("ب", "ج", "أ", "د"), 0, 2, "نقل للأسفل يُزيح ما بينهما");
        checkMove(List.of("د", "أ", "ب", "ج"), 3, 0, "نقل للأعلى يُزيح ما بينهما");
        checkMove(List.of("أ", "ب", "ج", "د"), 1, 1, "نفس الموضع لا يغير شيئاً");
        checkMove(List.of("ب", "ج", "د", "أ"), 0, 3, "الأول إلى الأخير");

        List<String> items = new ArrayList<>(List.of("أ", "ب"));
        if (HabitOrder.move(items, 0, 5) || HabitOrder.move(items, -1, 0)) {
            throw new AssertionError("موضع خارج القائمة لازم يُرفض");
        }
        if (!items.equals(List.of("أ", "ب"))) {
            throw new AssertionError("الرفض لا يغير القائمة");
        }

        // السحب: نصف خطوة يكفي للانتقال، ونتوقف عند أول القائمة وآخرها
        check(2, HabitOrder.targetIndex(1, 60f, 100, 4), "سحب للأسفل");
        check(0, HabitOrder.targetIndex(1, -60f, 100, 4), "سحب للأعلى");
        check(1, HabitOrder.targetIndex(1, 40f, 100, 4), "سحب قصير يبقى");
        check(3, HabitOrder.targetIndex(1, 9999f, 100, 4), "لا يتجاوز الأخير");
        check(0, HabitOrder.targetIndex(1, -9999f, 100, 4), "لا يتجاوز الأول");
        System.out.println("HabitOrderTest: كل الاختبارات نجحت ✓");
    }

    private static void checkMove(List<String> expected, int from, int to, String label) {
        List<String> items = new ArrayList<>(List.of("أ", "ب", "ج", "د"));
        if (!HabitOrder.move(items, from, to) || !items.equals(expected)) {
            throw new AssertionError(label + ": توقعت " + expected + " وجاء " + items);
        }
    }

    private static void check(int expected, int actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": توقعت " + expected + " وجاء " + actual);
        }
    }
}
