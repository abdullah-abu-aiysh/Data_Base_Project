package com.animalrescue.service;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.db.Transaction;
import com.animalrescue.model.AdoptionApplication;
import com.animalrescue.model.Animal;
import java.sql.SQLException;

/**
 * Adoption applications, kept in step with the animal's status.
 *
 * Rules:
 *  1. A new application (Pending / Approved / Completed) is only for an animal
 *     whose status is "Available" — an adopted animal or one in foster care
 *     cannot be applied for.
 *  2. When an application becomes Completed: the animal becomes "Adopted" and the
 *     other Pending / Approved applications for the same animal become "Rejected".
 *  3. When a Completed application is changed back (e.g. Cancelled) or deleted:
 *     the animal becomes "Available" again.
 *  4. An adopted animal that comes back to the shelter is set to "Available" in the
 *     animals screen; the completed application stays as history and the animal
 *     can be adopted again.
 * All changes of one save are one transaction.
 */
public class AdoptionService extends WorkflowDao<AdoptionApplication> {

    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String REJECTED = "Rejected";
    public static final String COMPLETED = "Completed";

    private final CrudDao<Animal> animals;

    public AdoptionService(CrudDao<AdoptionApplication> applications, CrudDao<Animal> animals) {
        super(applications);
        this.animals = animals;
    }

    @Override
    public void insert(AdoptionApplication app) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            check(app, null);
            table.insert(app);
            apply(app, null);
            return null;
        });
    }

    @Override
    public void update(AdoptionApplication app) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            AdoptionApplication old = existing(app.getApplicationId());
            check(app, old);
            table.update(app);
            apply(app, old);
            return null;
        });
    }

    @Override
    public void delete(int id) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            AdoptionApplication old = existing(id);
            table.delete(id);
            if (isCompleted(old)) {
                releaseAnimal(old.getAnimalId());
            }
            return null;
        });
    }

    // ------------------------------------------------------------ rules

    private void check(AdoptionApplication app, AdoptionApplication old) throws SQLException {
        Animal animal = AnimalStatus.require(animals, app.getAnimalId());
        boolean sameAnimal = old != null && old.getAnimalId() == app.getAnimalId();
        boolean alreadyCompleted = sameAnimal && isCompleted(old);
        boolean alreadyActive = sameAnimal && (isActive(old) || isCompleted(old));

        boolean completesNow = isCompleted(app) && !alreadyCompleted;
        boolean becomesActive = isActive(app) && !alreadyActive;

        if ((completesNow || becomesActive) && !AnimalStatus.canBeAdopted(animal)) {
            throw new WorkflowException((completesNow ? "لا يمكن إكمال تبنّي الحيوان " : "لا يمكن تقديم طلب تبنٍّ للحيوان ")
                    + AnimalStatus.describe(animal)
                    + " لأن حالته الآن «" + AnimalStatus.arabic(animal.getStatus()) + "».\n"
                    + "التبني متاح فقط للحيوانات التي حالتها «متاح للتبني».");
        }
    }

    private void apply(AdoptionApplication app, AdoptionApplication old) throws SQLException {
        boolean sameAnimal = old != null && old.getAnimalId() == app.getAnimalId();

        // rule 3: a completed adoption was undone (status changed or another animal chosen)
        if (old != null && isCompleted(old) && !(isCompleted(app) && sameAnimal)) {
            releaseAnimal(old.getAnimalId());
        }

        // rule 2: the adoption is completed now
        if (isCompleted(app) && !(sameAnimal && isCompleted(old))) {
            AnimalStatus.set(animals, app.getAnimalId(), AnimalStatus.ADOPTED);
            note("تغيّرت حالة الحيوان " + AnimalStatus.describe(animals.getById(app.getAnimalId()))
                    + " إلى «" + AnimalStatus.arabic(AnimalStatus.ADOPTED) + "».");
            int rejected = 0;
            for (AdoptionApplication other : table.getAll()) {
                if (other.getAnimalId() == app.getAnimalId()
                        && other.getApplicationId() != app.getApplicationId() && isActive(other)) {
                    other.setStatus(REJECTED);
                    table.update(other);
                    rejected++;
                }
            }
            if (rejected > 0) {
                note("رُفض " + rejected + " طلب/طلبات أخرى على نفس الحيوان تلقائياً.");
            }
        }
    }

    private void releaseAnimal(int animalId) throws SQLException {
        if (AnimalStatus.setIf(animals, animalId, AnimalStatus.ADOPTED, AnimalStatus.AVAILABLE)) {
            note("عاد الحيوان " + AnimalStatus.describe(animals.getById(animalId))
                    + " إلى حالة «" + AnimalStatus.arabic(AnimalStatus.AVAILABLE) + "».");
        }
    }

    /** Pending or Approved: the application is still open. */
    public static boolean isActive(AdoptionApplication a) {
        return PENDING.equals(a.getStatus()) || APPROVED.equals(a.getStatus());
    }

    public static boolean isCompleted(AdoptionApplication a) {
        return a != null && COMPLETED.equals(a.getStatus());
    }
}
