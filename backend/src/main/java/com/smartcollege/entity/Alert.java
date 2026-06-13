package com.smartcollege.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "parent_alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(name = "attendance_percentage", nullable = false)
    private Double attendancePercentage;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING, WARNING_SENT, Parent_Contacted

    @Column(name = "faculty_notified", nullable = false)
    private Boolean facultyNotified = true;

    @Column(name = "warning_sent", nullable = false)
    private Boolean warningSent = false;

    @Column(name = "parent_sms_sent", nullable = false)
    private Boolean parentSmsSent = false;

    @Column(name = "parent_call_initiated", nullable = false)
    private Boolean parentCallInitiated = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Alert() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Double getAttendancePercentage() { return attendancePercentage; }
    public void setAttendancePercentage(Double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getFacultyNotified() { return facultyNotified; }
    public void setFacultyNotified(Boolean facultyNotified) { this.facultyNotified = facultyNotified; }
    public Boolean getWarningSent() { return warningSent; }
    public void setWarningSent(Boolean warningSent) { this.warningSent = warningSent; }
    public Boolean getParentSmsSent() { return parentSmsSent; }
    public void setParentSmsSent(Boolean parentSmsSent) { this.parentSmsSent = parentSmsSent; }
    public Boolean getParentCallInitiated() { return parentCallInitiated; }
    public void setParentCallInitiated(Boolean parentCallInitiated) { this.parentCallInitiated = parentCallInitiated; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
