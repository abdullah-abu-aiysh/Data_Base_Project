package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.Animal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "animal" table. */
public class AnimalDAO implements CrudDao<Animal> {

    private static final String COLUMNS = "animal_id, name, species, breed, sex, estimated_age_years, "
            + "arrival_date, status, found_location, rescue_reason";

    @Override
    public List<Animal> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM animal ORDER BY animal_id");
    }

    @Override
    public Animal getById(int id) throws SQLException {
        List<Animal> rows = query("SELECT " + COLUMNS + " FROM animal WHERE animal_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Animal> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM animal"
                + " WHERE CAST(animal_id AS TEXT) = ? OR name ILIKE ? OR species ILIKE ? OR breed ILIKE ?"
                + " OR status ILIKE ? OR found_location ILIKE ? OR rescue_reason ILIKE ?"
                + " ORDER BY animal_id",
                keyword.trim(), like, like, like, like, like, like);
    }

    @Override
    public void insert(Animal a) throws SQLException {
        String sql = "INSERT INTO animal (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, a.getAnimalId());
            setFields(ps, a, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Animal a) throws SQLException {
        String sql = "UPDATE animal SET name = ?, species = ?, breed = ?, sex = ?, estimated_age_years = ?,"
                + " arrival_date = ?, status = ?, found_location = ?, rescue_reason = ? WHERE animal_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, a, 1);
            ps.setInt(10, a.getAnimalId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), a.getAnimalId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM animal WHERE animal_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    /** Sets the 9 non-key columns starting at parameter "first". */
    private static void setFields(PreparedStatement ps, Animal a, int first) throws SQLException {
        JdbcUtils.setText(ps, first, a.getName());
        ps.setString(first + 1, a.getSpecies());
        JdbcUtils.setText(ps, first + 2, a.getBreed());
        JdbcUtils.setText(ps, first + 3, a.getSex());
        JdbcUtils.setInteger(ps, first + 4, a.getEstimatedAgeYears());
        JdbcUtils.setDate(ps, first + 5, a.getArrivalDate());
        ps.setString(first + 6, a.getStatus());
        ps.setString(first + 7, a.getFoundLocation());
        ps.setString(first + 8, a.getRescueReason());
    }

    private static List<Animal> query(String sql, Object... params) throws SQLException {
        List<Animal> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Animal(
                            rs.getInt("animal_id"),
                            rs.getString("name"),
                            rs.getString("species"),
                            rs.getString("breed"),
                            rs.getString("sex"),
                            JdbcUtils.getInteger(rs, "estimated_age_years"),
                            JdbcUtils.getDate(rs, "arrival_date"),
                            rs.getString("status"),
                            rs.getString("found_location"),
                            rs.getString("rescue_reason")));
                }
            }
        }
        return list;
    }
}
