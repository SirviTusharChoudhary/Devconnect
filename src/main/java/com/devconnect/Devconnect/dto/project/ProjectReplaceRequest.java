package com.devconnect.Devconnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for full replacement (PUT) of an existing Project.
 * All editable fields and relationships are replaced; omitted optional fields are cleared.
 */
public class ProjectReplaceRequest {

    @NotBlank(message = "Project title is required")
    private String projectTitle;

    @Size(max = 1000, message = "Project description cannot exceed 1000 characters")
    private String projectDescription;

    private List<String> skills;

    @NotNull(message = "Project owner ID is required")
    private Long projectOwnerId;

    private String gitHubUrl;

    @Valid
    private List<ProjectMemberRequest> members;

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

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
    }
}
