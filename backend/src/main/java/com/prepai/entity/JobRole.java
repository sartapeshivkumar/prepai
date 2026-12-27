package com.prepai.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "job_roles")
public class JobRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "core_skills", columnDefinition = "TEXT")
    private String coreSkills;

    @Column(name = "avg_salary_range", length = 80)
    private String avgSalaryRange;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public JobRole() {}

    public JobRole(String name, String slug, String description, String coreSkills, String avgSalaryRange) {
        this.name = name;
        this.slug = slug;
        this.description = description;
        this.coreSkills = coreSkills;
        this.avgSalaryRange = avgSalaryRange;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoreSkills() { return coreSkills; }
    public void setCoreSkills(String coreSkills) { this.coreSkills = coreSkills; }
    public String getAvgSalaryRange() { return avgSalaryRange; }
    public void setAvgSalaryRange(String avgSalaryRange) { this.avgSalaryRange = avgSalaryRange; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
