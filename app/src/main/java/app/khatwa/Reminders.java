package app.khatwa;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.time.LocalDateTime;
import java.util.List;

/**
 * جدولة تذكيرات العادات محلياً بـ AlarmManager، بدون إنترنت.
 *
 * مشكلة حقيقية: من أندرويد 12 المنبه الدقيق يحتاج إذناً خاصاً،
 * وبدونه يرمي setExact استثناءً. الحل: نسأل canScheduleExactAlarms
 * أولاً، فإن لم يُمنح نجدول منبهاً تقريبياً يصل قريباً من الوقت
 * بدل أن ينهار التطبيق أو يختفي التذكير بصمت.
 */
public final class Reminders {

    public static final String CHANNEL_ID = "khatwa-reminders";
    public static final String EXTRA_HABIT_ID = "habit_id";

    private Reminders() {}

    public static void ensureChannel(Context context) {
        NotificationManager manager =
                context.getSystemService(NotificationManager.class);
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "تذكيرات العادات",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("تذكير يومي لطيف بكل عادة في وقتها");
            manager.createNotificationChannel(channel);
        }
    }

    /** يجدول تذكير عادة واحدة، أو يلغيه إن كان موقوفاً عندها. */
    public static void schedule(Context context, Habit habit) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        PendingIntent pending = pendingIntent(context, habit.id);
        long trigger = ReminderTimes.nextTriggerMillis(
                LocalDateTime.now(), habit.reminderHour, habit.reminderMinute);
        if (trigger < 0) {
            alarms.cancel(pending);
            return;
        }
        ensureChannel(context);
        if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, trigger, pending);
        } else {
            // بدون إذن المنبه الدقيق: تقريبي قريب من الوقت خير من لا شيء.
            alarms.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, trigger, pending);
        }
    }

    public static void cancel(Context context, long habitId) {
        context.getSystemService(AlarmManager.class)
                .cancel(pendingIntent(context, habitId));
    }

    /** إعادة جدولة الكل: عند فتح التطبيق وبعد إعادة تشغيل الجهاز. */
    public static void scheduleAll(Context context, List<Habit> habits) {
        for (Habit habit : habits) {
            schedule(context, habit);
        }
    }

    private static PendingIntent pendingIntent(Context context, long habitId) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_HABIT_ID, habitId);
        // رقم طلب مختلف لكل عادة حتى لا يلغي تذكيرٌ تذكيرَ غيره.
        int requestCode = (int) (habitId ^ (habitId >>> 32));
        return PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
