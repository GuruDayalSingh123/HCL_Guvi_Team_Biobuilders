package com.healthcare.dao;

import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class AppointmentDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT a.appointment_id, a.patient_id, a.doctor_id, a.appointment_date, a.appointment_time, "
            + "a.reason, a.status, pu.full_name AS patient_name, du.full_name AS doctor_name, d.specialization "
            + "FROM appointments a "
            + "JOIN patients p ON p.patient_id = a.patient_id JOIN users pu ON pu.user_id = p.user_id "
            + "JOIN doctors d ON d.doctor_id = a.doctor_id JOIN users du ON du.user_id = d.user_id ";
    private static final String NEWEST_FIRST = "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
    private static final String ALL = SELECT + NEWEST_FIRST;
    private static final String BY_DOCTOR = SELECT + "WHERE a.doctor_id = ? " + NEWEST_FIRST;
    private static final String BY_PATIENT = SELECT + "WHERE a.patient_id = ? " + NEWEST_FIRST;
    private static final String BY_ID = SELECT + "WHERE a.appointment_id = ?";
    private static final String INSERT =
            "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    // The old status is part of WHERE, so a change made elsewhere is never silently overwritten.
    private static final String CHANGE_STATUS =
            "UPDATE appointments SET status = ? WHERE appointment_id = ? AND status = ?";
    private static final String BOOKED_TIMES =
            "SELECT appointment_time FROM appointments "
            + "WHERE doctor_id = ? AND appointment_date = ? AND status <> 'CANCELLED'";
    private static final String PATIENT_AT =
            "SELECT COUNT(*) FROM appointments "
            + "WHERE patient_id = ? AND appointment_date = ? AND appointment_time = ? AND status <> 'CANCELLED'";
    private static final String UPCOMING =
            "AND status IN ('PENDING', 'CONFIRMED') "
            + "AND (appointment_date > ? OR (appointment_date = ? AND appointment_time >= ?))";
    private static final String DOCTOR_UPCOMING =
            "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? " + UPCOMING;
    private static final String PATIENT_UPCOMING =
            "SELECT COUNT(*) FROM appointments WHERE patient_id = ? " + UPCOMING;

    private Appointment map(ResultSet row) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(row.getInt("appointment_id"));
        appointment.setPatientId(row.getInt("patient_id"));
        appointment.setDoctorId(row.getInt("doctor_id"));
        appointment.setDate(row.getObject("appointment_date", LocalDate.class));
        appointment.setTime(row.getObject("appointment_time", LocalTime.class));
        appointment.setReason(row.getString("reason"));
        appointment.setStatus(AppointmentStatus.valueOf(row.getString("status")));
        appointment.setPatientName(row.getString("patient_name"));
        appointment.setDoctorName(row.getString("doctor_name"));
        appointment.setDepartment(row.getString("specialization"));
        return appointment;
    }

    public List<Appointment> findAll() throws SQLException {
        return query(ALL, this::map);
    }

    public List<Appointment> findByDoctor(int doctorId) throws SQLException {
        return query(BY_DOCTOR, this::map, doctorId);
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        return query(BY_PATIENT, this::map, patientId);
    }

    public Appointment findById(int appointmentId) throws SQLException {
        return queryOne(BY_ID, this::map, appointmentId);
    }

    public int add(Appointment a) throws SQLException {
        return insert(INSERT, a.getPatientId(), a.getDoctorId(), a.getDate(), a.getTime(),
                a.getReason(), a.getStatus());
    }

    public boolean changeStatus(int appointmentId, AppointmentStatus from, AppointmentStatus to)
            throws SQLException {
        return update(CHANGE_STATUS, to, appointmentId, from) == 1;
    }

    public List<LocalTime> bookedTimes(int doctorId, LocalDate date) throws SQLException {
        return query(BOOKED_TIMES, row -> row.getObject(1, LocalTime.class), doctorId, date);
    }

    public boolean patientBookedAt(int patientId, LocalDate date, LocalTime time) throws SQLException {
        return count(PATIENT_AT, patientId, date, time) > 0;
    }

    public int countUpcomingForDoctor(int doctorId, LocalDateTime from) throws SQLException {
        return count(DOCTOR_UPCOMING, doctorId, from.toLocalDate(), from.toLocalDate(),
                from.toLocalTime().withNano(0));
    }

    public int countUpcomingForPatient(int patientId, LocalDateTime from) throws SQLException {
        return count(PATIENT_UPCOMING, patientId, from.toLocalDate(), from.toLocalDate(),
                from.toLocalTime().withNano(0));
    }
}
