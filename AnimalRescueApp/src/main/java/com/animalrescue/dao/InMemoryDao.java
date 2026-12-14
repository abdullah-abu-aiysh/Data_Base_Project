package com.animalrescue.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

/**
 * Implementation of {@link CrudDao} that keeps rows in memory, used when
 * there is no db.properties, so the screens can be shown without a database.
 * Data is lost when the program closes.
 *
 * With db.properties the JDBC classes (AnimalDAO, ...) are used instead.
 */
public class InMemoryDao<T> implements CrudDao<T> {

    private final Map<Integer, T> rows = new LinkedHashMap<>();
    private final ToIntFunction<T> idOf;
    private final BiPredicate<T, String> matches;

    /**
     * @param idOf    returns the primary key of a row
     * @param matches true when a row matches a lower-case search keyword
     * @param initial sample rows (copied from insert_code.txt)
     */
    public InMemoryDao(ToIntFunction<T> idOf, BiPredicate<T, String> matches, List<T> initial) {
        this.idOf = idOf;
        this.matches = matches;
        for (T row : initial) {
            rows.put(idOf.applyAsInt(row), row);
        }
    }

    @Override
    public List<T> getAll() {
        List<T> list = new ArrayList<>(rows.values());
        list.sort(Comparator.comparingInt(idOf));
        return list;
    }

    @Override
    public T getById(int id) {
        return rows.get(id);
    }

    @Override
    public List<T> search(String keyword) {
        String k = keyword.trim().toLowerCase();
        List<T> result = new ArrayList<>();
        for (T row : getAll()) {
            if (String.valueOf(idOf.applyAsInt(row)).equals(k) || matches.test(row, k)) {
                result.add(row);
            }
        }
        return result;
    }

    @Override
    public void insert(T item) throws SQLException {
        int id = idOf.applyAsInt(item);
        if (rows.containsKey(id)) {
            // same SQLState PostgreSQL uses for a primary-key violation
            throw new SQLException("الرقم " + id + " مستخدم مسبقاً.", "23505");
        }
        rows.put(id, item);
    }

    @Override
    public void update(T item) throws SQLException {
        int id = idOf.applyAsInt(item);
        if (!rows.containsKey(id)) {
            throw new SQLException("لا يوجد سجل بالرقم " + id + ".");
        }
        rows.put(id, item);
    }

    @Override
    public void delete(int id) throws SQLException {
        if (rows.remove(id) == null) {
            throw new SQLException("لا يوجد سجل بالرقم " + id + ".");
        }
    }

    /** Helper for search matchers: true when any of the values contains the keyword. */
    public static boolean anyContains(String keyword, Object... values) {
        for (Object v : values) {
            if (v != null && v.toString().toLowerCase().contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
