package com.smartcollege.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "placements")
public class Placement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String company;

    @Column(name = "role_name", nullable = false)
    private String roleName;

    @Column(name = "package_info")
    private String packageInfo;

    @Column(columnDefinition = "TEXT")
    private String eligibility;

    private LocalDateTime deadline;

    public Placement() {}

    public Placement(Long id, String company, String roleName, String packageInfo, String eligibility, LocalDateTime deadline) {
        this.id = id;
        this.company = company;
        this.roleName = roleName;
        this.packageInfo = packageInfo;
        this.eligibility = eligibility;
        this.deadline = deadline;
    }

    public Placement(Long id, String company, String roleName, String packageInfo) {
        this.id = id;
        this.company = company;
        this.roleName = roleName;
        this.packageInfo = packageInfo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getPackageInfo() { return packageInfo; }
    public void setPackageInfo(String packageInfo) { this.packageInfo = packageInfo; }
    public String getEligibility() { return eligibility; }
    public void setEligibility(String eligibility) { this.eligibility = eligibility; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
}
