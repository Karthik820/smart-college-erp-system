package com.smartcollege.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "faculty_subject_sections", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"faculty_id", "subject_id", "section_id"})
})
public class FacultySubjectSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "faculty_id", nullable = false)
    private User faculty;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    public FacultySubjectSection() {
    }

    public FacultySubjectSection(User faculty, Subject subject, Section section) {
        this.faculty = faculty;
        this.subject = subject;
        this.section = section;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getFaculty() { return faculty; }
    public void setFaculty(User faculty) { this.faculty = faculty; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public Section getSection() { return section; }
    public void setSection(Section section) { this.section = section; }
}
