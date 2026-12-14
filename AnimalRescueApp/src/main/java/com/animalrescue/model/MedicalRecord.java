package com.animalrescue.model;

import java.time.LocalDate;

/** One row of the "medical_record" table. */
public class MedicalRecord {

    private int recordId;              // record_id        INTEGER PK
    private int animalId;              // animal_id        FK -> animal
    private int employeeId;            // employee_id      FK -> employee (vet / responsible employee)
    private LocalDate examinationDate; // examination_date DATE NOT NULL
    private String diagnosis;          // diagnosis        TEXT NOT NULL
    private String treatment;          // treatment        TEXT NOT NULL
    private String notes;              // notes            TEXT NULL

    public MedicalRecord() {
    }

    public MedicalRecord(int recordId, int animalId, int employeeId, LocalDate examinationDate,
                         String diagnosis, String treatment, String notes) {
        this.recordId = recordId;
        this.animalId = animalId;
        this.employeeId = employeeId;
        this.examinationDate = examinationDate;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.notes = notes;
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDate getExaminationDate() { return examinationDate; }
    public void setExaminationDate(LocalDate examinationDate) { this.examinationDate = examinationDate; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getTreatment() { return treatment; }
    public void setTreatment(String treatment) { this.treatment = treatment; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
