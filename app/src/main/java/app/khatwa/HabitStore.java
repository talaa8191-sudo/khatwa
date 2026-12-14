package app.khatwa;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * تخزين محلي بسيط في SharedPreferences بصيغة JSON.
 * لا خادم ولا حسابات: بياناتك على جهازك فقط.
 */
public class HabitStore {
    private static final String PREFS = "khatwa";
    private static final String KEY_HABITS = "habits_json";

    private final SharedPreferences prefs;

    public HabitStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<Habit> load() {
        List<Habit> habits = new ArrayList<>();
        String json = prefs.getString(KEY_HABITS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Habit habit = new Habit(
                        obj.getLong("id"),
                        obj.getString("name"),
                        obj.optString("emoji", "⭐"),
                        obj.optInt("color", 0xFF00B8A9));
                habit.reminderHour = obj.optInt("reminderHour", -1);
                habit.reminderMinute = obj.optInt("reminderMinute", -1);
                JSONArray days = obj.optJSONArray("doneDays");
                if (days != null) {
                    for (int d = 0; d < days.length(); d++) {
                        habit.doneDays.add(days.getString(d));
                    }
                }
                habits.add(habit);
            }
        } catch (JSONException ignored) {
            // بيانات تالفة؟ نبدأ من قائمة فارغة بدل أن ينهار التطبيق.
        }
        return habits;
    }

    public void save(List<Habit> habits) {
        JSONArray array = new JSONArray();
        try {
            for (Habit habit : habits) {
                JSONObject obj = new JSONObject();
                obj.put("id", habit.id);
                obj.put("name", habit.name);
                obj.put("emoji", habit.emoji);
                obj.put("color", habit.color);
                obj.put("reminderHour", habit.reminderHour);
                obj.put("reminderMinute", habit.reminderMinute);
                obj.put("doneDays", new JSONArray(habit.doneDays));
                array.put(obj);
            }
        } catch (JSONException ignored) {
            return;
        }
        prefs.edit().putString(KEY_HABITS, array.toString()).apply();
    }
}
