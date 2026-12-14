package app.khatwa;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * منطق وقت التذكير اليومي، منفصل عن أندرويد حتى يُختبر على JVM.
 * القاعدة: التذكير القادم اليوم إن كان وقته لم يمر بعد، وإلا غداً.
 */
public final class ReminderTimes {

    private ReminderTimes() {}

    public static boolean isEnabled(int hour, int minute) {
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }

    /** لحظة التذكير القادم بالملي ثانية، أو -1 إن كان التذكير موقوفاً. */
    public static long nextTriggerMillis(LocalDateTime now, int hour, int minute) {
        if (!isEnabled(hour, minute)) return -1L;
        LocalDateTime next = now.toLocalDate().atTime(hour, minute);
        // وقت اليوم مرّ أو يساوي الآن؟ التذكير القادم غداً، لا في الماضي.
        if (!next.isAfter(now)) {
            next = next.plusDays(1);
        }
        return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /** عرض الوقت بصيغة 07:30 ثابتة الخانات. */
    public static String format(int hour, int minute) {
        return String.format(java.util.Locale.US, "%02d:%02d", hour, minute);
    }
}
