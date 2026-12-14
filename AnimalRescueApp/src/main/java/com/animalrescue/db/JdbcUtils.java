package com.animalrescue.db;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/**
 * Small helpers for the JDBC DAOs: NULL-safe setters and getters,
 * and the pattern for ILIKE searches.
 */
public final class JdbcUtils {

    private JdbcUtils() {
    }

    /** Sets an INTEGER parameter, or NULL when value is null. */
    public static void setInteger(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    /** Sets a DATE parameter, or NULL when value is null. */
    public static void setDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setObject(index, value);
        }
    }

    /** Sets a text parameter, or NULL when value is null. */
    public static void setText(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    /** Reads an INTEGER column that may be NULL. */
    public static Integer getInteger(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, Integer.class);
    }

    /** Reads a DATE column that may be NULL. */
    public static LocalDate getDate(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, LocalDate.class);
    }

    /** "%keyword%" for ILIKE, with %, _ and \ in the keyword taken literally. */
    public static String likePattern(String keyword) {
        String escaped = keyword.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    /** Throws when an UPDATE or DELETE changed no row (the ID does not exist). */
    public static void requireOneRow(int changedRows, int id) throws SQLException {
        if (changedRows == 0) {
            throw new SQLException("لا يوجد سجل بالرقم " + id + ".", "02000");
        }
    }
}
