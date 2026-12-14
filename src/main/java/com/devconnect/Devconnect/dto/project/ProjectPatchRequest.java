package com.devconnect.Devconnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of a Project.
 *
 * <p>Omitted JSON fields keep their {@code *Present} flag as {@code false} and remain unchanged.
 * Explicit {@code null} handling:
 * <ul>
 *   <li>Required fields ({@code projectTitle}, {@code projectOwnerId}): explicit {@code null} (or blank title) is rejected (400 Bad Request).</li>
 *   <li>Optional nullable fields ({@code projectDescription}, {@code gitHubUrl}): explicit {@code null} clears the value to {@code null}.</li>
 *   <li>Collection fields ({@code skills}, {@code members}): explicit {@code null} clears the collection to an empty list.</li>
 * </ul>
 */
public class ProjectPatchRequest {

    private String projectTitle;
    private boolean projectTitlePresent;

    @Size(max = 1000, message = "Project description cannot exceed 1000 characters")
    private String projectDescription;
    private boolean projectDescriptionPresent;

    private List<String> skills;
    private boolean skillsPresent;

    private Long projectOwnerId;
    private boolean projectOwnerIdPresent;

    private String gitHubUrl;
    private boolean gitHubUrlPresent;

    @Valid
    private List<ProjectMemberRequest> members;
    private boolean membersPresent;

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public boolean isProjectTitlePresent() {
        return projectTitlePresent;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionPresent = true;
    }

    public boolean isProjectDescriptionPresent() {
        return projectDescriptionPresent;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    public boolean isSkillsPresent() {
        return skillsPresent;
    }

    public Long getProjectOwnerId() {
        return projectOwnerId;
    }

    public void setProjectOwnerId(Long projectOwnerId) {
        this.projectOwnerId = projectOwnerId;
        this.projectOwnerIdPresent = true;
    }

    public boolean isProjectOwnerIdPresent() {
        return projectOwnerIdPresent;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlPresent = true;
    }

    public boolean isGitHubUrlPresent() {
        return gitHubUrlPresent;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.membersPresent = true;
    }

    public boolean isMembersPresent() {
        return membersPresent;
    }
}
