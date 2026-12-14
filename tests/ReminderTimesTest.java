package app.khatwa;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** اختبارات وقت التذكير القادم، تُشغَّل على JVM مباشرة. */
public class ReminderTimesTest {
    public static void main(String[] args) {
        LocalDateTime morning = LocalDateTime.of(2026, 12, 14, 6, 0);
        // وقت لاحق اليوم: التذكير اليوم
        check(at(2026, 12, 14, 7, 30),
                ReminderTimes.nextTriggerMillis(morning, 7, 30), "لاحق اليوم");
        // وقت مرّ اليوم: التذكير غداً لا في الماضي
        check(at(2026, 12, 15, 5, 0),
                ReminderTimes.nextTriggerMillis(morning, 5, 0), "مرّ اليوم");
        // الوقت يساوي الآن بالضبط: غداً، حتى لا ينطلق فوراً
        check(at(2026, 12, 15, 6, 0),
                ReminderTimes.nextTriggerMillis(morning, 6, 0), "يساوي الآن");
        // منتصف الليل وآخر دقيقة في اليوم
        check(at(2026, 12, 15, 0, 0),
                ReminderTimes.nextTriggerMillis(morning, 0, 0), "منتصف الليل");
        check(at(2026, 12, 14, 23, 59),
                ReminderTimes.nextTriggerMillis(morning, 23, 59), "آخر دقيقة");
        // موقوف أو قيم خارج النطاق
        check(-1L, ReminderTimes.nextTriggerMillis(morning, -1, -1), "موقوف");
        check(-1L, ReminderTimes.nextTriggerMillis(morning, 24, 0), "ساعة خاطئة");
        check(-1L, ReminderTimes.nextTriggerMillis(morning, 7, 60), "دقيقة خاطئة");
        if (!"07:05".equals(ReminderTimes.format(7, 5))) {
            throw new AssertionError("تنسيق الوقت");
        }
        System.out.println("ReminderTimesTest: كل الاختبارات نجحت ✓");
    }

    private static long at(int y, int mo, int d, int h, int mi) {
        return LocalDateTime.of(y, mo, d, h, mi)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static void check(long expected, long actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": توقعت " + expected + " وجاء " + actual);
        }
    }
}
