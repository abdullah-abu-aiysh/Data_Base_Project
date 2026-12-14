package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.FosterCaregiver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "foster_caregiver" table. */
public class FosterCaregiverDAO implements CrudDao<FosterCaregiver> {

    private static final String COLUMNS = "caregiver_id, full_name, phone_number, address";

    @Override
    public List<FosterCaregiver> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM foster_caregiver ORDER BY caregiver_id");
    }

    @Override
    public FosterCaregiver getById(int id) throws SQLException {
        List<FosterCaregiver> rows = query("SELECT " + COLUMNS + " FROM foster_caregiver WHERE caregiver_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<FosterCaregiver> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM foster_caregiver"
                + " WHERE CAST(caregiver_id AS TEXT) = ? OR full_name ILIKE ? OR phone_number ILIKE ? OR address ILIKE ?"
                + " ORDER BY caregiver_id",
                keyword.trim(), like, like, like);
    }

    @Override
    public void insert(FosterCaregiver c) throws SQLException {
        String sql = "INSERT INTO foster_caregiver (" + COLUMNS + ") VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getCaregiverId());
            ps.setString(2, c.getFullName());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getAddress());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(FosterCaregiver c) throws SQLException {
        String sql = "UPDATE foster_caregiver SET full_name = ?, phone_number = ?, address = ? WHERE caregiver_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getPhoneNumber());
            ps.setString(3, c.getAddress());
            ps.setInt(4, c.getCaregiverId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), c.getCaregiverId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM foster_caregiver WHERE caregiver_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static List<FosterCaregiver> query(String sql, Object... params) throws SQLException {
        List<FosterCaregiver> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new FosterCaregiver(
                            rs.getInt("caregiver_id"),
                            rs.getString("full_name"),
                            rs.getString("phone_number"),
                            rs.getString("address")));
                }
            }
        }
        return list;
    }
}
