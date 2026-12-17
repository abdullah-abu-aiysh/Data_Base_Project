package com.animalrescue.service;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.db.Transaction;
import com.animalrescue.model.Animal;
import com.animalrescue.model.FosterPlacement;
import java.sql.SQLException;

/**
 * Foster placements, kept in step with the animal's status.
 *
 * A placement without an end date is "open": the animal is with the caregiver now.
 *
 * Rules:
 *  1. An open placement can start only for an animal that is "Available" or
 *     "Under Treatment" and has no other open placement (an adopted animal or one
 *     already in foster care cannot be placed).
 *  2. When an open placement is saved: the animal becomes "In Foster Care".
 *  3. When the end date is entered, or an open placement is deleted: the animal
 *     becomes "Available" again (it is back at the shelter).
 *  4. A placement saved with both dates is history only and changes no status.
 * All changes of one save are one transaction.
 */
public class FosterService extends WorkflowDao<FosterPlacement> {

    private final CrudDao<Animal> animals;

    public FosterService(CrudDao<FosterPlacement> placements, CrudDao<Animal> animals) {
        super(placements);
        this.animals = animals;
    }

    @Override
    public void insert(FosterPlacement p) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            check(p, null);
            table.insert(p);
            apply(p, null);
            return null;
        });
    }

    @Override
    public void update(FosterPlacement p) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            FosterPlacement old = existing(p.getPlacementId());
            check(p, old);
            table.update(p);
            apply(p, old);
            return null;
        });
    }

    @Override
    public void delete(int id) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            FosterPlacement old = existing(id);
            table.delete(id);
            if (isOpen(old)) {
                returnToShelter(old.getAnimalId());
            }
            return null;
        });
    }

    // ------------------------------------------------------------ rules

    private void check(FosterPlacement p, FosterPlacement old) throws SQLException {
        Animal animal = AnimalStatus.require(animals, p.getAnimalId());
        if (!isOpen(p) || isSameOpenPlacement(p, old)) {
            return;                              // history only, or nothing changes for the animal
        }
        if (!AnimalStatus.canBeFostered(animal)) {
            throw new WorkflowException("لا يمكن بدء رعاية مؤقتة للحيوان " + AnimalStatus.describe(animal)
                    + " لأن حالته الآن «" + AnimalStatus.arabic(animal.getStatus()) + "».\n"
                    + "الرعاية المؤقتة متاحة فقط للحيوانات التي حالتها «متاح للتبني» أو «تحت العلاج».");
        }
        for (FosterPlacement other : table.getAll()) {
            if (other.getAnimalId() == p.getAnimalId() && other.getPlacementId() != p.getPlacementId()
                    && isOpen(other)) {
                throw new WorkflowException("الحيوان " + AnimalStatus.describe(animal)
                        + " في رعاية مؤقتة مفتوحة (إيداع رقم " + other.getPlacementId() + ").\n"
                        + "أدخل تاريخ النهاية لذلك الإيداع أولاً.");
            }
        }
    }

    private void apply(FosterPlacement p, FosterPlacement old) throws SQLException {
        boolean same = isSameOpenPlacement(p, old);

        // rule 3: the old placement ended (end date entered) or now belongs to another animal
        if (old != null && isOpen(old) && !same) {
            returnToShelter(old.getAnimalId());
        }

        // rule 2: a placement started
        if (isOpen(p) && !same) {
            if (AnimalStatus.set(animals, p.getAnimalId(), AnimalStatus.IN_FOSTER_CARE)) {
                note("تغيّرت حالة الحيوان " + AnimalStatus.describe(animals.getById(p.getAnimalId()))
                        + " إلى «" + AnimalStatus.arabic(AnimalStatus.IN_FOSTER_CARE) + "».");
            }
        }
    }

    private void returnToShelter(int animalId) throws SQLException {
        if (AnimalStatus.setIf(animals, animalId, AnimalStatus.IN_FOSTER_CARE, AnimalStatus.AVAILABLE)) {
            note("عاد الحيوان " + AnimalStatus.describe(animals.getById(animalId))
                    + " إلى الملجأ وحالته الآن «" + AnimalStatus.arabic(AnimalStatus.AVAILABLE) + "».");
        }
    }

    /** True when the placement was already open for this animal before the save. */
    private static boolean isSameOpenPlacement(FosterPlacement p, FosterPlacement old) {
        return old != null && isOpen(old) && isOpen(p) && old.getAnimalId() == p.getAnimalId();
    }

    /** No end date: the animal is with the caregiver now. */
    public static boolean isOpen(FosterPlacement p) {
        return p.getEndDate() == null;
    }
}
