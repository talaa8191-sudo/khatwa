package com.abdulrhman.khatwa;

import java.util.List;

/**
 * منطق ترتيب العادات بالسحب، منفصل عن الواجهة حتى يُختبر على JVM.
 *
 * القاعدة: نقل عنصر من موضع لآخر يُزيح ما بينهما خطوة واحدة،
 * ولا يبدّل عنصرين فقط؛ كذا ترتيب بقية العادات يبقى مثل ما هو.
 * أي موضع خارج القائمة يُرفض بهدوء بدل أن ينهار التطبيق.
 */
public final class HabitOrder {
    private HabitOrder() {}

    /** ينقل العنصر من {@code from} إلى {@code to}. يرجع false لو الموضع غير صالح. */
    public static <T> boolean move(List<T> items, int from, int to) {
        if (from < 0 || from >= items.size() || to < 0 || to >= items.size()) {
            return false;
        }
        if (from == to) return true;
        T item = items.remove(from);
        items.add(to, item);
        return true;
    }

    /** الموضع المستهدف أثناء السحب: كل خطوة كاملة بارتفاع بطاقة تنقل موضعاً واحداً. */
    public static int targetIndex(int startIndex, float dragPx, int stepPx, int size) {
        if (stepPx <= 0 || size <= 0) return startIndex;
        int target = startIndex + Math.round(dragPx / stepPx);
        return Math.max(0, Math.min(size - 1, target));
    }
}
