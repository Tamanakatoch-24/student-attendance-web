package com.attendance.model;

/**
 * Represents a Student entity. Has a no-arg constructor + setters so
 * Spring MVC can automatically bind HTML form fields onto this object.
 */
public class Student {
    private String rollNo;
    private String name;
    private String className;
    private String contact;
    private String password;

    public Student() {
    }

    public Student(String rollNo, String name, String className, String contact) {
        this.rollNo = rollNo;
        this.name = name;
        this.className = className;
        this.contact = contact;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
