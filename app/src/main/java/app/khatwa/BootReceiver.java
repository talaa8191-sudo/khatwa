package app.khatwa;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * المنبهات تموت مع إعادة تشغيل الجهاز، فنعيد جدولتها كلها عند الإقلاع.
 * بدون ذا يشتغل التذكير يوماً واحداً ثم يختفي بصمت.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Reminders.scheduleAll(context, new HabitStore(context).load());
        }
    }
}
