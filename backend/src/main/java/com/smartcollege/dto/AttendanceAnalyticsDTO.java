package com.smartcollege.dto;

import java.util.Map;

public class AttendanceAnalyticsDTO {
    private int totalClasses;
    private int presentClasses;
    private int absentClasses;
    private double attendancePercentage;
    private Map<String, Double> subjectWisePercentage; // Subject Code -> Percentage

    public AttendanceAnalyticsDTO() {}

    public AttendanceAnalyticsDTO(int totalClasses, int presentClasses, int absentClasses, double attendancePercentage, Map<String, Double> subjectWisePercentage) {
        this.totalClasses = totalClasses;
        this.presentClasses = presentClasses;
        this.absentClasses = absentClasses;
        this.attendancePercentage = attendancePercentage;
        this.subjectWisePercentage = subjectWisePercentage;
    }

    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }
    public int getPresentClasses() { return presentClasses; }
    public void setPresentClasses(int presentClasses) { this.presentClasses = presentClasses; }
    public int getAbsentClasses() { return absentClasses; }
    public void setAbsentClasses(int absentClasses) { this.absentClasses = absentClasses; }
    public double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
    public Map<String, Double> getSubjectWisePercentage() { return subjectWisePercentage; }
    public void setSubjectWisePercentage(Map<String, Double> subjectWisePercentage) { this.subjectWisePercentage = subjectWisePercentage; }
}
