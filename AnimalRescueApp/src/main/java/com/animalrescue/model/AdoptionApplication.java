package com.animalrescue.model;

import java.time.LocalDate;

/** One row of the "adoption_application" table. */
public class AdoptionApplication {

    private int applicationId;         // application_id   INTEGER PK
    private int adopterId;             // adopter_id       FK -> adopter
    private int animalId;              // animal_id        FK -> animal
    private LocalDate applicationDate; // application_date DATE NOT NULL
    private String status;             // 'Pending' | 'Approved' | 'Rejected' | 'Completed' | 'Cancelled'
    private LocalDate adoptionDate;    // adoption_date    DATE, required only when status = 'Completed'

    public AdoptionApplication() {
    }

    public AdoptionApplication(int applicationId, int adopterId, int animalId,
                               LocalDate applicationDate, String status, LocalDate adoptionDate) {
        this.applicationId = applicationId;
        this.adopterId = adopterId;
        this.animalId = animalId;
        this.applicationDate = applicationDate;
        this.status = status;
        this.adoptionDate = adoptionDate;
    }

    public int getApplicationId() { return applicationId; }
    public void setApplicationId(int applicationId) { this.applicationId = applicationId; }

    public int getAdopterId() { return adopterId; }
    public void setAdopterId(int adopterId) { this.adopterId = adopterId; }

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getAdoptionDate() { return adoptionDate; }
    public void setAdoptionDate(LocalDate adoptionDate) { this.adoptionDate = adoptionDate; }
}
