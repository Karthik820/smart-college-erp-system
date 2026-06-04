package com.smartcollege.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "semesters")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // e.g. "Semester 1"

    @Column(nullable = false)
    private Integer number;

    @Column(nullable = false)
    private Boolean active = true;

    public Semester() {
    }

    public Semester(Long id, String name, Integer number, Boolean active) {
        this.id = id;
        this.name = name;
        this.number = number;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getNumber() { return number; }
    public void setNumber(Integer number) { this.number = number; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
