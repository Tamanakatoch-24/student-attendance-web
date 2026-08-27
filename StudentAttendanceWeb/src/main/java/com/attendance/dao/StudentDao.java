package com.attendance.dao;

import com.attendance.exception.InvalidDataException;
import com.attendance.model.Student;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class StudentDao {

    private final JdbcTemplate jdbcTemplate;

    public StudentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Student> rowMapper = (rs, rowNum) -> new Student(
            rs.getString("roll_no"),
            rs.getString("name"),
            rs.getString("class_name"),
            rs.getString("contact")
    );

    public List<Student> findAll() {
        return jdbcTemplate.query("SELECT * FROM students ORDER BY roll_no", rowMapper);
    }

    public Student findByRollNo(String rollNo) {
        List<Student> list = jdbcTemplate.query(
                "SELECT * FROM students WHERE roll_no = ?", rowMapper, rollNo);
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Student> search(String keyword) {
        return jdbcTemplate.query(
                "SELECT * FROM students WHERE roll_no = ? OR name LIKE ?",
                rowMapper, keyword, "%" + keyword + "%");
    }

    public boolean exists(String rollNo) {
        return findByRollNo(rollNo) != null;
    }

    /** True if the roll number + password match what's on file for a student. */
    public boolean authenticate(String rollNo, String password) {
        List<String> matches = jdbcTemplate.query(
                "SELECT roll_no FROM students WHERE roll_no = ? AND password = ?",
                (rs, rowNum) -> rs.getString("roll_no"),
                rollNo, password);
        return !matches.isEmpty();
    }

    public void save(Student student) throws InvalidDataException {
        if (student.getRollNo() == null || student.getRollNo().trim().isEmpty()) {
            throw new InvalidDataException("Roll number cannot be empty.");
        }
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            throw new InvalidDataException("Name cannot be empty.");
        }
        if (exists(student.getRollNo())) {
            throw new InvalidDataException("A student with roll number "
                    + student.getRollNo() + " already exists.");
        }
        // If no password was set for the student portal, default it to their roll number.
        String password = (student.getPassword() == null || student.getPassword().trim().isEmpty())
                ? student.getRollNo()
                : student.getPassword();

        jdbcTemplate.update(
                "INSERT INTO students (roll_no, name, class_name, contact, password) VALUES (?, ?, ?, ?, ?)",
                student.getRollNo(), student.getName(), student.getClassName(), student.getContact(), password);
    }

    public void update(Student student) throws InvalidDataException {
        if (!exists(student.getRollNo())) {
            throw new InvalidDataException("No student found with roll number " + student.getRollNo());
        }
        jdbcTemplate.update(
                "UPDATE students SET name = ?, class_name = ?, contact = ? WHERE roll_no = ?",
                student.getName(), student.getClassName(), student.getContact(), student.getRollNo());
    }

    public void delete(String rollNo) throws InvalidDataException {
        if (!exists(rollNo)) {
            throw new InvalidDataException("No student found with roll number " + rollNo);
        }
        jdbcTemplate.update("DELETE FROM students WHERE roll_no = ?", rollNo);
    }
}
