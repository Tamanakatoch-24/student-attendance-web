package com.attendance.dao;

import com.attendance.exception.InvalidDataException;
import com.attendance.model.MarksRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MarksDao {

    private final JdbcTemplate jdbcTemplate;

    public MarksDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<MarksRecord> rowMapper = (rs, rowNum) -> new MarksRecord(
            rs.getInt("id"),
            rs.getString("roll_no"),
            rs.getString("subject"),
            rs.getString("mst_no"),
            rs.getDouble("marks_obtained"),
            rs.getDouble("max_marks")
    );

    public void save(MarksRecord record) throws InvalidDataException {
        if (record.getMarksObtained() < 0 || record.getMaxMarks() <= 0) {
            throw new InvalidDataException("Marks must be non-negative and max marks must be positive.");
        }
        if (record.getMarksObtained() > record.getMaxMarks()) {
            throw new InvalidDataException("Marks obtained cannot exceed max marks.");
        }
        jdbcTemplate.update(
                "INSERT INTO marks (roll_no, subject, mst_no, marks_obtained, max_marks) VALUES (?, ?, ?, ?, ?)",
                record.getRollNo(), record.getSubject(), record.getMstNo(),
                record.getMarksObtained(), record.getMaxMarks());
    }

    public List<MarksRecord> findByStudent(String rollNo) {
        return jdbcTemplate.query(
                "SELECT * FROM marks WHERE roll_no = ? ORDER BY subject, mst_no", rowMapper, rollNo);
    }

    /** Returns null (wrapper Double) when the student has no marks entries yet. */
    public Double getAveragePercentage(String rollNo) {
        List<MarksRecord> records = findByStudent(rollNo);
        if (records.isEmpty()) {
            return null;
        }
        double totalObtained = 0;
        double totalMax = 0;
        for (MarksRecord r : records) {
            totalObtained += r.getMarksObtained();
            totalMax += r.getMaxMarks();
        }
        return (totalObtained / totalMax) * 100;
    }

    public int countTotalEntries() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM marks", Integer.class);
        return count == null ? 0 : count;
    }
}
