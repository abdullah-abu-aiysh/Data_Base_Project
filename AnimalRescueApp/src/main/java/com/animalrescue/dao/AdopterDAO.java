package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.Adopter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "adopter" table. */
public class AdopterDAO implements CrudDao<Adopter> {

    private static final String COLUMNS = "adopter_id, full_name, phone_number, email, address";

    @Override
    public List<Adopter> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM adopter ORDER BY adopter_id");
    }

    @Override
    public Adopter getById(int id) throws SQLException {
        List<Adopter> rows = query("SELECT " + COLUMNS + " FROM adopter WHERE adopter_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Adopter> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM adopter"
                + " WHERE CAST(adopter_id AS TEXT) = ? OR full_name ILIKE ? OR phone_number ILIKE ?"
                + " OR email ILIKE ? OR address ILIKE ?"
                + " ORDER BY adopter_id",
                keyword.trim(), like, like, like, like);
    }

    @Override
    public void insert(Adopter d) throws SQLException {
        String sql = "INSERT INTO adopter (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getAdopterId());
            setFields(ps, d, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Adopter d) throws SQLException {
        String sql = "UPDATE adopter SET full_name = ?, phone_number = ?, email = ?, address = ? WHERE adopter_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, d, 1);
            ps.setInt(5, d.getAdopterId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), d.getAdopterId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM adopter WHERE adopter_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, Adopter d, int first) throws SQLException {
        ps.setString(first, d.getFullName());
        ps.setString(first + 1, d.getPhoneNumber());
        ps.setString(first + 2, d.getEmail());
        ps.setString(first + 3, d.getAddress());
    }

    private static List<Adopter> query(String sql, Object... params) throws SQLException {
        List<Adopter> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Adopter(
                            rs.getInt("adopter_id"),
                            rs.getString("full_name"),
                            rs.getString("phone_number"),
                            rs.getString("email"),
                            rs.getString("address")));
                }
            }
        }
        return list;
    }
}
