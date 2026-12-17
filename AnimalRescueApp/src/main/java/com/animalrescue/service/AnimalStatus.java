package com.animalrescue.service;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.model.Animal;
import java.sql.SQLException;
import java.util.Map;

/**
 * The values of animal.status (chk_animal_status) and the helpers the
 * services use to read and change them.
 *
 * Who changes the status:
 *  - Adopted        : set by AdoptionService when an application becomes Completed
 *  - In Foster Care : set by FosterService when a placement starts (no end date)
 *  - Available      : set back by those services when the adoption is undone or the
 *                     placement ends; or by the user (an adopted animal returned to the shelter)
 *  - Under Treatment, Released : set by the user in the animals screen
 */
public final class AnimalStatus {

    public static final String AVAILABLE = "Available";
    public static final String UNDER_TREATMENT = "Under Treatment";
    public static final String IN_FOSTER_CARE = "In Foster Care";
    public static final String ADOPTED = "Adopted";
    public static final String RELEASED = "Released";

    /** Arabic names, the same as the screens show (kept here so this package has no UI dependency). */
    private static final Map<String, String> ARABIC = Map.of(
            AVAILABLE, "متاح للتبني",
            UNDER_TREATMENT, "تحت العلاج",
            IN_FOSTER_CARE, "في رعاية مؤقتة",
            ADOPTED, "تم تبنيه",
            RELEASED, "تم إطلاقه");

    private AnimalStatus() {
    }

    /** Can this animal get a new adoption application? */
    public static boolean canBeAdopted(Animal a) {
        return AVAILABLE.equals(a.getStatus());
    }

    /** Can this animal start a foster placement? */
    public static boolean canBeFostered(Animal a) {
        return AVAILABLE.equals(a.getStatus()) || UNDER_TREATMENT.equals(a.getStatus());
    }

    public static String arabic(String status) {
        return ARABIC.getOrDefault(status, status);
    }

    /** "«Bella» (رقم 1)" for messages. */
    static String describe(Animal a) {
        String name = a.getName() != null ? a.getName() : a.getSpecies();
        return "«" + name + "» (رقم " + a.getAnimalId() + ")";
    }

    static Animal require(CrudDao<Animal> animals, int animalId) throws SQLException {
        Animal a = animals.getById(animalId);
        if (a == null) {
            // same SQLSTATE PostgreSQL uses for a missing foreign key
            throw new SQLException("الحيوان رقم " + animalId + " غير موجود.", "23503");
        }
        return a;
    }

    /** Changes the status of an animal; returns true when it changed. */
    static boolean set(CrudDao<Animal> animals, int animalId, String status) throws SQLException {
        Animal a = require(animals, animalId);
        if (status.equals(a.getStatus())) {
            return false;
        }
        a.setStatus(status);
        animals.update(a);
        return true;
    }

    /** Changes the status only when it is currently "from"; returns true when it changed. */
    static boolean setIf(CrudDao<Animal> animals, int animalId, String from, String to) throws SQLException {
        Animal a = animals.getById(animalId);
        if (a == null || !from.equals(a.getStatus())) {
            return false;
        }
        a.setStatus(to);
        animals.update(a);
        return true;
    }
}
