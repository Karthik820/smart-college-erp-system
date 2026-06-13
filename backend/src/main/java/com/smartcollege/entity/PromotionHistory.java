package com.smartcollege.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "promotion_history")
public class PromotionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_semester_id")
    private Semester fromSemester;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_semester_id")
    private Semester toSemester;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_academic_year_id")
    private AcademicYear fromAcademicYear;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_academic_year_id")
    private AcademicYear toAcademicYear;

    @Column(name = "promoted_at", nullable = false)
    private LocalDateTime promotedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "promoted_by")
    private User promotedBy;

    public PromotionHistory() {
    }

    public PromotionHistory(Long id, User student, Semester fromSemester, Semester toSemester, AcademicYear fromAcademicYear, AcademicYear toAcademicYear, User promotedBy) {
        this.id = id;
        this.student = student;
        this.fromSemester = fromSemester;
        this.toSemester = toSemester;
        this.fromAcademicYear = fromAcademicYear;
        this.toAcademicYear = toAcademicYear;
        this.promotedAt = LocalDateTime.now();
        this.promotedBy = promotedBy;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public Semester getFromSemester() { return fromSemester; }
    public void setFromSemester(Semester fromSemester) { this.fromSemester = fromSemester; }

    public Semester getToSemester() { return toSemester; }
    public void setToSemester(Semester toSemester) { this.toSemester = toSemester; }

    public AcademicYear getFromAcademicYear() { return fromAcademicYear; }
    public void setFromAcademicYear(AcademicYear fromAcademicYear) { this.fromAcademicYear = fromAcademicYear; }

    public AcademicYear getToAcademicYear() { return toAcademicYear; }
    public void setToAcademicYear(AcademicYear toAcademicYear) { this.toAcademicYear = toAcademicYear; }

    public LocalDateTime getPromotedAt() { return promotedAt; }
    public void setPromotedAt(LocalDateTime promotedAt) { this.promotedAt = promotedAt; }

    public User getPromotedBy() { return promotedBy; }
    public void setPromotedBy(User promotedBy) { this.promotedBy = promotedBy; }
}
