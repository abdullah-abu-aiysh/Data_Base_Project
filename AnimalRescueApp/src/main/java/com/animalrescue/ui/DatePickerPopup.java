package com.animalrescue.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

/**
 * The small Arabic calendar shown by {@link DateField}: month and year at the
 * top, the days of the month below (week starts on Saturday), and the buttons
 * "اليوم" and "مسح". Clicking a day picks it.
 *
 * Days after the maximum date (today) or before the minimum date are greyed out.
 */
public class DatePickerPopup extends JPanel {

    static final String[] MONTHS = {
        "كانون الثاني (1)", "شباط (2)", "آذار (3)", "نيسان (4)", "أيار (5)", "حزيران (6)",
        "تموز (7)", "آب (8)", "أيلول (9)", "تشرين الأول (10)", "تشرين الثاني (11)", "كانون الأول (12)"
    };
    private static final String[] DAY_NAMES = {"سبت", "أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة"};
    private static final int FIRST_YEAR = 1990;

    private static final Color GREEN = new Color(46, 125, 50);
    private static final Color LIGHT_GREEN = new Color(200, 230, 201);
    private static final Color FRIDAY = new Color(245, 245, 245);

    private final LocalDate selected;
    private final LocalDate min;
    private final LocalDate max;
    private final Consumer<Optional<LocalDate>> onPick;

    private final JComboBox<String> cmbMonth = new JComboBox<>(MONTHS);
    private final JSpinner spnYear;
    // right-to-left: "previous" is on the right and points right, "next" on the left points left
    private final JButton btnPrev = smallButton(new ArrowIcon(true), "الشهر السابق");
    private final JButton btnNext = smallButton(new ArrowIcon(false), "الشهر التالي");
    private final JPanel days = new JPanel(new GridLayout(0, 7, 2, 2));

    private YearMonth shown;
    private boolean updating;

