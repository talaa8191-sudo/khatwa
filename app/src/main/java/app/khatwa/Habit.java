package app.khatwa;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * عادة واحدة: اسم، رمز تعبيري، لون، ومجموعة الأيام المنجزة.
 * الأيام تُحفظ كنصوص ISO مثل "2026-12-12" حتى تبقى القراءة والتصدير سهلة.
 */
public class Habit {
    public final long id;
    public String name;
    public String emoji;
    public int color;
    // وقت التذكير اليومي؛ -1 يعني لا تذكير لهذه العادة.
    public int reminderHour = -1;
    public int reminderMinute = -1;
    public final Set<String> doneDays = new LinkedHashSet<>();

    public Habit(long id, String name, String emoji, int color) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.color = color;
    }
}
