package com.devconnect.Devconnect.dto.project;

import com.devconnect.Devconnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * Request item representing a member assignment (developer ID + role) on a Project.
 */
public class ProjectMemberRequest {

    @NotNull(message = "Member developerId is required")
    private Long developerId;

    private ProjectMemberRole role;

    public ProjectMemberRequest() {
    }

    public ProjectMemberRequest(Long developerId, ProjectMemberRole role) {
        this.developerId = developerId;
        this.role = role;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
