package com.healthcare.dao;

import com.healthcare.model.DoctorSchedule;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ScheduleDAO extends BaseDAO {
    private static final String SELECT =
            "SELECT schedule_id, doctor_id, schedule_date, start_time, end_time, is_available FROM doctor_schedules ";
    private static final String FROM_DATE =
            SELECT + "WHERE doctor_id = ? AND schedule_date >= ? ORDER BY schedule_date, start_time";
    private static final String ON_DATE =
            SELECT + "WHERE doctor_id = ? AND schedule_date = ? ORDER BY start_time";
    private static final String BY_ID = SELECT + "WHERE schedule_id = ?";
    private static final String INSERT =
            "INSERT INTO doctor_schedules (doctor_id, schedule_date, start_time, end_time, is_available) "
            + "VALUES (?, ?, ?, ?, ?)";
    private static final String SET_AVAILABLE =
            "UPDATE doctor_schedules SET is_available = ? WHERE schedule_id = ?";
    private static final String DELETE = "DELETE FROM doctor_schedules WHERE schedule_id = ?";

    private DoctorSchedule map(ResultSet row) throws SQLException {
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setScheduleId(row.getInt("schedule_id"));
        schedule.setDoctorId(row.getInt("doctor_id"));
        schedule.setDate(row.getObject("schedule_date", LocalDate.class));
        schedule.setStartTime(row.getObject("start_time", LocalTime.class));
        schedule.setEndTime(row.getObject("end_time", LocalTime.class));
        schedule.setAvailable(row.getBoolean("is_available"));
        return schedule;
    }

    public List<DoctorSchedule> findFrom(int doctorId, LocalDate from) throws SQLException {
        return query(FROM_DATE, this::map, doctorId, from);
    }

    public List<DoctorSchedule> findOn(int doctorId, LocalDate date) throws SQLException {
        return query(ON_DATE, this::map, doctorId, date);
    }

    public DoctorSchedule findById(int scheduleId) throws SQLException {
        return queryOne(BY_ID, this::map, scheduleId);
    }

    public int add(DoctorSchedule s) throws SQLException {
        return insert(INSERT, s.getDoctorId(), s.getDate(), s.getStartTime(), s.getEndTime(), s.isAvailable());
    }

    public void setAvailable(int scheduleId, boolean available) throws SQLException {
        update(SET_AVAILABLE, available, scheduleId);
    }

    public void delete(int scheduleId) throws SQLException {
        update(DELETE, scheduleId);
    }
}
