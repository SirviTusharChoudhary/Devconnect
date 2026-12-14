package com.devconnect.Devconnect.service.impl;

import com.devconnect.Devconnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.Devconnect.dto.project.ProjectCreateRequest;
import com.devconnect.Devconnect.dto.project.ProjectMemberRequest;
import com.devconnect.Devconnect.dto.project.ProjectMemberResponse;
import com.devconnect.Devconnect.dto.project.ProjectPatchRequest;
import com.devconnect.Devconnect.dto.project.ProjectReplaceRequest;
import com.devconnect.Devconnect.dto.project.ProjectResponse;
import com.devconnect.Devconnect.model.Developer;
import com.devconnect.Devconnect.model.Project;
import com.devconnect.Devconnect.model.ProjectMember;
import com.devconnect.Devconnect.model.ProjectMemberRole;
import com.devconnect.Devconnect.model.Skill;
import com.devconnect.Devconnect.repository.DeveloperRepository;
import com.devconnect.Devconnect.repository.ProjectRepository;
import com.devconnect.Devconnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return toResponse(findProjectOrThrow(projectId));
    }

    @Override
    public ProjectResponse createProject(ProjectCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project request body must not be null");
        }

        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "Project owner");
        String gitHubUrl = normalizeOptional(request.getGitHubUrl());
        validateGitHubUrlUnique(gitHubUrl, null);

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setProjectDescription(request.getProjectDescription());
        project.setProjectOwnerId(owner);
        project.setGitHubUrl(gitHubUrl);
        project.setSkills(skillResolver.resolveSkills(request.getSkills()));
        syncProjectMembers(project, request.getMembers());

        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }
        return toResponseList(projectRepository.findBySkillNameIgnoreCase(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (developerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer id must not be null");
        }
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return toResponseList(projectRepository.findByDeveloperId(developerId));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ProjectReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project request body must not be null");
        }

        Project existing = findProjectOrThrow(projectId);
        Developer owner = resolveDeveloperOrThrow(request.getProjectOwnerId(), "Project owner");

        String gitHubUrl = normalizeOptional(request.getGitHubUrl());
        validateGitHubUrlUnique(gitHubUrl, projectId);

        existing.setProjectTitle(request.getProjectTitle().trim());
        existing.setProjectDescription(request.getProjectDescription());
        existing.setProjectOwnerId(owner);
        existing.setGitHubUrl(gitHubUrl);
        existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        syncProjectMembers(existing, request.getMembers());

        return toResponse(projectRepository.save(existing));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, ProjectPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project patch body must not be null");
        }

        Project existing = findProjectOrThrow(projectId);

        if (request.isProjectTitlePresent()) {
            String title = request.getProjectTitle();
            if (title == null || title.trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'projectTitle' must not be null or blank");
            }
            existing.setProjectTitle(title.trim());
        }
        if (request.isProjectDescriptionPresent()) {
            existing.setProjectDescription(request.getProjectDescription());
        }
        if (request.isProjectOwnerIdPresent()) {
            if (request.getProjectOwnerId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field 'projectOwnerId' must not be null");
            }
            existing.setProjectOwnerId(resolveDeveloperOrThrow(request.getProjectOwnerId(), "Project owner"));
        }
        if (request.isGitHubUrlPresent()) {
            String gitHubUrl = normalizeOptional(request.getGitHubUrl());
            validateGitHubUrlUnique(gitHubUrl, projectId);
            existing.setGitHubUrl(gitHubUrl);
        }
        if (request.isSkillsPresent()) {
            existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }
        if (request.isMembersPresent()) {
            syncProjectMembers(existing, request.getMembers());
        }

        return toResponse(projectRepository.save(existing));
    }

    private Project findProjectOrThrow(Long projectId) {
        if (projectId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project id must not be null");
        }
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found with id: " + projectId));
    }

    private Developer resolveDeveloperOrThrow(Long developerId, String label) {
        if (developerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " id must not be null");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, label + " not found with id: " + developerId));
    }

    private void validateGitHubUrlUnique(String gitHubUrl, Long excludeProjectId) {
        if (gitHubUrl == null) {
            return;
        }
        boolean exists = excludeProjectId == null
                ? projectRepository.existsByGitHubUrlIgnoreCase(gitHubUrl)
                : projectRepository.existsByGitHubUrlIgnoreCaseAndProjectIdNot(gitHubUrl, excludeProjectId);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Project with gitHubUrl already exists: " + gitHubUrl);
        }
    }

    private void syncProjectMembers(Project project, List<ProjectMemberRequest> memberRequests) {
        Map<Long, ProjectMemberRole> desiredMembers = new LinkedHashMap<>();
        if (memberRequests != null) {
            for (ProjectMemberRequest memberRequest : memberRequests) {
                if (memberRequest == null) {
                    continue;
                }
                Long devId = memberRequest.getDeveloperId();
                if (devId == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member developerId must not be null");
                }
                if (desiredMembers.containsKey(devId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate member developerId in project members: " + devId);
                }
                ProjectMemberRole role = memberRequest.getRole() != null
                        ? memberRequest.getRole()
                        : ProjectMemberRole.MEMBER;
                desiredMembers.put(devId, role);
            }
        }

        // Update in-place to avoid Hibernate flush ordering conflicts on (developer_id, project_id) unique constraint.
        Map<Long, ProjectMember> existingByDevId = new LinkedHashMap<>();
        Iterator<ProjectMember> iterator = project.getMembersList().iterator();
        while (iterator.hasNext()) {
            ProjectMember existingMember = iterator.next();
            Long existingDevId = existingMember.getDeveloperId() != null
                    ? existingMember.getDeveloperId().getId()
                    : null;
            if (existingDevId == null || !desiredMembers.containsKey(existingDevId)) {
                iterator.remove();
            } else {
                existingMember.setRole(desiredMembers.get(existingDevId));
                existingByDevId.put(existingDevId, existingMember);
            }
        }

        for (Map.Entry<Long, ProjectMemberRole> entry : desiredMembers.entrySet()) {
            Long devId = entry.getKey();
            if (!existingByDevId.containsKey(devId)) {
                Developer memberDeveloper = resolveDeveloperOrThrow(devId, "Member developer");
                project.addMember(new ProjectMember(memberDeveloper, project, entry.getValue()));
            }
        }
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        response.setGitHubUrl(project.getGitHubUrl());

        Developer owner = project.getProjectOwnerId();
        if (owner != null) {
            response.setOwner(new DeveloperSummaryResponse(
                    owner.getId(),
                    owner.getName(),
                    owner.getEmail(),
                    owner.getCity()
            ));
        }

        List<String> skillNames = new ArrayList<>();
        if (project.getSkills() != null) {
            for (Skill skill : project.getSkills()) {
                if (skill != null && skill.getName() != null) {
                    skillNames.add(skill.getName());
                }
            }
        }
        response.setSkills(skillNames);

        List<ProjectMemberResponse> memberResponses = new ArrayList<>();
        if (project.getMembersList() != null) {
            for (ProjectMember member : project.getMembersList()) {
                if (member != null && member.getDeveloperId() != null) {
                    memberResponses.add(new ProjectMemberResponse(
                            member.getDeveloperId().getId(),
                            member.getDeveloperId().getName(),
                            member.getRole(),
                            member.getJoinedAt()
                    ));
                }
            }
        }
        response.setMembers(memberResponses);

        return response;
    }

    private List<ProjectResponse> toResponseList(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<>();
        if (projects != null) {
            for (Project project : projects) {
                responses.add(toResponse(project));
            }
        }
        return responses;
    }
}