    /**
     * @param selected the current date of the field (may be null)
     * @param min      first day that can be picked (may be null)
     * @param max      last day that can be picked
     * @param optional shows the "مسح" button
     * @param onPick   receives the picked day, or an empty Optional for "مسح"
     */
    public DatePickerPopup(LocalDate selected, LocalDate min, LocalDate max, boolean optional,
                           Consumer<Optional<LocalDate>> onPick) {
        super(new BorderLayout(0, 6));
        this.selected = selected;
        this.min = min;
        this.max = max;
        this.onPick = onPick;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(Color.WHITE);

        LocalDate start = selected != null ? selected : (min != null && min.isAfter(max) ? min : max);
        shown = YearMonth.from(start);

        spnYear = new JSpinner(new SpinnerNumberModel(shown.getYear(), FIRST_YEAR, max.getYear(), 1));
        spnYear.setEditor(new JSpinner.NumberEditor(spnYear, "#"));
        spnYear.setPreferredSize(new Dimension(75, spnYear.getPreferredSize().height));

        btnPrev.addActionListener(e -> show(shown.minusMonths(1)));
        btnNext.addActionListener(e -> show(shown.plusMonths(1)));
        cmbMonth.addActionListener(e -> {
            if (!updating) {
                show(YearMonth.of(shown.getYear(), cmbMonth.getSelectedIndex() + 1));
            }
        });
        spnYear.addChangeListener(e -> {
            if (!updating) {
                show(YearMonth.of((Integer) spnYear.getValue(), shown.getMonthValue()));
            }
        });

        JPanel header = new JPanel(new BorderLayout(6, 0));
        header.setOpaque(false);
        JPanel monthYear = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        monthYear.setOpaque(false);
        monthYear.add(cmbMonth);
        monthYear.add(spnYear);
        header.add(btnPrev, BorderLayout.LINE_START);
        header.add(monthYear, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.LINE_END);

        days.setOpaque(false);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        footer.setOpaque(false);
        JButton btnToday = new JButton("اليوم");
        btnToday.setToolTipText(LocalDate.now().toString());
        btnToday.addActionListener(e -> pick(LocalDate.now()));
        btnToday.setEnabled(allowed(LocalDate.now()));
        footer.add(btnToday);
        if (optional) {
            JButton btnClear = new JButton("مسح");
            btnClear.addActionListener(e -> onPick.accept(Optional.empty()));
            footer.add(btnClear);
        }

        add(header, BorderLayout.NORTH);
        add(days, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        // keyboard: Page Up / Page Down change the month
        bindKey("PAGE_UP", () -> show(shown.minusMonths(1)));
        bindKey("PAGE_DOWN", () -> show(shown.plusMonths(1)));

        show(shown);
    }

    /** Draws the days of a month. */
    private void show(YearMonth month) {
        YearMonth first = YearMonth.of(FIRST_YEAR, 1);
        YearMonth last = YearMonth.from(max);
        if (month.isBefore(first)) {
            month = first;
        }
        if (month.isAfter(last)) {
            month = last;
        }
        shown = month;

        updating = true;
        cmbMonth.setSelectedIndex(month.getMonthValue() - 1);
        spnYear.setValue(month.getYear());
        updating = false;
        btnPrev.setEnabled(month.isAfter(first));
        btnNext.setEnabled(month.isBefore(last));

        days.removeAll();
        for (int i = 0; i < 7; i++) {
            JLabel name = new JLabel(DAY_NAMES[i], SwingConstants.CENTER);
            name.setFont(name.getFont().deriveFont(Font.BOLD, 12f));
            name.setForeground(GREEN);
            days.add(name);
        }
        // Saturday = column 0
        int blanks = (month.atDay(1).getDayOfWeek().getValue() - DayOfWeek.SATURDAY.getValue() + 7) % 7;
        for (int i = 0; i < blanks; i++) {
            days.add(new JLabel());
        }
        for (int d = 1; d <= month.lengthOfMonth(); d++) {
            days.add(dayCell(month.atDay(d)));
        }
        int cells = blanks + month.lengthOfMonth();
        for (int i = cells; i < 42; i++) {        // always 6 rows, so the popup keeps its size
            days.add(new JLabel(" "));
        }
        days.applyComponentOrientation(getComponentOrientation());
        days.revalidate();
        days.repaint();
    }

    private JLabel dayCell(LocalDate day) {
        JLabel cell = new JLabel(String.valueOf(day.getDayOfMonth()), SwingConstants.CENTER);
        cell.setOpaque(true);
        cell.setPreferredSize(new Dimension(38, 28));
        boolean ok = allowed(day);
        boolean isSelected = day.equals(selected);
        boolean isToday = day.equals(LocalDate.now());
        Color normal = day.getDayOfWeek() == DayOfWeek.FRIDAY ? FRIDAY : Color.WHITE;

        if (isSelected) {
            cell.setBackground(GREEN);
            cell.setForeground(Color.WHITE);
            cell.setFont(cell.getFont().deriveFont(Font.BOLD));
        } else {
            cell.setBackground(normal);
            cell.setForeground(ok ? Color.BLACK : new Color(190, 190, 190));
        }
        if (isToday) {
            cell.setBorder(BorderFactory.createLineBorder(GREEN, 2));
            cell.setToolTipText("اليوم");
        }
        if (ok) {
            cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cell.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!isSelected) {
                        cell.setBackground(LIGHT_GREEN);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!isSelected) {
                        cell.setBackground(normal);
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    pick(day);
                }
            });
        }
        return cell;
    }

    private boolean allowed(LocalDate day) {
        return !day.isAfter(max) && (min == null || !day.isBefore(min));
    }

    private void pick(LocalDate day) {
        if (allowed(day)) {
            onPick.accept(Optional.of(day));
        }
    }

    private void bindKey(String key, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getActionMap().put(key, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
    }

    private static JButton smallButton(javax.swing.Icon icon, String tip) {
        JButton b = new JButton(icon);
        b.setToolTipText(tip);
        b.setMargin(new Insets(2, 8, 2, 8));
        b.setFocusable(false);
        return b;
    }

    /** A small triangle drawn in code (the arrow characters are missing in some fonts). */
    private static final class ArrowIcon implements javax.swing.Icon {
        private final boolean pointsRight;

        ArrowIcon(boolean pointsRight) {
            this.pointsRight = pointsRight;
        }

        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isEnabled() ? GREEN : Color.LIGHT_GRAY);
            int[] xs = pointsRight ? new int[]{x + 3, x + 9, x + 3} : new int[]{x + 9, x + 3, x + 9};
            g2.fillPolygon(xs, new int[]{y + 2, y + 7, y + 12}, 3);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 12;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }

    /** The month currently drawn (used by the tests). */
    YearMonth shownMonth() {
        return shown;
    }
}
