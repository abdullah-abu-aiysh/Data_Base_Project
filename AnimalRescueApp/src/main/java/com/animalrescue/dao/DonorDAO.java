package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.Donor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "donor" table. Phone, e-mail and address may be NULL. */
public class DonorDAO implements CrudDao<Donor> {

    private static final String COLUMNS = "donor_id, name, phone_number, email, address";

    @Override
    public List<Donor> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM donor ORDER BY donor_id");
    }

    @Override
    public Donor getById(int id) throws SQLException {
        List<Donor> rows = query("SELECT " + COLUMNS + " FROM donor WHERE donor_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Donor> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM donor"
                + " WHERE CAST(donor_id AS TEXT) = ? OR name ILIKE ? OR phone_number ILIKE ?"
                + " OR email ILIKE ? OR address ILIKE ?"
                + " ORDER BY donor_id",
                keyword.trim(), like, like, like, like);
    }

    @Override
    public void insert(Donor d) throws SQLException {
        String sql = "INSERT INTO donor (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, d.getDonorId());
            setFields(ps, d, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Donor d) throws SQLException {
        String sql = "UPDATE donor SET name = ?, phone_number = ?, email = ?, address = ? WHERE donor_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, d, 1);
            ps.setInt(5, d.getDonorId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), d.getDonorId());
        }
    }

    /** Donations of a deleted donor stay, as anonymous (ON DELETE SET NULL). */
    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM donor WHERE donor_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, Donor d, int first) throws SQLException {
        ps.setString(first, d.getName());
        JdbcUtils.setText(ps, first + 1, d.getPhoneNumber());
        JdbcUtils.setText(ps, first + 2, d.getEmail());
        JdbcUtils.setText(ps, first + 3, d.getAddress());
    }

    private static List<Donor> query(String sql, Object... params) throws SQLException {
        List<Donor> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Donor(
                            rs.getInt("donor_id"),
                            rs.getString("name"),
                            rs.getString("phone_number"),
                            rs.getString("email"),
                            rs.getString("address")));
                }
            }
        }
        return list;
    }
}
