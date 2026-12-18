package com.animalrescue.ui;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.dao.DaoFactory;
import com.animalrescue.model.Animal;
import com.animalrescue.model.FosterCaregiver;
import com.animalrescue.model.FosterPlacement;
import com.animalrescue.service.AnimalStatus;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * شاشة إيداعات الرعاية المؤقتة — the "foster_placement" table.
 * An empty end date means the animal is still with the caregiver.
 * Layout: NetBeans GUI Builder (PlacementPanel.form). Buttons: see CrudController.
 */
public class PlacementPanel extends javax.swing.JPanel implements Page, CrudScreen<FosterPlacement> {

    private final CrudController<FosterPlacement> crud;
    private Map<Integer, String> animalLabels = new HashMap<>();
    private Map<Integer, String> caregiverLabels = new HashMap<>();
    private List<Animal> animals = new ArrayList<>();

    public PlacementPanel() {
        initComponents();
        crud = new CrudController<>(this, this, tblPlacements, txtId, txtSearch);
        // the end date cannot be before the start date (chk_foster_dates)
        dtStartDate.addPropertyChangeListener("date", e -> dtEndDate.setMinDate(dtStartDate.getDate()));
        cmbAnimal.setToolTipText("تظهر فقط الحيوانات التي حالتها «متاح للتبني» أو «تحت العلاج»");
        dtEndDate.setToolTipText("اتركه فارغاً ما دام الحيوان عند مقدّم الرعاية، وأدخله عند إرجاعه إلى الملجأ");
    }

    /** Reloads the animal and caregiver lists, then the table. */
    @Override
    public void refresh() {
        try {
            caregiverLabels = FormUtils.fillOptions(cmbCaregiver, DaoFactory.caregiverDao().getAll(),
                    FosterCaregiver::getCaregiverId, FosterCaregiver::getFullName, null);
        } catch (SQLException e) {
            FormUtils.showDbError(this, "تعذّر تحميل القوائم.", e);
        }
        loadAnimals();
        crud.refresh();
    }

    /** Reads the animals again: their status changes when placements are saved. */
    private void loadAnimals() {
        try {
            animals = DaoFactory.animalDao().getAll();
        } catch (SQLException e) {
            animals = new ArrayList<>();
            FormUtils.showDbError(this, "تعذّر تحميل قائمة الحيوانات.", e);
        }
        animalLabels = FormUtils.labelsOf(animals, Animal::getAnimalId, PlacementPanel::animalName);
    }

    /**
     * The animal list shows only animals that can go to foster care now.
     * When an old placement is shown, its animal is added too, with its status.
     */
    private void showAnimalOptions(Integer keepId) {
        FormUtils.fillAnimalOptions(cmbAnimal, animals, AnimalStatus::canBeFostered, keepId,
                PlacementPanel::animalName);
    }

    private static String animalName(Animal a) {
        return a.getName() != null ? a.getName() : a.getSpecies();
    }

    @Override
    public CrudDao<FosterPlacement> dao() {
        return DaoFactory.placementDao();
    }

    @Override
    public String entityName() {
        return "الإيداع";
    }

    @Override
    public String[] columns() {
        return new String[]{"الرقم", "الحيوان", "مقدّم الرعاية", "تاريخ البداية", "تاريخ النهاية"};
    }

    @Override
    public Object[] toRow(FosterPlacement p) {
        return new Object[]{
            p.getPlacementId(),
            FormUtils.optionLabel(animalLabels, p.getAnimalId()),
            FormUtils.optionLabel(caregiverLabels, p.getCaregiverId()),
            p.getStartDate(),
            p.getEndDate() == null ? "مستمر" : p.getEndDate()
        };
    }

    @Override
    public int idOf(FosterPlacement p) {
        return p.getPlacementId();
    }

