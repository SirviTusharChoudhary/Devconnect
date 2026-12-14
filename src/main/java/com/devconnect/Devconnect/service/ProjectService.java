package com.devconnect.Devconnect.service;

import com.devconnect.Devconnect.dto.project.ProjectCreateRequest;
import com.devconnect.Devconnect.dto.project.ProjectPatchRequest;
import com.devconnect.Devconnect.dto.project.ProjectReplaceRequest;
import com.devconnect.Devconnect.dto.project.ProjectResponse;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    ProjectResponse createProject(ProjectCreateRequest request);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse replaceProject(Long projectId, ProjectReplaceRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);
}
