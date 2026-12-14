package com.animalrescue.dao;

import com.animalrescue.db.DBConnection;
import com.animalrescue.db.JdbcUtils;
import com.animalrescue.model.MedicalRecord;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC access to the "medical_record" table. */
public class MedicalRecordDAO implements CrudDao<MedicalRecord> {

    private static final String COLUMNS = "m.record_id, m.animal_id, m.employee_id, m.examination_date, "
            + "m.diagnosis, m.treatment, m.notes";

    @Override
    public List<MedicalRecord> getAll() throws SQLException {
        return query("SELECT " + COLUMNS + " FROM medical_record m ORDER BY m.record_id");
    }

    @Override
    public MedicalRecord getById(int id) throws SQLException {
        List<MedicalRecord> rows = query("SELECT " + COLUMNS + " FROM medical_record m WHERE m.record_id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Also finds records by the animal's or the employee's name. */
    @Override
    public List<MedicalRecord> search(String keyword) throws SQLException {
        String like = JdbcUtils.likePattern(keyword);
        return query("SELECT " + COLUMNS + " FROM medical_record m"
                + " JOIN animal a ON a.animal_id = m.animal_id"
                + " JOIN employee e ON e.employee_id = m.employee_id"
                + " WHERE CAST(m.record_id AS TEXT) = ? OR m.diagnosis ILIKE ? OR m.treatment ILIKE ?"
                + " OR m.notes ILIKE ? OR a.name ILIKE ? OR e.full_name ILIKE ?"
                + " ORDER BY m.record_id",
                keyword.trim(), like, like, like, like, like);
    }

    @Override
    public void insert(MedicalRecord m) throws SQLException {
        String sql = "INSERT INTO medical_record (record_id, animal_id, employee_id, examination_date,"
                + " diagnosis, treatment, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getRecordId());
            setFields(ps, m, 2);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(MedicalRecord m) throws SQLException {
        String sql = "UPDATE medical_record SET animal_id = ?, employee_id = ?, examination_date = ?,"
                + " diagnosis = ?, treatment = ?, notes = ? WHERE record_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, m, 1);
            ps.setInt(7, m.getRecordId());
            JdbcUtils.requireOneRow(ps.executeUpdate(), m.getRecordId());
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM medical_record WHERE record_id = ?")) {
            ps.setInt(1, id);
            JdbcUtils.requireOneRow(ps.executeUpdate(), id);
        }
    }

    private static void setFields(PreparedStatement ps, MedicalRecord m, int first) throws SQLException {
        ps.setInt(first, m.getAnimalId());
        ps.setInt(first + 1, m.getEmployeeId());
        JdbcUtils.setDate(ps, first + 2, m.getExaminationDate());
        ps.setString(first + 3, m.getDiagnosis());
        ps.setString(first + 4, m.getTreatment());
        JdbcUtils.setText(ps, first + 5, m.getNotes());
    }

    private static List<MedicalRecord> query(String sql, Object... params) throws SQLException {
        List<MedicalRecord> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new MedicalRecord(
                            rs.getInt("record_id"),
                            rs.getInt("animal_id"),
                            rs.getInt("employee_id"),
                            JdbcUtils.getDate(rs, "examination_date"),
                            rs.getString("diagnosis"),
                            rs.getString("treatment"),
                            rs.getString("notes")));
                }
            }
        }
        return list;
    }
}
