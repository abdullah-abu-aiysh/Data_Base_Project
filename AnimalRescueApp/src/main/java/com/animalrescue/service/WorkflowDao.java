package com.animalrescue.service;

import com.animalrescue.dao.CrudDao;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base of the services: a {@link CrudDao} that wraps the plain DAO of a table,
 * checks the shelter's rules and updates the related tables in the same
 * transaction. The screens use it exactly like a DAO (see DaoFactory).
 *
 * After a save, {@link #takeNotes()} tells what else was changed
 * (e.g. "the animal is now adopted"), so the screen can show it.
 */
public abstract class WorkflowDao<T> implements CrudDao<T> {

    protected final CrudDao<T> table;
    private final List<String> notes = new ArrayList<>();

    protected WorkflowDao(CrudDao<T> table) {
        this.table = table;
    }

    @Override
    public List<T> getAll() throws SQLException {
        return table.getAll();
    }

    @Override
    public T getById(int id) throws SQLException {
        return table.getById(id);
    }

    @Override
    public List<T> search(String keyword) throws SQLException {
        return table.search(keyword);
    }

    /** The record as it is saved now; throws when the id does not exist. */
    protected T existing(int id) throws SQLException {
        T old = table.getById(id);
        if (old == null) {
            throw new SQLException("لا يوجد سجل بالرقم " + id + ".", "02000");
        }
        return old;
    }

    protected void note(String text) {
        notes.add(text);
    }

    protected void clearNotes() {
        notes.clear();
    }

    /** What the last save changed in other tables (empty when nothing); clears the list. */
    public List<String> takeNotes() {
        List<String> copy = new ArrayList<>(notes);
        notes.clear();
        return copy;
    }
}
