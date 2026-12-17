package com.animalrescue.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * A date field for the forms: the date cannot be typed, it is picked from a
 * small Arabic calendar ({@link DatePickerPopup}) that opens when the user
 * clicks the field or the calendar button.
 *
 * It is a normal JavaBean, so it can be dropped on a form in the NetBeans
 * GUI Builder. Properties:
 *  - optional : shows a "مسح" button so the date can be left empty (NULL)
 *  - date     : the chosen date, or null
 *
 * Future dates are not allowed (all dates in this system are past events);
 * a minimum date can be set, e.g. an end date not before the start date.
 */
public class DateField extends JPanel {

    private static final Color PLACEHOLDER = new Color(150, 150, 150);

    private final JTextField display;
    private final JButton btnPick;
    private final JButton btnClear;

    private LocalDate date;
    private LocalDate minDate;
    private boolean optional;

    public DateField() {
        super(new BorderLayout(4, 0));
        setOpaque(false);

        display = new JTextField(12) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {          // grey hint when no date is chosen
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(PLACEHOLDER);
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    String hint = "اضغط لاختيار التاريخ";
                    int y = in.top + (getHeight() - in.top - in.bottom
                            + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
                    int x = getComponentOrientation().isLeftToRight()
                            ? in.left + 2
                            : getWidth() - in.right - 2 - g2.getFontMetrics().stringWidth(hint);
                    g2.drawString(hint, x, y);
                    g2.dispose();
                }
            }
        };
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        display.setHorizontalAlignment(JTextField.CENTER);
        display.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) {
                    openPicker();
                }
            }
        });
        display.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_DOWN) {
                    openPicker();
                    e.consume();
                } else if (optional && (k == KeyEvent.VK_DELETE || k == KeyEvent.VK_BACK_SPACE)) {
                    setDate(null);
                }
            }
        });

        btnPick = new JButton(new CalendarIcon());
        btnPick.setToolTipText("اختيار التاريخ من التقويم");
        btnPick.setMargin(new Insets(2, 6, 2, 6));
        btnPick.setFocusable(false);
        btnPick.addActionListener(e -> openPicker());

        btnClear = new JButton("مسح");
        btnClear.setToolTipText("ترك التاريخ فارغاً");
        btnClear.setMargin(new Insets(2, 6, 2, 6));
        btnClear.setFocusable(false);
        btnClear.setVisible(false);
        btnClear.addActionListener(e -> setDate(null));

        JPanel buttons = new JPanel(new BorderLayout(4, 0));
        buttons.setOpaque(false);
        buttons.add(btnPick, BorderLayout.LINE_START);
        buttons.add(btnClear, BorderLayout.LINE_END);

        add(display, BorderLayout.CENTER);
        add(buttons, BorderLayout.LINE_END);
    }

    // ------------------------------------------------------------ properties

    /** The chosen date, or null when the field is empty. */
    public LocalDate getDate() {
        return date;
    }

    /** Shows a date (null empties the field). Fires the "date" property change. */
    public void setDate(LocalDate newDate) {
        LocalDate old = date;
        date = newDate;
        display.setText(newDate == null ? "" : newDate.toString());
        display.repaint();
        firePropertyChange("date", old, newDate);
    }

    public boolean isOptional() {
        return optional;
    }

    /** When true, a "مسح" button lets the user leave the date empty. */
    public void setOptional(boolean optional) {
        this.optional = optional;
        btnClear.setVisible(optional);
        revalidate();
    }

    public LocalDate getMinDate() {
        return minDate;
    }

    /** Days before this date cannot be picked (null = no limit). */
    public void setMinDate(LocalDate minDate) {
        this.minDate = minDate;
    }

    /** The last day that can be picked: today. */
    public LocalDate getMaxDate() {
        return LocalDate.now();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        display.setEnabled(enabled);
        btnPick.setEnabled(enabled);
        btnClear.setEnabled(enabled);
    }

    @Override
    public boolean requestFocusInWindow() {
        return display.requestFocusInWindow();
    }

    @Override
    public void setToolTipText(String text) {
        super.setToolTipText(text);
        display.setToolTipText(text);
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (display != null) {
            display.setFont(font);
        }
    }

    // ------------------------------------------------------------ popup

    /**
     * Opens the calendar under the field, in a small window without a title bar.
     * It closes when a day is picked, on Esc, or when the user clicks elsewhere.
     * (A window is used instead of a JPopupMenu because the month list inside
     * the calendar is itself a popup, which a JPopupMenu does not support well.)
     */
    public void openPicker() {
        if (!isEnabled() || !isShowing()) {
            return;
        }
        JDialog window = new JDialog(SwingUtilities.getWindowAncestor(this));
        window.setName(PICKER_WINDOW_NAME);
        window.setUndecorated(true);
        DatePickerPopup calendar = new DatePickerPopup(date, minDate, getMaxDate(), optional, picked -> {
            window.dispose();
            setDate(picked.orElse(null));
            display.requestFocusInWindow();
        });
        calendar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 125, 50), 2),
                calendar.getBorder()));
        calendar.applyComponentOrientation(getComponentOrientation());
        window.setContentPane(calendar);
        window.getRootPane().registerKeyboardAction(e -> window.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        window.addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                window.dispose();               // clicked outside the calendar
            }
        });
        window.pack();

        // under the field, aligned to its right edge (Arabic), kept inside the screen
        Point p = getLocationOnScreen();
        Dimension size = window.getSize();
        Rectangle screen = getGraphicsConfiguration().getBounds();
        int x = getComponentOrientation().isLeftToRight() ? p.x : p.x + getWidth() - size.width;
        int y = p.y + getHeight();
        if (y + size.height > screen.y + screen.height) {
            y = p.y - size.height;              // no room below: open above the field
        }
        x = Math.max(screen.x, Math.min(x, screen.x + screen.width - size.width));
        window.setLocation(x, y);
        window.setVisible(true);
    }

    /** Name of the calendar window (used by the tests to find it). */
    public static final String PICKER_WINDOW_NAME = "datePicker";

    /** Small calendar picture for the button, drawn in code (no image file needed). */
    private static final class CalendarIcon implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            Color green = c.isEnabled() ? new Color(46, 125, 50) : Color.GRAY;
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(1, 3, 16, 14, 3, 3);
            g2.setColor(green);
            g2.fillRoundRect(1, 3, 16, 5, 3, 3);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(1, 3, 16, 14, 3, 3);
            g2.drawLine(5, 1, 5, 5);
            g2.drawLine(13, 1, 13, 5);
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 3; col++) {
                    g2.fillRect(4 + col * 4, 10 + row * 3, 2, 2);
                }
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }
}
