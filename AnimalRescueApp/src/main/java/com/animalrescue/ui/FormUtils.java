package com.animalrescue.ui;

import com.animalrescue.model.Animal;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Window;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Small helpers shared by all screens: reading and checking fields,
 * showing Arabic messages, and setting up tables.
 */
public final class FormUtils {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\- ]{7,30}$");

    private FormUtils() {
    }

    // ------------------------------------------------------------------ layout

    /** Right-to-left layout for the whole window (Arabic). */
    public static void applyArabic(Window window) {
        window.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
    }

    /** Read-only table, one selected row at a time, sortable by clicking a header. */
    public static void setupTable(JTable table, DefaultTableModel model) {
        table.setModel(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
    }

    /** Read-only table model with the given column titles. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // ------------------------------------------------------------- reading fields

    /** Required text (NOT NULL). maxLength = 0 means no limit (TEXT column). */
    public static String required(JTextField field, String label, int maxLength) throws InputException {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new InputException("الحقل \"" + label + "\" مطلوب.", field);
        }
        checkLength(value, field, label, maxLength);
        return value;
    }

    /** Optional text: an empty field becomes NULL. */
    public static String optional(JTextField field, String label, int maxLength) throws InputException {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return null;
        }
        checkLength(value, field, label, maxLength);
        return value;
    }

    /** Required whole number greater than zero (used for IDs). */
    public static int requiredId(JTextField field, String label) throws InputException {
        String value = required(field, label, 0);
        try {
            int n = Integer.parseInt(value);
            if (n <= 0) {
                throw new NumberFormatException();
            }
            return n;
        } catch (NumberFormatException e) {
            throw new InputException("\"" + label + "\" يجب أن يكون رقماً صحيحاً أكبر من صفر.", field);
        }
    }

    /** Optional whole number >= 0: an empty field becomes NULL. */
    public static Integer optionalNonNegativeInt(JTextField field, String label) throws InputException {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            return null;
        }
        try {
            int n = Integer.parseInt(value);
            if (n < 0) {
                throw new NumberFormatException();
            }
            return n;
        } catch (NumberFormatException e) {
            throw new InputException("\"" + label + "\" يجب أن يكون رقماً صحيحاً غير سالب.", field);
        }
    }

    /** Required date picked in a {@link DateField}; never in the future. */
    public static LocalDate requiredDate(DateField field, String label) throws InputException {
        LocalDate date = field.getDate();
        if (date == null) {
            throw new InputException("اختر \"" + label + "\" من التقويم.", field);
        }
        return checkNotFuture(date, field, label);
    }

    /** Required phone number: digits, spaces, + or -, 7 to 30 characters. */
    public static String requiredPhone(JTextField field, String label) throws InputException {
        String value = required(field, label, 30);
        if (!PHONE.matcher(value).matches()) {
            throw new InputException("\"" + label + "\" غير صحيح، استخدم الأرقام فقط.", field);
        }
        return value;
    }

    /** Required e-mail address. */
    public static String requiredEmail(JTextField field, String label) throws InputException {
        String value = required(field, label, 254);
        if (!EMAIL.matcher(value).matches()) {
            throw new InputException("\"" + label + "\" غير صحيح، مثال: name@example.com", field);
        }
        return value;
    }

    /** Optional date picked in a {@link DateField}: an empty field becomes NULL. */
    public static LocalDate optionalDate(DateField field, String label) throws InputException {
        LocalDate date = field.getDate();
        return date == null ? null : checkNotFuture(date, field, label);
    }

    private static LocalDate checkNotFuture(LocalDate date, Component field, String label)
            throws InputException {
        if (date.isAfter(LocalDate.now())) {
            throw new InputException("\"" + label + "\" لا يمكن أن يكون في المستقبل.", field);
        }
        return date;
    }

    /** Required amount greater than zero with at most 2 decimals (NUMERIC(12,2)). */
    public static BigDecimal requiredAmount(JTextField field, String label) throws InputException {
        String value = required(field, label, 0);
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.signum() <= 0 || amount.scale() > 2 || amount.precision() - amount.scale() > 10) {
                throw new NumberFormatException();
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new InputException("\"" + label + "\" يجب أن يكون مبلغاً أكبر من صفر، مثال: 150.50", field);
        }
    }

    /** Optional phone number: an empty field becomes NULL. */
    public static String optionalPhone(JTextField field, String label) throws InputException {
        return field.getText().trim().isEmpty() ? null : requiredPhone(field, label);
    }

    /** Optional e-mail address: an empty field becomes NULL. */
    public static String optionalEmail(JTextField field, String label) throws InputException {
        return field.getText().trim().isEmpty() ? null : requiredEmail(field, label);
    }

    // ------------------------------------------------------------ foreign-key combo boxes

    /**
     * Fills a combo box with rows of another table and returns id -> label,
     * which the screens use to show names instead of numbers in their tables.
     *
     * @param noneLabel when not null, a first choice meaning NULL (id 0)
     */
    public static <T> Map<Integer, String> fillOptions(JComboBox<Option> combo, List<T> rows,
            ToIntFunction<T> idOf, Function<T, String> nameOf, String noneLabel) {
        Map<Integer, String> labels = new HashMap<>();
        DefaultComboBoxModel<Option> model = new DefaultComboBoxModel<>();
        if (noneLabel != null) {
            model.addElement(new Option(0, noneLabel));
        }
        for (T row : rows) {
            int id = idOf.applyAsInt(row);
            String label = id + " - " + nameOf.apply(row);
            labels.put(id, label);
            model.addElement(new Option(id, label));
        }
        combo.setModel(model);
        return labels;
    }

    /** id -> "id - name" for the rows, used to show names in the tables. */
    public static <T> Map<Integer, String> labelsOf(List<T> rows, ToIntFunction<T> idOf,
            Function<T, String> nameOf) {
        Map<Integer, String> labels = new HashMap<>();
        for (T row : rows) {
            int id = idOf.applyAsInt(row);
            labels.put(id, id + " - " + nameOf.apply(row));
        }
        return labels;
    }

    /**
     * Fills the animal combo box with the animals that may be chosen now
     * (e.g. only "متاح للتبني" for adoption). keepId, when not null, is the animal
     * of the record being edited: it is listed too, with its status, even if it
     * may no longer be chosen for a new record.
     */
    public static void fillAnimalOptions(JComboBox<Option> combo, List<Animal> animals,
            Predicate<Animal> eligible, Integer keepId, Function<Animal, String> nameOf) {
        DefaultComboBoxModel<Option> model = new DefaultComboBoxModel<>();
        for (Animal a : animals) {
            boolean kept = keepId != null && a.getAnimalId() == keepId;
            if (eligible.test(a)) {
                model.addElement(new Option(a.getAnimalId(), a.getAnimalId() + " - " + nameOf.apply(a)));
            } else if (kept) {
                model.addElement(new Option(a.getAnimalId(), a.getAnimalId() + " - " + nameOf.apply(a)
                        + " (" + ArabicLabels.toArabic(ArabicLabels.ANIMAL_STATUS, a.getStatus()) + ")"));
            }
        }
        combo.setModel(model);
    }

    /** Required choice in a foreign-key combo box. */
    public static int requiredOption(JComboBox<Option> combo, String label) throws InputException {
        Integer id = optionalOption(combo);
        if (id == null) {
            throw new InputException("اختر \"" + label + "\".", combo);
        }
        return id;
    }

    /** Optional choice: "nothing chosen" becomes NULL. */
    public static Integer optionalOption(JComboBox<Option> combo) {
        Option o = (Option) combo.getSelectedItem();
        return (o == null || o.id() == 0) ? null : o.id();
    }

    /** Selects the choice with this id (or the "nothing" choice for null). */
    public static void selectOption(JComboBox<Option> combo, Integer id) {
        int wanted = id == null ? 0 : id;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id() == wanted) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(combo.getItemCount() > 0 ? 0 : -1);
    }

    /** Label for a foreign key in a table cell. */
    public static String optionLabel(Map<Integer, String> labels, Integer id) {
        if (id == null) {
            return "";
        }
        return labels.getOrDefault(id, String.valueOf(id));
    }

    /** The selected item of a combo box as text. */
    public static String selected(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        return item == null ? null : item.toString();
    }

    /** Text for a field: NULL becomes an empty string. */
    public static String text(Object value) {
        return value == null ? "" : value.toString();
    }

    private static void checkLength(String value, JTextField field, String label, int maxLength)
            throws InputException {
        if (maxLength > 0 && value.length() > maxLength) {
            throw new InputException("\"" + label + "\" يجب ألا يزيد عن " + maxLength + " حرفاً.", field);
        }
    }

    // ----------------------------------------------------------------- messages

    public static void showInputError(Component parent, InputException e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "بيانات غير صحيحة", JOptionPane.WARNING_MESSAGE);
        if (e.getField() != null) {
            e.getField().requestFocusInWindow();
        }
    }

    public static void showDbError(Component parent, String action, SQLException e) {
        JOptionPane.showMessageDialog(parent, action + "\n" + dbErrorText(e), "خطأ", JOptionPane.ERROR_MESSAGE);
    }

    /** An Arabic explanation for the PostgreSQL errors a user can cause, by SQLSTATE. */
    public static String dbErrorText(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.equals("23505")) {
            return "هذا الرقم مستخدم مسبقاً، اختر رقماً آخر.";
        }
        if (state.equals("23503")) {
            return e.getMessage() != null && e.getMessage().contains("is still referenced")
                    ? "لا يمكن الحذف لأن هذا السجل مرتبط بسجلات أخرى (مثل السجلات الطبية أو طلبات التبني)."
                    : "السجل المختار في القائمة غير موجود في قاعدة البيانات.";
        }
        if (state.equals("23514")) {
            return "القيمة المدخلة لا تحقق شروط الجدول (CHECK).";
        }
        if (state.startsWith("08") || state.equals("28P01") || state.equals("3D000")) {
            return "تعذّر الاتصال بقاعدة البيانات. تأكد من تشغيل PostgreSQL ومن الإعدادات في db.properties.\n("
                    + e.getMessage() + ")";
        }
        return e.getMessage();
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "تم", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "تنبيه", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "تأكيد",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
