package com.animalrescue.model;

import java.time.LocalDate;

/**
 * One row of the "animal" table.
 * Field names follow the columns in AnimalRescue SQL (mapping/Animal.C/Creat_code.txt).
 * sex and status hold the English values allowed by the CHECK constraints.
 */
public class Animal {

    private int animalId;               // animal_id          INTEGER PK
    private String name;                // name               VARCHAR(100) NULL
    private String species;             // species            VARCHAR(50)  NOT NULL
    private String breed;               // breed              VARCHAR(80)  NULL
    private String sex;                 // sex                'Male' | 'Female' | 'Unknown' | NULL
    private Integer estimatedAgeYears;  // estimated_age_years INTEGER NULL, >= 0
    private LocalDate arrivalDate;      // arrival_date       DATE NOT NULL
    private String status;              // status             'Available' | 'Under Treatment' | 'In Foster Care' | 'Adopted' | 'Released'
    private String foundLocation;       // found_location     TEXT NOT NULL
    private String rescueReason;        // rescue_reason      TEXT NOT NULL

    public Animal() {
    }

    public Animal(int animalId, String name, String species, String breed, String sex,
                  Integer estimatedAgeYears, LocalDate arrivalDate, String status,
                  String foundLocation, String rescueReason) {
        this.animalId = animalId;
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.sex = sex;
        this.estimatedAgeYears = estimatedAgeYears;
        this.arrivalDate = arrivalDate;
        this.status = status;
        this.foundLocation = foundLocation;
        this.rescueReason = rescueReason;
    }

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecies() { return species; }
    public void setSpecies(String species) { this.species = species; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public Integer getEstimatedAgeYears() { return estimatedAgeYears; }
    public void setEstimatedAgeYears(Integer estimatedAgeYears) { this.estimatedAgeYears = estimatedAgeYears; }

    public LocalDate getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDate arrivalDate) { this.arrivalDate = arrivalDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFoundLocation() { return foundLocation; }
    public void setFoundLocation(String foundLocation) { this.foundLocation = foundLocation; }

    public String getRescueReason() { return rescueReason; }
    public void setRescueReason(String rescueReason) { this.rescueReason = rescueReason; }

    @Override
    public String toString() {
        return animalId + " - " + (name == null ? species : name);
    }
}
