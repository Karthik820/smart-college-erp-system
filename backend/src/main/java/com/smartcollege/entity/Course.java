package com.smartcollege.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // e.g. "Bachelor of Engineering in CSE"

    @Column(nullable = false, unique = true)
    private String code; // e.g. "BE-CSE"

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public Course() {
    }

    public Course(Long id, String name, String code, Department department) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.department = department;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}
