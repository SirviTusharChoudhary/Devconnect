package com.devconnect.Devconnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "developers")
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "phone_number", unique = true, nullable = false)
    private String phoneNumber;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(length = 1000)
    private String bio;

    @Column(name = "city", nullable = false)
    private String city;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "developer_skills", // join table name
     joinColumns = @JoinColumn(name = "developer_id"),  // foreign key pointing to this (Developer) entity
     inverseJoinColumns = @JoinColumn(name = "skill_id") // fk pointing to the inverse entity (Skill)
    )
    private List<Skill> skills = new ArrayList<>();

    @Column(name = "linkedin_url", unique = true)
    private String linkedInUrl;

    @Column(name = "github_url", unique = true)
    private String githubUrl;

    @Column(name = "years_of_experience")
    private Double yearsOfExperience;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(
        mappedBy = "projectOwnerId",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL
    )
    @JsonIgnore
    private List<Project> ownedProjects = new ArrayList<>();

    @OneToMany(
        mappedBy = "developerId",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL
    )
    @JsonIgnore 
    private List<ProjectMember> joinedProjects = new ArrayList<>();

    public Developer() {
    }

    public Developer(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        } else {
            this.skills.clear();
        }
        if (skills != null) {
            for (Skill skill : skills) {
                if (skill != null) {
                    this.skills.add(skill);
                }
            }
        }
    }

    public void addSkill(Skill skill) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (skill != null) {
            this.skills.add(skill);
        }
    }

    public void addSkills(List<Skill> skills) {
        if (skills == null) {
            return;
        }
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        for (Skill skill : skills) {
            if (skill != null) {
                this.skills.add(skill);
            }
        }
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<Project> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<Project> ownedProjects) {
        this.ownedProjects = ownedProjects != null ? ownedProjects : new ArrayList<>();
    }

    public List<ProjectMember> getJoinedProjects() {
        return joinedProjects;
    }

    public void setJoinedProjects(List<ProjectMember> joinedProjects) {
        this.joinedProjects = joinedProjects != null ? joinedProjects : new ArrayList<>();
    }
}