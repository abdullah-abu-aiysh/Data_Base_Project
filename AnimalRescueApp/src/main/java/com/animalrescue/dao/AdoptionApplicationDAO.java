package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.AdoptionApplication;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "adoption_application" table. */
public class AdoptionApplicationDAO implements CrudDao<AdoptionApplication> {

    private static final String COLUMNS = "p.application_id, p.adopter_id, p.animal_id, "
            + "p.application_date, p.status, p.adoption_date";

    @Override
    public List<AdoptionApplication> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM adoption_application p ORDER BY p.application_id");
    }

    @Override
    public AdoptionApplication getById(int id) throws SQLException {
        List<AdoptionApplication> rows = query(
                "SELECT " + COLUMNS + " FROM adoption_application p WHERE p.application_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Also finds applications by the adopter's or the animal's name. */
    @Override
    public List<AdoptionApplication> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM adoption_application p"
                + " JOIN adopter d ON d.adopter_id = p.adopter_id"
                + " JOIN animal a ON a.animal_id = p.animal_id"
                + " WHERE CAST(p.application_id AS TEXT) = ? OR p.status ILIKE ?"
                + " OR d.full_name ILIKE ? OR a.name ILIKE ?"
                + " ORDER BY p.application_id",
                keyword.trim(), like, like, like);
    }

    @Override
    public void insert(AdoptionApplication p) throws SQLException {
        String sql = "INSERT INTO adoption_application (application_id, adopter_id, animal_id,"
                + " application_date, status, adoption_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getApplicationId());
            setFields(ps, p, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(AdoptionApplication p) throws SQLException {
        String sql = "UPDATE adoption_application SET adopter_id = ?, animal_id = ?, application_date = ?,"
                + " status = ?, adoption_date = ? WHERE application_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, p, 1);
            ps.setInt(6, p.getApplicationId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), p.getApplicationId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM adoption_application WHERE application_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, AdoptionApplication p, int first) throws SQLException {
        ps.setInt(first, p.getAdopterId());
        ps.setInt(first + 1, p.getAnimalId());
        JdbcUtils.setDate(ps, first + 2, p.getApplicationDate());
        ps.setString(first + 3, p.getStatus());
        JdbcUtils.setDate(ps, first + 4, p.getAdoptionDate());
    }

    private static List<AdoptionApplication> query(String sql, Object... params) throws SQLException {
        List<AdoptionApplication> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AdoptionApplication(
                            rs.getInt("application_id"),
                            rs.getInt("adopter_id"),
                            rs.getInt("animal_id"),
                            JdbcUtils.getDate(rs, "application_date"),
                            rs.getString("status"),
                            JdbcUtils.getDate(rs, "adoption_date")));
                }
            }
        }
        return list;
    }
}
