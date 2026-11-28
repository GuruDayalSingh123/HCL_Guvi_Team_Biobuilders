package com.healthcare.dao;

import com.healthcare.model.Doctor;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class DoctorDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT u.user_id, u.username, u.full_name, u.email, u.phone, u.password_hash, u.role, u.is_active, "
            + "d.doctor_id, d.specialization FROM doctors d JOIN users u ON u.user_id = d.user_id ";
    private static final String ALL = SELECT + "ORDER BY u.full_name";
    private static final String ACTIVE = SELECT + "WHERE u.is_active = ? ORDER BY u.full_name";
    private static final String BY_ID = SELECT + "WHERE d.doctor_id = ?";
    private static final String BY_USER = SELECT + "WHERE d.user_id = ?";
    private static final String INSERT = "INSERT INTO doctors (user_id, specialization) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE doctors SET specialization = ? WHERE doctor_id = ?";
    private static final String HISTORY =
            "SELECT (SELECT COUNT(*) FROM appointments WHERE doctor_id = ?) "
            + "+ (SELECT COUNT(*) FROM medical_records WHERE doctor_id = ?)";

    private final UserDAO userDAO = new UserDAO();

    private Doctor map(ResultSet row) throws SQLException {
        Doctor doctor = UserDAO.fill(new Doctor(), row);
        doctor.setDoctorId(row.getInt("doctor_id"));
        doctor.setSpecialization(row.getString("specialization"));
        return doctor;
    }

    public List<Doctor> findAll() throws SQLException {
        return query(ALL, this::map);
    }

    public List<Doctor> findActive() throws SQLException {
        return query(ACTIVE, this::map, true);
    }

    public Doctor findById(int doctorId) throws SQLException {
        return queryOne(BY_ID, this::map, doctorId);
    }

    public Doctor findByUserId(int userId) throws SQLException {
        return queryOne(BY_USER, this::map, userId);
    }

    /** Creates the login account and the doctor row in one transaction. */
    public int add(Doctor doctor) throws SQLException {
        return inTransaction(connection -> {
            int userId = userDAO.add(connection, doctor);
            return insert(connection, INSERT, userId, doctor.getSpecialization());
        });
    }

    public void update(Doctor doctor) throws SQLException {
        inTransaction(connection -> {
            userDAO.updateContact(connection, doctor);
            return update(connection, UPDATE, doctor.getSpecialization(), doctor.getDoctorId());
        });
    }

    /** True if the doctor has appointments or medical records that must be kept. */
    public boolean hasHistory(int doctorId) throws SQLException {
        return count(HISTORY, doctorId, doctorId) > 0;
    }
}
