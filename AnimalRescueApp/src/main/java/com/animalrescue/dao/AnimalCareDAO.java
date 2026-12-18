package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.AnimalCare;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "animal_care" table. */
public class AnimalCareDAO implements CareDao {

    @Override
    public List<AnimalCare> getAll() throws SQLException {
        return query("SELECT c.animal_id, c.employee_id FROM animal_care c ORDER BY c.animal_id, c.employee_id");
    }

    /** Finds links by the animal's name or species, or the employee's name or role. */
    @Override
    public List<AnimalCare> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT c.animal_id, c.employee_id FROM animal_care c"
                + " JOIN animal a ON a.animal_id = c.animal_id"
                + " JOIN employee e ON e.employee_id = c.employee_id"
                + " WHERE CAST(c.animal_id AS TEXT) = ? OR CAST(c.employee_id AS TEXT) = ?"
                + " OR a.name ILIKE ? OR a.species ILIKE ? OR e.full_name ILIKE ? OR e.role ILIKE ?"
                + " ORDER BY c.animal_id, c.employee_id",
                keyword.trim(), keyword.trim(), like, like, like, like);
    }

    @Override
    public void insert(AnimalCare link) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO animal_care (animal_id, employee_id) VALUES (?, ?)")) {
            ps.setInt(1, link.getAnimalId());
            ps.setInt(2, link.getEmployeeId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int animalId, int employeeId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM animal_care WHERE animal_id = ? AND employee_id = ?")) {
            ps.setInt(1, animalId);
            ps.setInt(2, employeeId);
            JdbcUtils.requireOneRow(ps.executeUpdate(), animalId);
        }
    }

    private static List<AnimalCare> query(String sql, Object... params) throws SQLException {
        List<AnimalCare> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AnimalCare(rs.getInt("animal_id"), rs.getInt("employee_id")));
                }
            }
        }
        return list;
    }
}
