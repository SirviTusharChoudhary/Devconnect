package com.devconnect.Devconnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "project_title", nullable = false)
    private String projectTitle;

    @Column(name = "project_description", length = 1000)
    private String projectDescription;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "project_skills",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer projectOwnerId;

    @Column(name = "project_created_at", nullable = false, updatable = false)
    private LocalDateTime projectCreatedAt;

    @Column(name = "github_url", unique = true)
    private String gitHubUrl;

    @OneToMany(
        mappedBy = "projectId",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL
    )
    @JsonIgnore
    private List<ProjectMember> membersList = new ArrayList<>();

    public Project() {
    }

    public Project(String projectTitle, String projectDescription, Developer projectOwnerId) {
        this();
        this.projectTitle = projectTitle;
        this.projectDescription = projectDescription;
        this.projectOwnerId = projectOwnerId;
    }

    @PrePersist
    protected void onCreate() {
        if (this.projectCreatedAt == null) {
            this.projectCreatedAt = LocalDateTime.now();
        }
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (this.membersList == null) {
            this.membersList = new ArrayList<>();
        }
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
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

    public Developer getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Developer projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMember> getMembersList() {
        return membersList;
    }

    public void setMembersList(List<ProjectMember> membersList) {
        if (this.membersList == null) {
            this.membersList = new ArrayList<>();
        } else {
            this.membersList.clear();
        }
        if (membersList != null) {
            for (ProjectMember member : membersList) {
                if (member != null) {
                    this.membersList.add(member);
                }
            }
        }
    }

    public void addMember(ProjectMember member) {
        if (this.membersList == null) {
            this.membersList = new ArrayList<>();
        }
        if (member != null) {
            this.membersList.add(member);
        }
    }
}
