package com.animalrescue.dao;

import com.animalrescue.model.AnimalCare;
import java.sql.SQLException;
import java.util.List;

/**
 * Access to the "animal_care" table (employee cares for animal, many-to-many).
 * Its key has two columns, so it has its own small contract instead of CrudDao:
 * a link is added or removed, never edited.
 */
public interface CareDao {

    /** All links, ordered by animal then employee. */
    List<AnimalCare> getAll() throws SQLException;

    /** Links whose animal or employee name (or id) matches the keyword. */
    List<AnimalCare> search(String keyword) throws SQLException;

    /** INSERT INTO animal_care ... (23505 when the link already exists). */
    void insert(AnimalCare link) throws SQLException;

    /** DELETE FROM animal_care WHERE animal_id = ? AND employee_id = ? */
    void delete(int animalId, int employeeId) throws SQLException;
}
