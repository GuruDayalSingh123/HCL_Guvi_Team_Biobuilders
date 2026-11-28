package com.healthcare.dao;

import com.healthcare.model.MedicalRecord;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MedicalRecordDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT m.record_id, m.patient_id, m.doctor_id, m.record_date, m.diagnosis, m.prescription, m.notes, "
            + "pu.full_name AS patient_name, du.full_name AS doctor_name FROM medical_records m "
            + "JOIN patients p ON p.patient_id = m.patient_id JOIN users pu ON pu.user_id = p.user_id "
            + "JOIN doctors d ON d.doctor_id = m.doctor_id JOIN users du ON du.user_id = d.user_id ";
    private static final String NEWEST_FIRST = "ORDER BY m.record_date DESC, m.record_id DESC";
    private static final String ALL = SELECT + NEWEST_FIRST;
    private static final String BY_PATIENT = SELECT + "WHERE m.patient_id = ? " + NEWEST_FIRST;
    private static final String BY_DOCTOR = SELECT + "WHERE m.doctor_id = ? " + NEWEST_FIRST;
    private static final String BY_ID = SELECT + "WHERE m.record_id = ?";
    private static final String INSERT =
            "INSERT INTO medical_records (patient_id, doctor_id, record_date, diagnosis, prescription, notes) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE medical_records SET diagnosis = ?, prescription = ?, notes = ? WHERE record_id = ?";
    private static final String DELETE = "DELETE FROM medical_records WHERE record_id = ?";

    private MedicalRecord map(ResultSet row) throws SQLException {
        MedicalRecord record = new MedicalRecord();
        record.setRecordId(row.getInt("record_id"));
        record.setPatientId(row.getInt("patient_id"));
        record.setDoctorId(row.getInt("doctor_id"));
        record.setRecordDate(row.getObject("record_date", LocalDate.class));
        record.setDiagnosis(row.getString("diagnosis"));
        record.setPrescription(row.getString("prescription"));
        record.setNotes(row.getString("notes"));
        record.setPatientName(row.getString("patient_name"));
        record.setDoctorName(row.getString("doctor_name"));
        return record;
    }

    public List<MedicalRecord> findAll() throws SQLException {
        return query(ALL, this::map);
    }

    public List<MedicalRecord> findByPatient(int patientId) throws SQLException {
        return query(BY_PATIENT, this::map, patientId);
    }

    public List<MedicalRecord> findByDoctor(int doctorId) throws SQLException {
        return query(BY_DOCTOR, this::map, doctorId);
    }

    public MedicalRecord findById(int recordId) throws SQLException {
        return queryOne(BY_ID, this::map, recordId);
    }

    public int add(MedicalRecord r) throws SQLException {
        return insert(INSERT, r.getPatientId(), r.getDoctorId(), r.getRecordDate(), r.getDiagnosis(),
                r.getPrescription(), r.getNotes());
    }

    public void update(MedicalRecord r) throws SQLException {
        update(UPDATE, r.getDiagnosis(), r.getPrescription(), r.getNotes(), r.getRecordId());
    }

    public void delete(int recordId) throws SQLException {
        update(DELETE, recordId);
    }
}
