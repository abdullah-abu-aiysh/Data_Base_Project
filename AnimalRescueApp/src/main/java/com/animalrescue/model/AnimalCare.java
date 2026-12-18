package com.animalrescue.model;

/**
 * One row of the "animal_care" table: an employee is responsible for caring
 * for an animal. It is the many-to-many relationship between employee and
 * animal, so its key is the pair (animal_id, employee_id).
 */
public class AnimalCare {

    private int animalId;    // animal_id   PK, FK -> animal
    private int employeeId;  // employee_id PK, FK -> employee

    public AnimalCare() {
    }

    public AnimalCare(int animalId, int employeeId) {
        this.animalId = animalId;
        this.employeeId = employeeId;
    }

    public int getAnimalId() { return animalId; }
    public void setAnimalId(int animalId) { this.animalId = animalId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public boolean sameKey(int animalId, int employeeId) {
        return this.animalId == animalId && this.employeeId == employeeId;
    }
}
