package com.animalrescue.dao;

import com.animalrescue.model.Adopter;
import com.animalrescue.model.AdoptionApplication;
import com.animalrescue.model.Animal;
import com.animalrescue.model.AnimalCare;
import com.animalrescue.model.Donation;
import com.animalrescue.model.Donor;
import com.animalrescue.model.Employee;
import com.animalrescue.model.FosterCaregiver;
import com.animalrescue.model.FosterPlacement;
import com.animalrescue.model.MedicalRecord;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * TEMPORARY sample rows, the same as mapping/Animal.C/insert_code.txt.
 * Used only by {@link InMemoryDao}; delete together with it.
 */
final class SampleData {

    private SampleData() {
    }

    private static LocalDate d(String s) {
        return s == null ? null : LocalDate.parse(s);
    }

    static List<Animal> animals() {
        return List.of(
            new Animal(1, "Bella", "Dog", "German Shepherd", "Female", 2, d("2026-10-01"), "Available", "Qalqilya city center", "Abandoned near the market"),
            new Animal(2, "Milo", "Cat", "Persian", "Male", 1, d("2026-10-02"), "Under Treatment", "Nablus old town", "Found sick and dehydrated"),
            new Animal(3, "Luna", "Cat", "Siamese", "Female", 3, d("2026-10-03"), "In Foster Care", "Tulkarm residential area", "Injured after a road accident"),
            new Animal(4, "Rocky", "Dog", "Labrador", "Male", 4, d("2026-10-04"), "Adopted", "Jenin bus station", "Abandoned by previous owner"),
            new Animal(5, "Coco", "Bird", "Parrot", "Unknown", 1, d("2026-10-05"), "Available", "Ramallah park", "Found with an injured wing")
        );
    }

    // animal_care: one employee can care for several animals and the other way round
    static List<AnimalCare> animalCare() {
        return List.of(
            new AnimalCare(1, 1),
            new AnimalCare(4, 1),
            new AnimalCare(1, 2),
            new AnimalCare(2, 2),
            new AnimalCare(3, 4),
            new AnimalCare(3, 5)
        );
    }

    static List<Employee> employees() {
        return List.of(
            new Employee(1, "Sarah Ahmad", "0599000001", "Qalqilya, Palestine", "Animal Caretaker", "sarah.ahmad@example.org"),
            new Employee(2, "Omar Khalil", "0599000002", "Nablus, Palestine", "Veterinarian", "omar.khalil@example.org"),
            new Employee(3, "Lina Nasser", "0599000003", "Tulkarm, Palestine", "Adoption Officer", "lina.nasser@example.org"),
            new Employee(4, "Yazan Saleh", "0599000004", "Jenin, Palestine", "Shelter Assistant (Volunteer)", "yazan.saleh@example.org"),
            new Employee(5, "Noor Hamdan", "0599000005", "Ramallah, Palestine", "Foster Coordinator (Volunteer)", "noor.hamdan@example.org")
        );
    }

    static List<Adopter> adopters() {
        return List.of(
            new Adopter(1, "Ahmad Mansour", "0569000001", "ahmad.mansour@example.com", "Qalqilya, Palestine"),
            new Adopter(2, "Rana Odeh", "0569000002", "rana.odeh@example.com", "Nablus, Palestine"),
            new Adopter(3, "Khaled Darwish", "0569000003", "khaled.darwish@example.com", "Tulkarm, Palestine"),
            new Adopter(4, "Maya Salim", "0569000004", "maya.salim@example.com", "Jenin, Palestine"),
            new Adopter(5, "Huda Barakat", "0569000005", "huda.barakat@example.com", "Ramallah, Palestine")
        );
    }

    static List<MedicalRecord> medicalRecords() {
        return List.of(
            new MedicalRecord(1, 1, 2, d("2026-10-02"), "General checkup", "Vaccination and vitamins", "Animal is in good condition"),
            new MedicalRecord(2, 2, 2, d("2026-10-03"), "Dehydration and fever", "Fluids and prescribed medication", "Follow-up examination required"),
            new MedicalRecord(3, 3, 2, d("2026-10-04"), "Leg injury", "Wound cleaning and bandage", "Limit movement during recovery"),
            new MedicalRecord(4, 4, 2, d("2026-10-05"), "Minor skin infection", "Topical treatment", "Condition improved after treatment"),
            new MedicalRecord(5, 5, 2, d("2026-10-06"), "Wing injury", "Wound care and rest", "Recheck the wing after one week")
        );
    }

    static List<AdoptionApplication> applications() {
        return List.of(
            new AdoptionApplication(1, 1, 1, d("2026-10-10"), "Pending", null),
            new AdoptionApplication(2, 2, 2, d("2026-10-11"), "Approved", null),
            new AdoptionApplication(3, 3, 3, d("2026-10-12"), "Rejected", null),
            new AdoptionApplication(4, 4, 4, d("2026-10-13"), "Completed", d("2026-11-01")),
            new AdoptionApplication(5, 5, 5, d("2026-10-14"), "Pending", null)
        );
    }

    static List<FosterCaregiver> caregivers() {
        return List.of(
            new FosterCaregiver(1, "Dina Khalil", "0568000001", "Qalqilya, Palestine"),
            new FosterCaregiver(2, "Sami Younis", "0568000002", "Nablus, Palestine"),
            new FosterCaregiver(3, "Ruba Issa", "0568000003", "Tulkarm, Palestine"),
            new FosterCaregiver(4, "Fadi Zaid", "0568000004", "Jenin, Palestine"),
            new FosterCaregiver(5, "Mariam Saad", "0568000005", "Ramallah, Palestine")
        );
    }

    static List<FosterPlacement> placements() {
        return List.of(
            new FosterPlacement(1, 3, 1, d("2026-10-04"), null),
            new FosterPlacement(2, 1, 2, d("2026-10-05"), d("2026-10-20")),
            new FosterPlacement(3, 2, 3, d("2026-10-07"), d("2026-10-15")),
            new FosterPlacement(4, 4, 4, d("2026-10-09"), d("2026-10-30")),
            new FosterPlacement(5, 5, 5, d("2026-10-11"), d("2026-10-25"))
        );
    }

    static List<Donor> donors() {
        return List.of(
            new Donor(1, "Maha Ibrahim", "0567000001", "maha.ibrahim@example.com", "Qalqilya, Palestine"),
            new Donor(2, "Tareq Hamdan", "0567000002", "tareq.hamdan@example.com", "Nablus, Palestine"),
            new Donor(3, "Salma Naji", "0567000003", null, "Tulkarm, Palestine"),
            new Donor(4, "Bilal Shami", null, "bilal.shami@example.com", "Jenin, Palestine"),
            new Donor(5, "Reem Awad", "0567000005", null, null)
        );
    }

    static List<Donation> donations() {
        return List.of(
            new Donation(1, 1, d("2026-10-15"), "Cash", new BigDecimal("100.00"), "Financial support for animal food"),
            new Donation(2, 2, d("2026-10-16"), "Food", new BigDecimal("50.00"), "Dry food for dogs and cats"),
            new Donation(3, 3, d("2026-10-17"), "Medicine", new BigDecimal("75.00"), "Medical supplies and medicines"),
            new Donation(4, 4, d("2026-10-18"), "Supplies", new BigDecimal("40.00"), "Blankets and cleaning materials"),
            new Donation(5, null, d("2026-10-19"), "Cash", new BigDecimal("25.00"), "Anonymous cash donation")
        );
    }
}
