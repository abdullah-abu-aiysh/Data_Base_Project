package com.animalrescue.ui;

import com.animalrescue.dao.CareDao;
import com.animalrescue.dao.DaoFactory;
import com.animalrescue.model.Animal;
import com.animalrescue.model.AnimalCare;
import com.animalrescue.model.Employee;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

/**
 * شاشة رعاية الموظفين للحيوانات — the "animal_care" table.
 * It is the many-to-many relationship "Employee cares for Animal": one employee
 * may be responsible for several animals, and an animal may have several employees.
 * A link is only added or removed (its key is the pair animal + employee).
 * Layout: NetBeans GUI Builder (AnimalCarePanel.form).
 */
public class AnimalCarePanel extends javax.swing.JPanel implements Page {

    private final DefaultTableModel tableModel = FormUtils.readOnlyModel(
            "رقم الحيوان", "الحيوان", "الحالة", "رقم الموظف", "الموظف", "الدور الوظيفي");
    private List<AnimalCare> shownRows = new ArrayList<>();
    private Map<Integer, Animal> animals = new HashMap<>();
    private Map<Integer, Employee> employees = new HashMap<>();

    public AnimalCarePanel() {
        initComponents();
        FormUtils.setupTable(tblCare, tableModel);
        tblCare.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedRow();
            }
        });
    }

    private CareDao dao() {
        return DaoFactory.careDao();
    }

    /** Reloads the animal and employee lists, then the table. */
    @Override
    public void refresh() {
        try {
            List<Animal> animalRows = DaoFactory.animalDao().getAll();
            List<Employee> employeeRows = DaoFactory.employeeDao().getAll();
            animals = new HashMap<>();
            animalRows.forEach(a -> animals.put(a.getAnimalId(), a));
            employees = new HashMap<>();
            employeeRows.forEach(e -> employees.put(e.getEmployeeId(), e));
            FormUtils.fillOptions(cmbAnimal, animalRows, Animal::getAnimalId, AnimalCarePanel::animalName, null);
            FormUtils.fillOptions(cmbEmployee, employeeRows, Employee::getEmployeeId, Employee::getFullName, null);
        } catch (SQLException e) {
            FormUtils.showDbError(this, "تعذّر تحميل القوائم.", e);
        }
        showAll();
        clearForm();
    }

    // ------------------------------------------------------------ table

    private void showAll() {
        txtSearch.setText("");
        loadRows(null);
    }

    private void search() {
        loadRows(txtSearch.getText().trim());
    }

    private void loadRows(String keyword) {
        try {
            shownRows = (keyword == null || keyword.isEmpty()) ? dao().getAll() : dao().search(keyword);
        } catch (SQLException e) {
            FormUtils.showDbError(this, "تعذّر تحميل البيانات.", e);
            return;
        }
        tableModel.setRowCount(0);
        for (AnimalCare c : shownRows) {
            Animal a = animals.get(c.getAnimalId());
            Employee e = employees.get(c.getEmployeeId());
            tableModel.addRow(new Object[]{
                c.getAnimalId(),
                a == null ? "" : animalName(a),
                a == null ? "" : ArabicLabels.toArabic(ArabicLabels.ANIMAL_STATUS, a.getStatus()),
                c.getEmployeeId(),
                e == null ? "" : e.getFullName(),
                e == null ? "" : e.getRole()
            });
        }
        lblCount.setText("عدد الروابط: " + shownRows.size());
    }

    private AnimalCare selectedLink() {
        int viewRow = tblCare.getSelectedRow();
        return viewRow < 0 ? null : shownRows.get(tblCare.convertRowIndexToModel(viewRow));
    }

    private void showSelectedRow() {
        AnimalCare c = selectedLink();
        if (c != null) {
            FormUtils.selectOption(cmbAnimal, c.getAnimalId());
            FormUtils.selectOption(cmbEmployee, c.getEmployeeId());
        }
    }

    private void clearForm() {
        tblCare.clearSelection();
        FormUtils.selectOption(cmbAnimal, null);
        FormUtils.selectOption(cmbEmployee, null);
    }

    // ------------------------------------------------------------ buttons

    private void link() {
        try {
            int animalId = FormUtils.requiredOption(cmbAnimal, "الحيوان");
            int employeeId = FormUtils.requiredOption(cmbEmployee, "الموظف");
            dao().insert(new AnimalCare(animalId, employeeId));
            showAll();
            FormUtils.showInfo(this, "أصبح الموظف «" + employees.get(employeeId).getFullName()
                    + "» مسؤولاً عن رعاية الحيوان «" + animalName(animals.get(animalId)) + "».");
        } catch (InputException e) {
            FormUtils.showInputError(this, e);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                FormUtils.showWarning(this, "هذا الموظف مسؤول مسبقاً عن رعاية هذا الحيوان.");
            } else {
                FormUtils.showDbError(this, "تعذّر الربط.", e);
            }
        }
    }

    private void unlink() {
        AnimalCare c = selectedLink();
        if (c == null) {
            FormUtils.showWarning(this, "اختر سطراً من الجدول أولاً.");
            return;
        }
        String employee = employees.containsKey(c.getEmployeeId())
                ? employees.get(c.getEmployeeId()).getFullName() : String.valueOf(c.getEmployeeId());
        String animal = animals.containsKey(c.getAnimalId())
                ? animalName(animals.get(c.getAnimalId())) : String.valueOf(c.getAnimalId());
        if (!FormUtils.confirm(this, "هل تريد إلغاء مسؤولية «" + employee + "» عن رعاية «" + animal + "»؟")) {
            return;
        }
        try {
            dao().delete(c.getAnimalId(), c.getEmployeeId());
            showAll();
            clearForm();
            FormUtils.showInfo(this, "تم إلغاء الربط.");
        } catch (SQLException e) {
            FormUtils.showDbError(this, "تعذّر إلغاء الربط.", e);
        }
    }

    private static String animalName(Animal a) {
        return a.getName() != null ? a.getName() : a.getSpecies();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        lblTitle = new javax.swing.JLabel();
        pnlBody = new javax.swing.JPanel();
        pnlTop = new javax.swing.JPanel();
        pnlForm = new javax.swing.JPanel();
        lblAnimal = new javax.swing.JLabel();
        cmbAnimal = new javax.swing.JComboBox<>();
        lblEmployee = new javax.swing.JLabel();
        cmbEmployee = new javax.swing.JComboBox<>();
        pnlButtons = new javax.swing.JPanel();
        btnLink = new javax.swing.JButton();
        btnUnlink = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        pnlTable = new javax.swing.JPanel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        lblCount = new javax.swing.JLabel();
        scrollTable = new javax.swing.JScrollPane();
        tblCare = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 18, 15, 18));
        setLayout(new java.awt.BorderLayout(0, 10));

        lblTitle.setText("رعاية الموظفين للحيوانات");
        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(46, 125, 50));
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlBody.setLayout(new java.awt.BorderLayout(0, 10));

        pnlTop.setLayout(new java.awt.BorderLayout(0, 5));

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("ربط موظف بحيوان (الموظف مسؤول عن رعاية الحيوان)"));
        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblAnimal.setText("الحيوان *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblAnimal, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbAnimal, gridBagConstraints);

        lblEmployee.setText("الموظف المسؤول *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblEmployee, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbEmployee, gridBagConstraints);

        pnlTop.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 6));

        btnLink.setText("ربط");
        btnLink.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLinkActionPerformed(evt);
            }
        });
        pnlButtons.add(btnLink);
        btnUnlink.setText("إلغاء الربط المحدد");
        btnUnlink.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUnlinkActionPerformed(evt);
            }
        });
        pnlButtons.add(btnUnlink);
        btnClear.setText("تفريغ الحقول");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        pnlButtons.add(btnClear);
        pnlTop.add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pnlBody.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlTable.setBorder(javax.swing.BorderFactory.createTitledBorder("الموظفون المسؤولون عن كل حيوان"));
        pnlTable.setLayout(new java.awt.BorderLayout(0, 5));

        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 4));

        lblSearch.setText("بحث (اسم الحيوان أو الموظف):");
        pnlSearch.add(lblSearch);
        txtSearch.setColumns(22);
        txtSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchActionPerformed(evt);
            }
        });
        pnlSearch.add(txtSearch);
        btnSearch.setText("بحث");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        pnlSearch.add(btnSearch);
        btnShowAll.setText("عرض الكل");
        btnShowAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShowAllActionPerformed(evt);
            }
        });
        pnlSearch.add(btnShowAll);
        lblCount.setText(" ");
        pnlSearch.add(lblCount);
        pnlTable.add(pnlSearch, java.awt.BorderLayout.NORTH);

        scrollTable.setPreferredSize(new java.awt.Dimension(900, 240));

        scrollTable.setViewportView(tblCare);

        pnlTable.add(scrollTable, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlTable, java.awt.BorderLayout.CENTER);

        add(pnlBody, java.awt.BorderLayout.CENTER);

    }// </editor-fold>//GEN-END:initComponents

    private void btnLinkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLinkActionPerformed
        link();
    }//GEN-LAST:event_btnLinkActionPerformed

    private void btnUnlinkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnlinkActionPerformed
        unlink();
    }//GEN-LAST:event_btnUnlinkActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        search();
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        search();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        showAll();
    }//GEN-LAST:event_btnShowAllActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnLink;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnUnlink;
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbAnimal;
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbEmployee;
    private javax.swing.JLabel lblAnimal;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblEmployee;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrollTable;
    private javax.swing.JTable tblCare;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
