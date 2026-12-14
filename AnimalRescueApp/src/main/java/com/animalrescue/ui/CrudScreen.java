package com.animalrescue.ui;

import com.animalrescue.dao.CrudDao;

/**
 * What a "manage a table" screen tells {@link CrudController} about its table.
 *
 * @param <T> the model class of the table
 */
public interface CrudScreen<T> {

    CrudDao<T> dao();

    /** Table column titles. */
    String[] columns();

    /** One table row for an item (same order as columns()). */
    Object[] toRow(T item);

    int idOf(T item);

    /** Reads and checks the fields; throws InputException for a wrong value. */
    T readForm() throws InputException;

    /** Copies an item into the fields (the ID field is filled by the controller). */
    void fillForm(T item);

    /** Empties every field except the ID. */
    void clearFields();

    /** Used in messages, e.g. "الحيوان", "التبرع". */
    String entityName();
}
