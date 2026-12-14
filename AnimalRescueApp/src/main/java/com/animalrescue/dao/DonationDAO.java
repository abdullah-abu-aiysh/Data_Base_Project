package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.Donation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "donation" table. donor_id is NULL for an anonymous donation. */
public class DonationDAO implements CrudDao<Donation> {

    private static final String COLUMNS = "n.donation_id, n.donor_id, n.donation_date, n.donation_type, "
            + "n.amount_or_estimated_value, n.description";

    @Override
    public List<Donation> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM donation n ORDER BY n.donation_id");
    }

    @Override
    public Donation getById(int id) throws SQLException {
        List<Donation> rows = query("SELECT " + COLUMNS + " FROM donation n WHERE n.donation_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Also finds donations by the donor's name (LEFT JOIN keeps anonymous ones). */
    @Override
    public List<Donation> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM donation n"
                + " LEFT JOIN donor d ON d.donor_id = n.donor_id"
                + " WHERE CAST(n.donation_id AS TEXT) = ? OR n.donation_type ILIKE ? OR n.description ILIKE ?"
                + " OR d.name ILIKE ?"
                + " ORDER BY n.donation_id",
                keyword.trim(), like, like, like);
    }

    @Override
    public void insert(Donation n) throws SQLException {
        String sql = "INSERT INTO donation (donation_id, donor_id, donation_date, donation_type,"
                + " amount_or_estimated_value, description) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, n.getDonationId());
            setFields(ps, n, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Donation n) throws SQLException {
        String sql = "UPDATE donation SET donor_id = ?, donation_date = ?, donation_type = ?,"
                + " amount_or_estimated_value = ?, description = ? WHERE donation_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, n, 1);
            ps.setInt(6, n.getDonationId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), n.getDonationId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM donation WHERE donation_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, Donation n, int first) throws SQLException {
        JdbcUtils.setInteger(ps, first, n.getDonorId());
        JdbcUtils.setDate(ps, first + 1, n.getDonationDate());
        ps.setString(first + 2, n.getDonationType());
        ps.setBigDecimal(first + 3, n.getAmountOrEstimatedValue());
        JdbcUtils.setText(ps, first + 4, n.getDescription());
    }

    private static List<Donation> query(String sql, Object... params) throws SQLException {
        List<Donation> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Donation(
                            rs.getInt("donation_id"),
                            JdbcUtils.getInteger(rs, "donor_id"),
                            JdbcUtils.getDate(rs, "donation_date"),
                            rs.getString("donation_type"),
                            rs.getBigDecimal("amount_or_estimated_value"),
                            rs.getString("description")));
                }
            }
        }
        return list;
    }
}
