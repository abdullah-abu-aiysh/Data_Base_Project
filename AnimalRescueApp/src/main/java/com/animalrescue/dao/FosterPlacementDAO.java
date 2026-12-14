package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.FosterPlacement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "foster_placement" table. */
public class FosterPlacementDAO implements CrudDao<FosterPlacement> {

    private static final String COLUMNS = "p.placement_id, p.animal_id, p.caregiver_id, p.start_date, p.end_date";

    @Override
    public List<FosterPlacement> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM foster_placement p ORDER BY p.placement_id");
    }

    @Override
    public FosterPlacement getById(int id) throws SQLException {
        List<FosterPlacement> rows = query("SELECT " + COLUMNS + " FROM foster_placement p WHERE p.placement_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Finds placements by the animal's or the caregiver's name. */
    @Override
    public List<FosterPlacement> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM foster_placement p"
                + " JOIN animal a ON a.animal_id = p.animal_id"
                + " JOIN foster_caregiver c ON c.caregiver_id = p.caregiver_id"
                + " WHERE CAST(p.placement_id AS TEXT) = ? OR a.name ILIKE ? OR c.full_name ILIKE ?"
                + " ORDER BY p.placement_id",
                keyword.trim(), like, like);
    }

    @Override
    public void insert(FosterPlacement p) throws SQLException {
        String sql = "INSERT INTO foster_placement (placement_id, animal_id, caregiver_id, start_date, end_date)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getPlacementId());
            setFields(ps, p, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(FosterPlacement p) throws SQLException {
        String sql = "UPDATE foster_placement SET animal_id = ?, caregiver_id = ?, start_date = ?, end_date = ?"
                + " WHERE placement_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, p, 1);
            ps.setInt(5, p.getPlacementId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), p.getPlacementId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM foster_placement WHERE placement_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, FosterPlacement p, int first) throws SQLException {
        ps.setInt(first, p.getAnimalId());
        ps.setInt(first + 1, p.getCaregiverId());
        JdbcUtils.setDate(ps, first + 2, p.getStartDate());
        JdbcUtils.setDate(ps, first + 3, p.getEndDate());
    }

    private static List<FosterPlacement> query(String sql, Object... params) throws SQLException {
        List<FosterPlacement> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new FosterPlacement(
                            rs.getInt("placement_id"),
                            rs.getInt("animal_id"),
                            rs.getInt("caregiver_id"),
                            JdbcUtils.getDate(rs, "start_date"),
                            JdbcUtils.getDate(rs, "end_date")));
                }
            }
        }
        return list;
    }
}