    @Override
    public FosterPlacement readForm() throws InputException {
        FosterPlacement p = new FosterPlacement();
        p.setPlacementId(FormUtils.requiredId(txtId, "رقم الإيداع"));
        if (cmbAnimal.getItemCount() == 0) {
            throw new InputException("لا يوجد حالياً حيوان يمكن إيداعه (متاح للتبني أو تحت العلاج).", cmbAnimal);
        }
        p.setAnimalId(FormUtils.requiredOption(cmbAnimal, "الحيوان"));
        p.setCaregiverId(FormUtils.requiredOption(cmbCaregiver, "مقدّم الرعاية"));
        p.setStartDate(FormUtils.requiredDate(dtStartDate, "تاريخ البداية"));
        LocalDate end = FormUtils.optionalDate(dtEndDate, "تاريخ النهاية");
        if (end != null && end.isBefore(p.getStartDate())) {   // chk_foster_dates
            throw new InputException("\"تاريخ النهاية\" لا يمكن أن يكون قبل تاريخ البداية.", dtEndDate);
        }
        p.setEndDate(end);
        return p;
    }

    @Override
    public void fillForm(FosterPlacement p) {
        showAnimalOptions(p.getAnimalId());
        FormUtils.selectOption(cmbAnimal, p.getAnimalId());
        FormUtils.selectOption(cmbCaregiver, p.getCaregiverId());
        dtStartDate.setDate(p.getStartDate());
        dtEndDate.setDate(p.getEndDate());
    }

    @Override
    public void clearFields() {
        loadAnimals();
        showAnimalOptions(null);
        FormUtils.selectOption(cmbAnimal, null);
        FormUtils.selectOption(cmbCaregiver, null);
        dtStartDate.setDate(null);
        dtEndDate.setDate(null);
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
        lblAnimal = new javax.swing.JLabel();
        cmbAnimal = new javax.swing.JComboBox<>();
        lblCaregiver = new javax.swing.JLabel();
        cmbCaregiver = new javax.swing.JComboBox<>();
        lblStartDate = new javax.swing.JLabel();
        dtStartDate = new com.animalrescue.ui.DateField();
        lblEndDate = new javax.swing.JLabel();
        dtEndDate = new com.animalrescue.ui.DateField();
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
        tblPlacements = new javax.swing.JTable();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 18, 15, 18));
        setLayout(new java.awt.BorderLayout(0, 10));

        lblTitle.setText("إيداعات الرعاية المؤقتة");
        lblTitle.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(46, 125, 50));
        add(lblTitle, java.awt.BorderLayout.NORTH);

        pnlBody.setLayout(new java.awt.BorderLayout(0, 10));

        pnlTop.setLayout(new java.awt.BorderLayout(0, 5));

        pnlForm.setBorder(javax.swing.BorderFactory.createTitledBorder("بيانات الإيداع"));
        pnlForm.setLayout(new java.awt.GridBagLayout());

        lblId.setText("رقم الإيداع *");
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

        lblAnimal.setText("الحيوان *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblAnimal, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbAnimal, gridBagConstraints);

        lblCaregiver.setText("مقدّم الرعاية *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblCaregiver, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(cmbCaregiver, gridBagConstraints);

        lblStartDate.setText("تاريخ البداية *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblStartDate, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(dtStartDate, gridBagConstraints);

        lblEndDate.setText("تاريخ النهاية");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(lblEndDate, gridBagConstraints);

        dtEndDate.setOptional(true);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.LINE_START;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(5, 5, 5, 5);
        pnlForm.add(dtEndDate, gridBagConstraints);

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

        scrollTable.setViewportView(tblPlacements);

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
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbAnimal;
    private javax.swing.JComboBox<com.animalrescue.ui.Option> cmbCaregiver;
    private javax.swing.JLabel lblAnimal;
    private javax.swing.JLabel lblCaregiver;
    private javax.swing.JLabel lblEndDate;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JLabel lblStartDate;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel pnlBody;
    private javax.swing.JPanel pnlButtons;
    private javax.swing.JPanel pnlForm;
    private javax.swing.JPanel pnlSearch;
    private javax.swing.JPanel pnlTable;
    private javax.swing.JPanel pnlTop;
    private javax.swing.JScrollPane scrollTable;
    private javax.swing.JTable tblPlacements;
    private com.animalrescue.ui.DateField dtEndDate;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtSearch;
    private com.animalrescue.ui.DateField dtStartDate;
    // End of variables declaration//GEN-END:variables
}
