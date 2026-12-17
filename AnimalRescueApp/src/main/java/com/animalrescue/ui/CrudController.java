package com.animalrescue.ui;

import com.animalrescue.service.WorkflowDao;
import java.awt.Component;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Shared behaviour of every "manage a table" screen: fill the table, search,
 * add, update, delete and clear. Each screen (AnimalPanel, DonationPanel, ...)
 * is designed in the GUI Builder, implements {@link CrudScreen}, and its
 * buttons simply call the methods of this class.
 *
 * Rule used by all screens: the ID can be typed only for a new record.
 * Clicking a row locks the ID, so "تعديل" and "حذف" always act on that row.
 *
 * @param <T> the model class of the table
 */
public class CrudController<T> {

    private final CrudScreen<T> screen;
    private final Component parent;
    private final JTable table;
    private final JTextField idField;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;

    /** The rows shown in the table, in the same order as the table rows. */
    private List<T> shownRows = new ArrayList<>();

    public CrudController(CrudScreen<T> screen, Component parent, JTable table,
                          JTextField idField, JTextField searchField) {
        this.screen = screen;
        this.parent = parent;
        this.table = table;
        this.idField = idField;
        this.searchField = searchField;
        this.tableModel = FormUtils.readOnlyModel(screen.columns());
        FormUtils.setupTable(table, tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
    }

    /** Reloads the table and empties the fields. */
    public void refresh() {
        showAll();
        clear();
    }

    // ------------------------------------------------------------ table

    public void showAll() {
        searchField.setText("");
        loadRows(null);
    }

    public void search() {
        loadRows(searchField.getText().trim());
    }

    private void loadRows(String keyword) {
        try {
            shownRows = (keyword == null || keyword.isEmpty())
                    ? screen.dao().getAll() : screen.dao().search(keyword);
        } catch (SQLException e) {
            FormUtils.showDbError(parent, "تعذّر تحميل البيانات.", e);
            return;
        }
        tableModel.setRowCount(0);
        for (T item : shownRows) {
            tableModel.addRow(screen.toRow(item));
        }
    }

    private void fillFormFromSelectedRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        T item = shownRows.get(table.convertRowIndexToModel(viewRow));
        idField.setText(String.valueOf(screen.idOf(item)));
        idField.setEditable(false);
        screen.fillForm(item);
    }

    public void clear() {
        idField.setText("");
        idField.setEditable(true);
        screen.clearFields();
        table.clearSelection();
        idField.requestFocusInWindow();
    }

    /** True when the fields show a row picked from the table. */
    private boolean rowSelected() {
        return !idField.isEditable();
    }

    // ------------------------------------------------------------ buttons

    public void add() {
        if (rowSelected()) {
            FormUtils.showWarning(parent, "اضغط \"تفريغ الحقول\" أولاً لإدخال سجل جديد.");
            return;
        }
        try {
            screen.dao().insert(screen.readForm());
            refresh();
            FormUtils.showInfo(parent, withNotes("تمت إضافة " + screen.entityName() + " بنجاح."));
        } catch (InputException e) {
            FormUtils.showInputError(parent, e);
        } catch (SQLException e) {
            FormUtils.showDbError(parent, "تعذّرت الإضافة.", e);
        }
    }

    public void update() {
        if (!rowSelected()) {
            FormUtils.showWarning(parent, "اختر سجلاً من الجدول أولاً.");
            return;
        }
        try {
            screen.dao().update(screen.readForm());
            refresh();
            FormUtils.showInfo(parent, withNotes("تم تعديل " + screen.entityName() + " بنجاح."));
        } catch (InputException e) {
            FormUtils.showInputError(parent, e);
        } catch (SQLException e) {
            FormUtils.showDbError(parent, "تعذّر التعديل.", e);
        }
    }

    public void delete() {
        if (!rowSelected()) {
            FormUtils.showWarning(parent, "اختر سجلاً من الجدول أولاً.");
            return;
        }
        int id = Integer.parseInt(idField.getText());
        if (!FormUtils.confirm(parent, "هل تريد حذف " + screen.entityName() + " رقم " + id + "؟")) {
            return;
        }
        try {
            screen.dao().delete(id);
            refresh();
            FormUtils.showInfo(parent, withNotes("تم حذف " + screen.entityName() + "."));
        } catch (SQLException e) {
            // e.g. the row is still used by another table (ON DELETE RESTRICT)
            FormUtils.showDbError(parent, "تعذّر الحذف.", e);
        }
    }

    /** Adds what the service changed in other tables, e.g. the new status of the animal. */
    private String withNotes(String message) {
        if (screen.dao() instanceof WorkflowDao<?> service) {
            for (String note : service.takeNotes()) {
                message += "\n\u2022 " + note;
            }
        }
        return message;
    }
}
