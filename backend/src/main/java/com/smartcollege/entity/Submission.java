package com.smartcollege.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @Column(nullable = false)
    private String status; // "SUBMITTED", "PENDING", etc.

    @Column(name = "submitted_at")
    private LocalDateTime submissionDate;

    private String grade;
    
    @Column(columnDefinition = "TEXT")
    private String comments;

    public Submission() {}

    public Submission(Long id, User student, Assignment assignment, String status, LocalDateTime submissionDate, String grade, String comments) {
        this.id = id;
        this.student = student;
        this.assignment = assignment;
        this.status = status;
        this.submissionDate = submissionDate;
        this.grade = grade;
        this.comments = comments;
    }

    public Submission(Long id, User student, Assignment assignment, String status, LocalDateTime submissionDate) {
        this.id = id;
        this.student = student;
        this.assignment = assignment;
        this.status = status;
        this.submissionDate = submissionDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Assignment getAssignment() { return assignment; }
    public void setAssignment(Assignment assignment) { this.assignment = assignment; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
