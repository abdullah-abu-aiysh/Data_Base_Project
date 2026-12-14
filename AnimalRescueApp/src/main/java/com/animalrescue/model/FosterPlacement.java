package com.animalrescue.model;

import java.time.LocalDate;

/** One row of the "foster_placement" table. */
public class FosterPlacement {

    private int placementId;     // placement_id INTEGER PK
    private int animalId;        // animal_id    FK -> animal
    private int caregiverId;     // caregiver_id FK -> foster_caregiver
    private LocalDate startDate; // start_date   DATE NOT NULL
    private LocalDate endDate;   // end_date     DATE NULL, >= start_date

    public FosterPlacement() {
    }

    public FosterPlacement(int placementId, int animalId, int caregiverId,
                           LocalDate startDate, LocalDate endDate) {
        this.placementId = placementId;
        this.animalId = animalId;
        this.caregiverId = caregiverId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getPlacementId() { return placementId; }
    public void setPlacementId(int placementId) { this.placementId = placementId; }

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }

    public int getCaregiverId() { return caregiverId; }
    public void setCaregiverId(int caregiverId) { this.caregiverId = caregiverId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
