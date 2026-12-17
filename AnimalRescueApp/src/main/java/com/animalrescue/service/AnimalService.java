package com.animalrescue.service;

import com.animalrescue.dao.CrudDao;
import com.animalrescue.db.Transaction;
import com.animalrescue.model.Animal;
import com.animalrescue.model.FosterPlacement;
import java.sql.SQLException;

/**
 * Animals, with the status rules of the animals screen:
 *  - "Adopted" is set only by completing an adoption application, and
 *    "In Foster Care" only by starting a foster placement, so the status
 *    always matches those tables.
 *  - An animal in foster care leaves that status by entering the placement's end date.
 *  - An adopted animal that is returned to the shelter can be set back to
 *    "Available" (or "Under Treatment") here; it can then be adopted or fostered again.
 */
public class AnimalService extends WorkflowDao<Animal> {

    private final CrudDao<FosterPlacement> placements;

    public AnimalService(CrudDao<Animal> animals, CrudDao<FosterPlacement> placements) {
        super(animals);
        this.placements = placements;
    }

    @Override
    public void insert(Animal a) throws SQLException {
        clearNotes();
        if (isAutomatic(a.getStatus())) {
            throw new WorkflowException("الحيوان الجديد لا يمكن أن تكون حالته «"
                    + AnimalStatus.arabic(a.getStatus()) + "».\n" + howToSet(a.getStatus()));
        }
        table.insert(a);
    }

    @Override
    public void update(Animal a) throws SQLException {
        clearNotes();
        Transaction.run(() -> {
            Animal old = existing(a.getAnimalId());
            String from = old.getStatus();
            String to = a.getStatus();
            if (!to.equals(from)) {
                if (isAutomatic(to)) {
                    throw new WorkflowException("لا يمكن تغيير الحالة يدوياً إلى «"
                            + AnimalStatus.arabic(to) + "».\n" + howToSet(to));
                }
                if (AnimalStatus.IN_FOSTER_CARE.equals(from) && hasOpenPlacement(a.getAnimalId())) {
                    throw new WorkflowException("الحيوان في رعاية مؤقتة مفتوحة.\n"
                            + "لإرجاعه إلى الملجأ أدخل \"تاريخ النهاية\" في شاشة الرعاية المؤقتة،"
                            + " فتتغير حالته تلقائياً.");
                }
                if (AnimalStatus.ADOPTED.equals(from)) {
                    note("سُجّل إرجاع الحيوان إلى الملجأ، ويمكن تبنّيه أو إيداعه من جديد.");
                }
            }
            table.update(a);
            return null;
        });
    }

    @Override
    public void delete(int id) throws SQLException {
        clearNotes();
        table.delete(id);
    }

    private boolean hasOpenPlacement(int animalId) throws SQLException {
        for (FosterPlacement p : placements.getAll()) {
            if (p.getAnimalId() == animalId && FosterService.isOpen(p)) {
                return true;
            }
        }
        return false;
    }

    /** Statuses that only the adoption and foster screens set. */
    public static boolean isAutomatic(String status) {
        return AnimalStatus.ADOPTED.equals(status) || AnimalStatus.IN_FOSTER_CARE.equals(status);
    }

    private static String howToSet(String status) {
        return AnimalStatus.ADOPTED.equals(status)
                ? "هذه الحالة تُضبط تلقائياً عندما يصبح طلب التبني «مكتمل» في شاشة طلبات التبني."
                : "هذه الحالة تُضبط تلقائياً عند إضافة إيداع بلا تاريخ نهاية في شاشة الرعاية المؤقتة.";
    }
}
