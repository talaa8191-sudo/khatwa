package app.khatwa;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * الشاشة الرئيسية: قائمة العادات، وزر واحد واضح لإضافة عادة.
 * اضغط على عادة لتعليمها منجزة اليوم، واضغط مرة ثانية للتراجع.
 * زر ⋮ للتعديل والحذف والتذكير اليومي، والضغط المطوّل مع السحب للترتيب.
 *
 * التصميم من عائلة KDE Breeze الداكنة: خلفية #232629،
 * بطاقات #313236، وألوان هوية فيروزية وزرقاء ومرجانية.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF232629;
    private static final int CARD = 0xFF313236;
    private static final int TEXT = 0xFFEFF0F1;
    private static final int MUTED = 0xFFA8ADB3;
    private static final int TEAL = 0xFF00B8A9;

    private static final String[] EMOJIS = {"⭐", "📚", "🏃", "💧", "🧘", "✍️", "🎮", "🌱"};
    private static final int[] COLORS = {
            0xFF00B8A9, 0xFF0077CB, 0xFFFF6B5A, 0xFFF6C453, 0xFF9B7EDE, 0xFF3DDC84
    };

    private HabitStore store;
    private List<Habit> habits;
    private LinearLayout listLayout;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new HabitStore(this);
        habits = store.load();
        // إعادة الجدولة عند كل فتح: تلتقط إذن منبه دقيق مُنح لاحقاً أيضاً.
        Reminders.scheduleAll(this, habits);
        setContentView(buildScreen());
        renderHabits();
    }

    private View buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(20), dp(24), dp(20), dp(20));

        TextView title = text("خطوة 👣", 30, TEXT, true);
        root.addView(title);

        String today = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE d MMMM", new Locale("ar")));
        TextView subtitle = text(today + " — خطوة صغيرة اليوم تكفي", 15, MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(6));
        root.addView(subtitle);

        TextView hint = text("اضغط مطوّلاً واسحب للترتيب · ⋮ للتعديل والحذف والتذكير",
                13, MUTED, false);
        hint.setPadding(0, 0, 0, dp(14));
        root.addView(hint);

        emptyView = text("ما عندك عادات بعد.\nابدأ بأول خطوة 👇", 17, MUTED, false);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(0, dp(48), 0, dp(48));
        root.addView(emptyView);

        ScrollView scroll = new ScrollView(this);
        listLayout = new LinearLayout(this);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listLayout);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        Button add = new Button(this);
        add.setText("+ عادة جديدة");
        add.setTextSize(18);
        add.setTextColor(Color.WHITE);
        add.setTypeface(Typeface.DEFAULT_BOLD);
        add.setBackground(rounded(TEAL, dp(16)));
        add.setOnClickListener(v -> showHabitDialog(null));
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(60));
        addParams.topMargin = dp(16);
        root.addView(add, addParams);
        return root;
    }

    private void renderHabits() {
        listLayout.removeAllViews();
        emptyView.setVisibility(habits.isEmpty() ? View.VISIBLE : View.GONE);
        String today = LocalDate.now().toString();
        for (Habit habit : habits) {
            listLayout.addView(habitCard(habit, today));
        }
    }

    private View habitCard(Habit habit, String today) {
        boolean doneToday = habit.doneDays.contains(today);
        int streak = Streaks.currentStreak(habit.doneDays, LocalDate.now());

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(rounded(CARD, dp(18)));

        // دائرة الإنجاز بلون العادة، تمتلئ بعلامة صح عند الإنجاز
        TextView check = text(doneToday ? "✓" : habit.emoji, 22, Color.WHITE, true);
        check.setGravity(Gravity.CENTER);
        check.setBackground(rounded(doneToday ? habit.color : 0xFF3A3D42, dp(28)));
        card.addView(check, new LinearLayout.LayoutParams(dp(56), dp(56)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(14), 0, dp(14), 0);
        texts.addView(text(habit.name, 19, TEXT, true));
        String streakText = streak == 0
                ? "ابدأ سلسلتك اليوم"
                : "🔥 سلسلة " + streak + (streak == 1 ? " يوم" : " أيام");
        if (ReminderTimes.isEnabled(habit.reminderHour, habit.reminderMinute)) {
            streakText += "  ·  ⏰ " + ReminderTimes.format(
                    habit.reminderHour, habit.reminderMinute);
        }
        texts.addView(text(streakText, 14, MUTED, false));
        card.addView(texts, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // زر خيارات صغير: تعديل أو حذف، بدون ما يلخبط ضغطة الإنجاز
        TextView menu = text("⋮", 24, MUTED, true);
        menu.setGravity(Gravity.CENTER);
        menu.setContentDescription("خيارات عادة " + habit.name);
        menu.setOnClickListener(v -> showOptionsDialog(habit));
        card.addView(menu, new LinearLayout.LayoutParams(dp(44), dp(56)));

        attachDrag(card, habit);
        card.setOnClickListener(v -> {
            if (habit.doneDays.contains(today)) {
                habit.doneDays.remove(today);
            } else {
                habit.doneDays.add(today);
            }
            store.save(habits);
            renderHabits();
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        card.setLayoutParams(params);
        return card;
    }

    /**
     * ترتيب بالسحب: ضغط مطوّل يرفع البطاقة، ثم اسحبها فوق أو تحت.
     *
     * مشكلتان حقيقيتان هنا: القائمة داخل ScrollView يسرق حركة اللمس
     * للتمرير، وإعادة رسم القائمة أثناء السحب تقتل سلسلة اللمس لأن
     * البطاقة التي تحت إصبعك تُستبدل. الحل: نمنع الأب من اعتراض
     * اللمس بعد الضغط المطوّل، ونبدّل مواضع البطاقات الأخرى حول
     * البطاقة المسحوبة نفسها بدون إعادة بنائها، ونحفظ عند الإفلات.
     */
    private void attachDrag(View card, Habit habit) {
        final float[] downY = {0f};
        final boolean[] dragging = {false};
        final int[] startIndex = {-1};
        final int[] dragIndex = {-1};

        card.setOnLongClickListener(v -> {
            if (habits.size() < 2) return false;
            dragging[0] = true;
            startIndex[0] = dragIndex[0] = habits.indexOf(habit);
            if (v.getParent() != null) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            }
            v.setAlpha(0.85f);
            v.setScaleX(1.02f);
            v.setScaleY(1.02f);
            v.setElevation(dp(8));
            return true;
        });

        card.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY[0] = event.getRawY();
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (!dragging[0]) return false;
                    float dy = event.getRawY() - downY[0];
                    int step = v.getHeight() + dp(12);
                    int target = HabitOrder.targetIndex(
                            startIndex[0], dy, step, habits.size());
                    while (dragIndex[0] < target) {
                        swapCard(v, dragIndex[0], dragIndex[0] + 1);
                        dragIndex[0]++;
                    }
                    while (dragIndex[0] > target) {
                        swapCard(v, dragIndex[0], dragIndex[0] - 1);
                        dragIndex[0]--;
                    }
                    // البطاقة تتبع إصبعك، وموضعها في التخطيط يعوّض الخطوات
                    v.setTranslationY(dy - (dragIndex[0] - startIndex[0]) * step);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!dragging[0]) return false;
                    dragging[0] = false;
                    v.setTranslationY(0f);
                    v.setAlpha(1f);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                    v.setElevation(0f);
                    store.save(habits);
                    renderHabits();
                    return true;
                default:
                    return false;
            }
        });
    }

    /** يبدّل البطاقة المسحوبة مع جارتها في البيانات والشاشة معاً. */
    private void swapCard(View dragged, int from, int to) {
        HabitOrder.move(habits, from, to);
        View other = listLayout.getChildAt(to);
        listLayout.removeView(other);
        listLayout.addView(other, from);
        dragged.bringToFront();
    }

    private void showOptionsDialog(Habit habit) {
        String reminderItem = ReminderTimes.isEnabled(
                habit.reminderHour, habit.reminderMinute)
                ? "⏰ التذكير " + ReminderTimes.format(
                        habit.reminderHour, habit.reminderMinute)
                : "⏰ تذكير يومي";
        new AlertDialog.Builder(this)
                .setTitle(habit.emoji + " " + habit.name)
                .setItems(new String[]{"✏️ تعديل", reminderItem, "🗑️ حذف"},
                        (dialog, which) -> {
                            if (which == 0) {
                                showHabitDialog(habit);
                            } else if (which == 1) {
                                showReminderDialog(habit);
                            } else {
                                confirmDelete(habit);
                            }
                        })
                .show();
    }

    /** اختيار وقت التذكير اليومي لعادة، أو إيقافه. */
    private void showReminderDialog(Habit habit) {
        TimePicker picker = new TimePicker(this);
        picker.setIs24HourView(true);
        boolean enabled = ReminderTimes.isEnabled(
                habit.reminderHour, habit.reminderMinute);
        picker.setHour(enabled ? habit.reminderHour : 7);
        picker.setMinute(enabled ? habit.reminderMinute : 0);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("⏰ تذكير «" + habit.name + "»")
                .setMessage("إشعار لطيف كل يوم في ذا الوقت، "
                        + "وما يوصلك إذا أنجزتها قبلها.")
                .setView(picker)
                .setPositiveButton("فعّل التذكير", (dialog, which) -> {
                    habit.reminderHour = picker.getHour();
                    habit.reminderMinute = picker.getMinute();
                    store.save(habits);
                    requestNotificationPermission();
                    Reminders.schedule(this, habit);
                    renderHabits();
                    Toast.makeText(this, "التذكير اليومي "
                            + ReminderTimes.format(habit.reminderHour,
                                    habit.reminderMinute) + " ⏰",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("إلغاء", null);
        if (enabled) {
            builder.setNeutralButton("إيقاف التذكير", (dialog, which) -> {
                habit.reminderHour = -1;
                habit.reminderMinute = -1;
                store.save(habits);
                Reminders.cancel(this, habit.id);
                renderHabits();
            });
        }
        builder.show();
    }

    /** من أندرويد 13 الإشعارات تحتاج إذناً صريحاً، نطلبه عند التفعيل فقط. */
    private void requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void confirmDelete(Habit habit) {
        String message = habit.doneDays.isEmpty()
                ? "تنحذف العادة نهائياً من جهازك."
                : "تنحذف العادة مع " + habit.doneDays.size()
                        + " يوم منجز مسجل لها، نهائياً من جهازك.";
        new AlertDialog.Builder(this)
                .setTitle("حذف «" + habit.name + "»؟")
                .setMessage(message)
                .setPositiveButton("احذف", (dialog, which) -> {
                    Reminders.cancel(this, habit.id);
                    habits.remove(habit);
                    store.save(habits);
                    renderHabits();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    /** حوار واحد للإضافة والتعديل: مرّر null للإضافة، أو العادة لتعديلها. */
    private void showHabitDialog(Habit existing) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        EditText nameInput = new EditText(this);
        nameInput.setHint("اسم العادة، مثل: قراءة ١٠ صفحات");
        if (existing != null) {
            nameInput.setText(existing.name);
            nameInput.setSelection(existing.name.length());
        }
        form.addView(nameInput);

        // اختيار رمز ولون بضغطة واحدة، بدون قوائم معقدة.
        // عند التعديل نبدأ من رمز العادة ولونها الحاليين، لا من الصفر.
        final int[] chosen = {
                existing == null ? 0 : indexOf(EMOJIS, existing.emoji),
                existing == null ? 0 : indexOf(COLORS, existing.color)};
        TextView emojiLabel = text("الرمز: " + EMOJIS[chosen[0]], 16, TEXT, false);
        emojiLabel.setPadding(0, dp(14), 0, dp(6));
        form.addView(emojiLabel);
        LinearLayout emojiRow = new LinearLayout(this);
        for (int i = 0; i < EMOJIS.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(EMOJIS[i]);
            b.setOnClickListener(v -> {
                chosen[0] = index;
                emojiLabel.setText("الرمز: " + EMOJIS[index]);
            });
            emojiRow.addView(b, new LinearLayout.LayoutParams(0, dp(52), 1f));
        }
        form.addView(emojiRow);

        TextView colorLabel = text("اللون", 16, TEXT, false);
        colorLabel.setPadding(0, dp(14), 0, dp(6));
        form.addView(colorLabel);
        LinearLayout colorRow = new LinearLayout(this);
        for (int i = 0; i < COLORS.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setBackground(rounded(COLORS[i], dp(14)));
            b.setOnClickListener(v -> chosen[1] = index);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1f);
            p.setMarginEnd(dp(8));
            colorRow.addView(b, p);
        }
        form.addView(colorRow);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "عادة جديدة" : "تعديل العادة")
                .setView(form)
                .setPositiveButton(existing == null ? "أضف" : "حفظ", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "الاسم ما يصير فاضي",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        habits.add(new Habit(System.currentTimeMillis(), name,
                                EMOJIS[chosen[0]], COLORS[chosen[1]]));
                    } else {
                        // التعديل يمس الاسم والرمز واللون فقط؛
                        // أيام الإنجاز والسلسلة تبقى مثل ما هي.
                        existing.name = name;
                        existing.emoji = EMOJIS[chosen[0]];
                        existing.color = COLORS[chosen[1]];
                    }
                    store.save(habits);
                    renderHabits();
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private int indexOf(String[] values, String wanted) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(wanted)) return i;
        }
        return 0;
    }

    private int indexOf(int[] values, int wanted) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == wanted) return i;
        }
        return 0;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private GradientDrawable rounded(int color, int radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radiusPx);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
