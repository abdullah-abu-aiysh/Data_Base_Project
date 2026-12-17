package com.animalrescue.ui;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.dao.DaoFactory;
import com.animalrescue.model.Adopter;
import com.animalrescue.model.AdoptionApplication;
import com.animalrescue.model.Animal;
import com.animalrescue.service.AnimalStatus;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * شاشة طلبات التبني — the "adoption_application" table.
 * Rule from chk_application_adoption_date: the adoption date is filled
 * only when the status is "مكتمل" (Completed).
 * Layout: NetBeans GUI Builder (ApplicationPanel.form). Buttons: see CrudController.
 */
public class ApplicationPanel extends javax.swing.JPanel implements Page, CrudScreen<AdoptionApplication> {

    private final CrudController<AdoptionApplication> crud;
    private Map<Integer, String> adopterLabels = new HashMap<>();
    private Map<Integer, String> animalLabels = new HashMap<>();
    private List<Animal> animals = new ArrayList<>();

    public ApplicationPanel() {
        initComponents();
        crud = new CrudController<>(this, this, tblApplications, txtId, txtSearch);
        // the adoption date cannot be before the application date
        dtApplicationDate.addPropertyChangeListener("date",
                e -> dtAdoptionDate.setMinDate(dtApplicationDate.getDate()));
        cmbAnimal.setToolTipText("تظهر فقط الحيوانات التي حالتها «متاح للتبني»");
        // "مكتمل" needs an adoption date, the other statuses must not have one
        cmbStatus.addActionListener(e -> {
            boolean completed = "Completed".equals(
                    ArabicLabels.toDb(ArabicLabels.APPLICATION_STATUS, FormUtils.selected(cmbStatus)));
            if (completed && dtAdoptionDate.getDate() == null) {
                dtAdoptionDate.setDate(LocalDate.now());
            } else if (!completed) {
                dtAdoptionDate.setDate(null);
            }
            dtAdoptionDate.setEnabled(completed);
        });
    }

    /** Reloads the adopter and animal lists, then the table. */
    @Override
    public void refresh() {
        try {
            adopterLabels = FormUtils.fillOptions(cmbAdopter, DaoFactory.adopterDao().getAll(),
                    Adopter::getAdopterId, Adopter::getFullName, null);
        } catch (SQLException e) {
            FormUtils.showDbError(this, "تعذّر تحميل القوائم.", e);
        }
        loadAnimals();
        crud.refresh();
    }

    /** Reads the animals again: their status changes when applications are saved. */
    private void loadAnimals() {
        try {
            animals = DaoFactory.animalDao().getAll();
        } catch (SQLException e) {
            animals = new ArrayList<>();
            FormUtils.showDbError(this, "تعذّر تحميل قائمة الحيوانات.", e);
        }
        animalLabels = FormUtils.labelsOf(animals, Animal::getAnimalId, ApplicationPanel::animalName);
    }

    /**
     * The animal list shows only animals that can be adopted ("متاح للتبني").
     * When an old application is shown, its animal is added too, with its status.
     */
    private void showAnimalOptions(Integer keepId) {
        FormUtils.fillAnimalOptions(cmbAnimal, animals, AnimalStatus::canBeAdopted, keepId,
                ApplicationPanel::animalName);
    }

    private static String animalName(Animal a) {
        return a.getName() != null ? a.getName() : a.getSpecies();
    }

    @Override
    public CrudDao<AdoptionApplication> dao() {
        return DaoFactory.applicationDao();
    }

    @Override
    public String entityName() {
        return "طلب التبني";
    }

    @Override
    public String[] columns() {
        return new String[]{"الرقم", "المتبنّي", "الحيوان", "تاريخ الطلب", "الحالة", "تاريخ التبني"};
    }

    @Override
    public Object[] toRow(AdoptionApplication a) {
        return new Object[]{
            a.getApplicationId(),
            FormUtils.optionLabel(adopterLabels, a.getAdopterId()),
            FormUtils.optionLabel(animalLabels, a.getAnimalId()),
            a.getApplicationDate(),
            ArabicLabels.toArabic(ArabicLabels.APPLICATION_STATUS, a.getStatus()),
            FormUtils.text(a.getAdoptionDate())
        };
    }

    @Override
    public int idOf(AdoptionApplication a) {
        return a.getApplicationId();
    }

    @Override
    public AdoptionApplication readForm() throws InputException {
        AdoptionApplication a = new AdoptionApplication();
        a.setApplicationId(FormUtils.requiredId(txtId, "رقم الطلب"));
        a.setApplicationDate(FormUtils.requiredDate(dtApplicationDate, "تاريخ الطلب"));
        a.setAdopterId(FormUtils.requiredOption(cmbAdopter, "المتبنّي"));
        if (cmbAnimal.getItemCount() == 0) {
            throw new InputException("لا يوجد حالياً حيوان حالته «متاح للتبني».", cmbAnimal);
        }
        a.setAnimalId(FormUtils.requiredOption(cmbAnimal, "الحيوان"));
        a.setStatus(ArabicLabels.toDb(ArabicLabels.APPLICATION_STATUS, FormUtils.selected(cmbStatus)));
        LocalDate adoptionDate = FormUtils.optionalDate(dtAdoptionDate, "تاريخ التبني");

        boolean completed = "Completed".equals(a.getStatus());
        if (completed && adoptionDate == null) {
            throw new InputException("الطلب المكتمل يحتاج \"تاريخ التبني\".", dtAdoptionDate);
        }
        if (!completed && adoptionDate != null) {
            throw new InputException("\"تاريخ التبني\" يُكتب فقط عندما تكون الحالة \"مكتمل\".", dtAdoptionDate);
        }
        if (adoptionDate != null && adoptionDate.isBefore(a.getApplicationDate())) {
            throw new InputException("\"تاريخ التبني\" لا يمكن أن يكون قبل تاريخ الطلب.", dtAdoptionDate);
        }
        a.setAdoptionDate(adoptionDate);
        return a;
    }

