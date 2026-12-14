package com.animalrescue.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * The contract between the UI and the database layer.
 *
 * The screens (package ui) only talk to this interface. The database team
 * writes one JDBC class per table that implements it, for example:
 *
 *     public class AnimalDAO implements CrudDao<Animal> { ... }
 *
 * and then changes one line in {@link DaoFactory}. No screen has to change.
 *
 * @param <T> a model class (Animal, Employee, Adopter, ...)
 */
public interface CrudDao<T> {

    /** SELECT * FROM table ORDER BY id */
    List<T> getAll() throws SQLException;

    /** SELECT ... WHERE id = ?   (null when not found) */
    T getById(int id) throws SQLException;

    /** SELECT ... WHERE some text columns ILIKE '%keyword%' (or id = keyword) */
    List<T> search(String keyword) throws SQLException;

    /** INSERT INTO table ... */
    void insert(T item) throws SQLException;

    /** UPDATE table SET ... WHERE id = ? */
    void update(T item) throws SQLException;

    /** DELETE FROM table WHERE id = ? */
    void delete(int id) throws SQLException;
}
