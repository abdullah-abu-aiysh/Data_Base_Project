package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "employee" table. */
public class EmployeeDAO implements CrudDao<Employee> {

    private static final String COLUMNS = "employee_id, full_name, phone_number, address, role, email";

    @Override
    public List<Employee> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM employee ORDER BY employee_id");
    }

    @Override
    public Employee getById(int id) throws SQLException {
        List<Employee> rows = query("SELECT " + COLUMNS + " FROM employee WHERE employee_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public List<Employee> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM employee"
                + " WHERE CAST(employee_id AS TEXT) = ? OR full_name ILIKE ? OR phone_number ILIKE ?"
                + " OR address ILIKE ? OR role ILIKE ? OR email ILIKE ?"
                + " ORDER BY employee_id",
                keyword.trim(), like, like, like, like, like);
    }

    @Override
    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO employee (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getEmployeeId());
            setFields(ps, e, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Employee e) throws SQLException {
        String sql = "UPDATE employee SET full_name = ?, phone_number = ?, address = ?, role = ?, email = ?"
                + " WHERE employee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, e, 1);
            ps.setInt(6, e.getEmployeeId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), e.getEmployeeId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM employee WHERE employee_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, Employee e, int first) throws SQLException {
        ps.setString(first, e.getFullName());
        ps.setString(first + 1, e.getPhoneNumber());
        ps.setString(first + 2, e.getAddress());
        ps.setString(first + 3, e.getRole());
        ps.setString(first + 4, e.getEmail());
    }

    private static List<Employee> query(String sql, Object... params) throws SQLException {
        List<Employee> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Employee(
                            rs.getInt("employee_id"),
                            rs.getString("full_name"),
                            rs.getString("phone_number"),
                            rs.getString("address"),
                            rs.getString("role"),
                            rs.getString("email")));
                }
            }
        }
        return list;
    }
}
