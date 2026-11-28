package com.healthcare.dao;

import com.healthcare.model.Patient;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PatientDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT u.user_id, u.username, u.full_name, u.email, u.phone, u.password_hash, u.role, u.is_active, "
            + "p.patient_id, p.date_of_birth, p.gender, p.blood_group, p.address "
            + "FROM patients p JOIN users u ON u.user_id = p.user_id ";
    private static final String ALL = SELECT + "ORDER BY u.full_name";
    private static final String BY_ID = SELECT + "WHERE p.patient_id = ?";
    private static final String BY_USER = SELECT + "WHERE p.user_id = ?";
    // A patient is "assigned" to a doctor through an appointment that was not cancelled.
    private static final String ASSIGNED = SELECT
            + "WHERE EXISTS (SELECT 1 FROM appointments a WHERE a.patient_id = p.patient_id "
            + "AND a.doctor_id = ? AND a.status <> 'CANCELLED') ORDER BY u.full_name";
    private static final String ASSIGNED_COUNT =
            "SELECT COUNT(*) FROM appointments WHERE patient_id = ? AND doctor_id = ? AND status <> 'CANCELLED'";
    private static final String INSERT =
            "INSERT INTO patients (user_id, date_of_birth, gender, blood_group, address) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE patients SET date_of_birth = ?, gender = ?, blood_group = ?, address = ? WHERE patient_id = ?";
    private static final String HISTORY =
            "SELECT (SELECT COUNT(*) FROM appointments WHERE patient_id = ?) "
            + "+ (SELECT COUNT(*) FROM medical_records WHERE patient_id = ?)";

    private final UserDAO userDAO = new UserDAO();

    private Patient map(ResultSet row) throws SQLException {
        Patient patient = UserDAO.fill(new Patient(), row);
        patient.setPatientId(row.getInt("patient_id"));
        patient.setDateOfBirth(row.getObject("date_of_birth", LocalDate.class));
        patient.setGender(row.getString("gender"));
        patient.setBloodGroup(row.getString("blood_group"));
        patient.setAddress(row.getString("address"));
        return patient;
    }

    public List<Patient> findAll() throws SQLException {
        return query(ALL, this::map);
    }

    public List<Patient> findAssignedToDoctor(int doctorId) throws SQLException {
        return query(ASSIGNED, this::map, doctorId);
    }

    public boolean isAssigned(int patientId, int doctorId) throws SQLException {
        return count(ASSIGNED_COUNT, patientId, doctorId) > 0;
    }

    public Patient findById(int patientId) throws SQLException {
        return queryOne(BY_ID, this::map, patientId);
    }

    public Patient findByUserId(int userId) throws SQLException {
        return queryOne(BY_USER, this::map, userId);
    }

    /** Creates the login account and the patient row in one transaction. */
    public int add(Patient patient) throws SQLException {
        return inTransaction(connection -> {
            int userId = userDAO.add(connection, patient);
            return insert(connection, INSERT, userId, patient.getDateOfBirth(), patient.getGender(),
                    patient.getBloodGroup(), patient.getAddress());
        });
    }

    public void update(Patient patient) throws SQLException {
        inTransaction(connection -> {
            userDAO.updateContact(connection, patient);
            return update(connection, UPDATE, patient.getDateOfBirth(), patient.getGender(),
                    patient.getBloodGroup(), patient.getAddress(), patient.getPatientId());
        });
    }

    public boolean hasHistory(int patientId) throws SQLException {
        return count(HISTORY, patientId, patientId) > 0;
    }
}
