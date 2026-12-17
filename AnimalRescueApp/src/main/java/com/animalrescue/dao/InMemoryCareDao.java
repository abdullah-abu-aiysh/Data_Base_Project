package com.animalrescue.dao;

import static com.animalrescue.dao.InMemoryDao.anyContains;

import com.animalrescue.model.Animal;
import com.animalrescue.model.AnimalCare;
import com.animalrescue.model.Employee;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** In-memory "animal_care" rows, used when there is no db.properties. */
public class InMemoryCareDao implements CareDao {

    private final List<AnimalCare> rows = new ArrayList<>();
    private final CrudDao<Animal> animals;
    private final CrudDao<Employee> employees;

    public InMemoryCareDao(List<AnimalCare> initial, CrudDao<Animal> animals, CrudDao<Employee> employees) {
        rows.addAll(initial);
        this.animals = animals;
        this.employees = employees;
    }

    @Override
    public List<AnimalCare> getAll() {
        List<AnimalCare> list = new ArrayList<>(rows);
        list.sort(Comparator.comparingInt(AnimalCare::getAnimalId).thenComparingInt(AnimalCare::getEmployeeId));
        return list;
    }

    @Override
    public List<AnimalCare> search(String keyword) throws SQLException {
        String k = keyword.trim().toLowerCase();
        List<AnimalCare> result = new ArrayList<>();
        for (AnimalCare c : getAll()) {
            Animal a = animals.getById(c.getAnimalId());
            Employee e = employees.getById(c.getEmployeeId());
            if (String.valueOf(c.getAnimalId()).equals(k) || String.valueOf(c.getEmployeeId()).equals(k)
                    || (a != null && anyContains(k, a.getName(), a.getSpecies()))
                    || (e != null && anyContains(k, e.getFullName(), e.getRole()))) {
                result.add(c);
            }
        }
        return result;
    }

    @Override
    public void insert(AnimalCare link) throws SQLException {
        for (AnimalCare c : rows) {
            if (c.sameKey(link.getAnimalId(), link.getEmployeeId())) {
                throw new SQLException("هذا الربط موجود مسبقاً.", "23505");
            }
        }
        if (animals.getById(link.getAnimalId()) == null || employees.getById(link.getEmployeeId()) == null) {
            throw new SQLException("الحيوان أو الموظف غير موجود.", "23503");
        }
        rows.add(link);
    }

    @Override
    public void delete(int animalId, int employeeId) throws SQLException {
        if (!rows.removeIf(c -> c.sameKey(animalId, employeeId))) {
            throw new SQLException("هذا الربط غير موجود.", "02000");
        }
    }
}
