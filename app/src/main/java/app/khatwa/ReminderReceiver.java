package app.khatwa;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.time.LocalDate;
import java.util.List;

/**
 * يستقبل منبه التذكير: يرسل إشعاراً لطيفاً إن لم تُنجز العادة اليوم،
 * ثم يجدول تذكير الغد دائماً حتى لا تنقطع السلسلة بعد أول مرة.
 */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        long habitId = intent.getLongExtra(Reminders.EXTRA_HABIT_ID, -1L);
        List<Habit> habits = new HabitStore(context).load();
        for (Habit habit : habits) {
            if (habit.id != habitId) continue;
            boolean doneToday = habit.doneDays.contains(LocalDate.now().toString());
            if (!doneToday && ReminderTimes.isEnabled(
                    habit.reminderHour, habit.reminderMinute)) {
                notifyHabit(context, habit);
            }
            // الغد يأتي سواء أنجزت اليوم أم لا.
            Reminders.schedule(context, habit);
            return;
        }
    }

    private void notifyHabit(Context context, Habit habit) {
        Reminders.ensureChannel(context);
        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent tap = PendingIntent.getActivity(context,
                (int) (habit.id ^ (habit.id >>> 32)), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(context, Reminders.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(habit.emoji + " " + habit.name)
                .setContentText("خطوة صغيرة اليوم تكفي 👣")
                .setContentIntent(tap)
                .setAutoCancel(true)
                .build();
        context.getSystemService(NotificationManager.class)
                .notify((int) (habit.id ^ (habit.id >>> 32)), notification);
    }
}
