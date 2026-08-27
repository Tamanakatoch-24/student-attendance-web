package com.attendance.model;

import java.time.LocalDate;

public class AttendanceRecord {
    private int id;
    private String rollNo;
    private LocalDate date;
    private String status;

    public AttendanceRecord() {
    }

    public AttendanceRecord(int id, String rollNo, LocalDate date, String status) {
        this.id = id;
        this.rollNo = rollNo;
        this.date = date;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }
}
