package com.attendance.dao;

import com.attendance.exception.InvalidDataException;
import com.attendance.model.AttendanceRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Repository
public class AttendanceDao {

    public static final double SHORTAGE_THRESHOLD = 75.0;

    private final JdbcTemplate jdbcTemplate;

    public AttendanceDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<AttendanceRecord> rowMapper = (rs, rowNum) -> new AttendanceRecord(
            rs.getInt("id"),
            rs.getString("roll_no"),
            rs.getDate("att_date").toLocalDate(),
            rs.getString("status")
    );

    public void mark(String rollNo, LocalDate date, String status) throws InvalidDataException {
        if (!status.equalsIgnoreCase("Present") && !status.equalsIgnoreCase("Absent")) {
            throw new InvalidDataException("Status must be 'Present' or 'Absent'.");
        }
        jdbcTemplate.update(
                "INSERT INTO attendance (roll_no, att_date, status) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE status = VALUES(status)",
                rollNo, Date.valueOf(date), status);
    }

    public List<AttendanceRecord> findByStudent(String rollNo) {
        return jdbcTemplate.query(
                "SELECT * FROM attendance WHERE roll_no = ? ORDER BY att_date", rowMapper, rollNo);
    }

    /** Returns null (wrapper Double) when there is no attendance data yet. */
    public Double calculatePercentage(String rollNo) {
        List<AttendanceRecord> records = findByStudent(rollNo);
        if (records.isEmpty()) {
            return null;
        }
        long present = records.stream()
                .filter(r -> r.getStatus().equalsIgnoreCase("Present"))
                .count();
        return (present * 100.0) / records.size();
    }

    public boolean hasShortage(String rollNo) {
        Double pct = calculatePercentage(rollNo);
        return pct != null && pct < SHORTAGE_THRESHOLD;
    }

    /** Overall present/total percentage across every attendance row in the system. */
    public Double calculateOverallPercentage() {
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM attendance", Integer.class);
        if (total == null || total == 0) {
            return null;
        }
        Integer present = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM attendance WHERE status = 'Present'", Integer.class);
        return (present == null ? 0 : present) * 100.0 / total;
    }
}
