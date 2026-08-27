package com.attendance.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FacultyDao {

    private final JdbcTemplate jdbcTemplate;

    public FacultyDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean login(String username, String password) {
        List<Integer> ids = jdbcTemplate.query(
                "SELECT id FROM faculty WHERE username = ? AND password = ?",
                (rs, rowNum) -> rs.getInt("id"),
                username, password);
        return !ids.isEmpty();
    }
}
