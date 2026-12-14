package com.animalrescue.ui;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The database stores the English values required by the CHECK constraints
 * ('Male', 'Available', ...). The screens show Arabic words instead.
 * This class converts between the two.
 */
public final class ArabicLabels {

    /** Shown in the sex combo box when the sex is not recorded (NULL). */
    public static final String NOT_SET = "غير محدد";

    /** animal.sex: DB value -> Arabic label */
    public static final Map<String, String> SEX = new LinkedHashMap<>();

    /** animal.status: DB value -> Arabic label */
    public static final Map<String, String> ANIMAL_STATUS = new LinkedHashMap<>();

    /** adoption_application.status: DB value -> Arabic label */
    public static final Map<String, String> APPLICATION_STATUS = new LinkedHashMap<>();

    /** donation.donation_type: DB value -> Arabic label */
    public static final Map<String, String> DONATION_TYPE = new LinkedHashMap<>();

    static {
        APPLICATION_STATUS.put("Pending", "قيد الانتظار");
        APPLICATION_STATUS.put("Approved", "مقبول");
        APPLICATION_STATUS.put("Rejected", "مرفوض");
        APPLICATION_STATUS.put("Completed", "مكتمل");
        APPLICATION_STATUS.put("Cancelled", "ملغى");

        DONATION_TYPE.put("Cash", "نقدي");
        DONATION_TYPE.put("Food", "طعام");
        DONATION_TYPE.put("Medicine", "أدوية");
        DONATION_TYPE.put("Supplies", "مستلزمات");
        DONATION_TYPE.put("Other", "أخرى");

        SEX.put("Male", "ذكر");
        SEX.put("Female", "أنثى");
        SEX.put("Unknown", "غير معروف");

        ANIMAL_STATUS.put("Available", "متاح للتبني");
        ANIMAL_STATUS.put("Under Treatment", "تحت العلاج");
        ANIMAL_STATUS.put("In Foster Care", "في رعاية مؤقتة");
        ANIMAL_STATUS.put("Adopted", "تم تبنيه");
        ANIMAL_STATUS.put("Released", "تم إطلاقه");
    }

    private ArabicLabels() {
    }

    /** English DB value -> Arabic label (NULL -> "غير محدد"). */
    public static String toArabic(Map<String, String> map, String dbValue) {
        if (dbValue == null) {
            return NOT_SET;
        }
        return map.getOrDefault(dbValue, dbValue);
    }

    /** Arabic label -> English DB value ("غير محدد" -> null). */
    public static String toDb(Map<String, String> map, String arabic) {
        if (arabic == null || NOT_SET.equals(arabic)) {
            return null;
        }
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (e.getValue().equals(arabic)) {
                return e.getKey();
            }
        }
        return arabic;
    }
}