    @Override
    public void fillForm(AdoptionApplication a) {
        dtApplicationDate.setDate(a.getApplicationDate());
        FormUtils.selectOption(cmbAdopter, a.getAdopterId());
        showAnimalOptions(a.getAnimalId());
        FormUtils.selectOption(cmbAnimal, a.getAnimalId());
        cmbStatus.setSelectedItem(ArabicLabels.toArabic(ArabicLabels.APPLICATION_STATUS, a.getStatus()));
        dtAdoptionDate.setDate(a.getAdoptionDate());
    }

    @Override
    public void clearFields() {
        dtApplicationDate.setDate(null);
        FormUtils.selectOption(cmbAdopter, null);
        loadAnimals();
        showAnimalOptions(null);
        FormUtils.selectOption(cmbAnimal, null);
        cmbStatus.setSelectedIndex(0);
        dtAdoptionDate.setDate(null);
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
        lblId = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        lblApplicationDate = new javax.swing.JLabel();
        dtApplicationDate = new com.animalrescue.ui.DateField();
        lblAdopter = new javax.swing.JLabel();
        cmbAdopter = new javax.swing.JComboBox<>();
        lblAnimal = new javax.swing.JLabel();
        cmbAnimal = new javax.swing.JComboBox<>();
        lblStatus = new javax.swing.JLabel();
        cmbStatus = new javax.swing.JComboBox<>();
        lblAdoptionDate = new javax.swing.JLabel();
        dtAdoptionDate = new com.animalrescue.ui.DateField();
        pnlButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        pnlTable = new javax.swing.JPanel();
        pnlSearch = new javax.swing.JPanel();
        lblSearch = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        btnShowAll = new javax.swing.JButton();
        scrollTable = new javax.swing.JScrollPane();
        tblApplications = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 18, 15, 18));
        setLayout(new java.awt.BorderLayout(0, 10));

        lblTitle.setText("طلبات التبني");
        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(46, 125, 50));
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlBody.setLayout(new java.awt.BorderLayout(0, 10));

        pnlTop.setLayout(new java.awt.BorderLayout(0, 5));

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("بيانات الطلب"));
        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblId.setText("رقم الطلب *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblId, gridBagConstraints);

        txtId.setColumns(16);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(txtId, gridBagConstraints);

        lblApplicationDate.setText("تاريخ الطلب *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblApplicationDate, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(dtApplicationDate, gridBagConstraints);

        lblAdopter.setText("المتبنّي *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblAdopter, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbAdopter, gridBagConstraints);

        lblAnimal.setText("الحيوان *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblAnimal, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbAnimal, gridBagConstraints);

        lblStatus.setText("حالة الطلب *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblStatus, gridBagConstraints);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "قيد الانتظار", "مقبول", "مرفوض", "مكتمل", "ملغى" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbStatus, gridBagConstraints);

        lblAdoptionDate.setText("تاريخ التبني (عند الاكتمال)");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblAdoptionDate, gridBagConstraints);

        dtAdoptionDate.setOptional(true);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(dtAdoptionDate, gridBagConstraints);

        pnlTop.add(pnlForm, java.awt.BorderLayout.CENTER);

        pnlButtons.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 6));

        btnAdd.setText("إضافة");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlButtons.add(btnAdd);
        btnUpdate.setText("تعديل");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        pnlButtons.add(btnUpdate);
        btnDelete.setText("حذف");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        pnlButtons.add(btnDelete);
        btnClear.setText("تفريغ الحقول");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        pnlButtons.add(btnClear);
        pnlTop.add(pnlButtons, java.awt.BorderLayout.SOUTH);

        pnlBody.add(pnlTop, java.awt.BorderLayout.NORTH);

        pnlTable.setBorder(javax.swing.BorderFactory.createTitledBorder("السجلات"));
        pnlTable.setLayout(new java.awt.BorderLayout(0, 5));

        pnlSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 4));

        lblSearch.setText("بحث:");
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
        pnlTable.add(pnlSearch, java.awt.BorderLayout.NORTH);

        scrollTable.setPreferredSize(new java.awt.Dimension(900, 240));

        scrollTable.setViewportView(tblApplications);

        pnlTable.add(scrollTable, java.awt.BorderLayout.CENTER);

        pnlBody.add(pnlTable, java.awt.BorderLayout.CENTER);

        add(pnlBody, java.awt.BorderLayout.CENTER);

    }// </editor-fold>//GEN-END:initComponents

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        crud.add();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        crud.update();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        crud.delete();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        crud.clear();
    }//GEN-LAST:event_btnClearActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        crud.search();
    }//GEN-LAST:event_txtSearchActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        crud.search();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShowAllActionPerformed
        crud.showAll();
    }//GEN-LAST:event_btnShowAllActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnShowAll;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbAdopter;
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbAnimal;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel lblAdopter;
    private javax.swing.JLabel lblAdoptionDate;
    private javax.swing.JLabel lblAnimal;
    private javax.swing.JLabel lblApplicationDate;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrollTable;
    private javax.swing.JTable tblApplications;
    private com.animalrescue.ui.DateField dtAdoptionDate;
    private com.animalrescue.ui.DateField dtApplicationDate;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
