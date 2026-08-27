package com.attendance.model;

public class MarksRecord {
    private int id;
    private String rollNo;
    private String subject;
    private String mstNo;
    private double marksObtained;
    private double maxMarks;

    public MarksRecord() {
    }

    public MarksRecord(int id, String rollNo, String subject, String mstNo,
                        double marksObtained, double maxMarks) {
        this.id = id;
        this.rollNo = rollNo;
        this.subject = subject;
        this.mstNo = mstNo;
        this.marksObtained = marksObtained;
        this.maxMarks = maxMarks;
    }

    public int getId() {
        return id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public String getSubject() {
        return subject;
    }

    public String getMstNo() {
        return mstNo;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public double getPercentage() {
        return maxMarks == 0 ? 0 : (marksObtained / maxMarks) * 100;
    }
}
