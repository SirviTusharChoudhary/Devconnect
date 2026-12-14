package com.devconnect.Devconnect.service.impl;

import com.devconnect.Devconnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperReplaceRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperResponse;
import com.devconnect.Devconnect.model.Developer;
import com.devconnect.Devconnect.model.Project;
import com.devconnect.Devconnect.model.ProjectMember;
import com.devconnect.Devconnect.model.Skill;
import com.devconnect.Devconnect.repository.DeveloperRepository;
import com.devconnect.Devconnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return toResponse(findDeveloperOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill, String name, int count) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill query parameter must not be blank");
        }
        if (count < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Count query parameter must be zero or positive");
        }

        String trimmedSkill = skill.trim();
        List<Developer> matchedDevelopers;
        if (name != null && !name.isBlank()) {
            matchedDevelopers = developerRepository.findBySkillNameAndNameContainingIgnoreCase(trimmedSkill, name.trim());
        } else {
            matchedDevelopers = developerRepository.findBySkillNameIgnoreCase(trimmedSkill);
        }

        if (count > 0 && matchedDevelopers.size() > count) {
            matchedDevelopers = matchedDevelopers.subList(0, count);
        }

        return toResponseList(matchedDevelopers);
    }

    @Override
    public DeveloperResponse createDeveloper(DeveloperCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer request body must not be null");
        }

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();
        String linkedInUrl = normalizeOptional(request.getLinkedInUrl());
        String githubUrl = normalizeOptional(request.getGithubUrl());

        validateUniqueness(email, phoneNumber, linkedInUrl, githubUrl, null);

        List<Skill> resolvedSkills = skillResolver.resolveSkills(request.getSkills());
        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setPhoneNumber(phoneNumber);
        developer.setEmail(email);
        developer.setBio(request.getBio());
        developer.setCity(request.getCity().trim());
        developer.setLinkedInUrl(linkedInUrl);
        developer.setGithubUrl(githubUrl);
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolvedSkills);

        return toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, DeveloperReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer request body must not be null");
        }

        Developer existing = findDeveloperOrThrow(id);

        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();
        String linkedInUrl = normalizeOptional(request.getLinkedInUrl());
        String githubUrl = normalizeOptional(request.getGithubUrl());

        validateUniqueness(email, phoneNumber, linkedInUrl, githubUrl, id);

        existing.setName(request.getName().trim());
        existing.setPhoneNumber(phoneNumber);
        existing.setEmail(email);
        existing.setBio(request.getBio());
        existing.setCity(request.getCity().trim());
        existing.setLinkedInUrl(linkedInUrl);
        existing.setGithubUrl(githubUrl);
        existing.setYearsOfExperience(request.getYearsOfExperience());
        existing.setSkills(skillResolver.resolveSkills(request.getSkills()));

        return toResponse(developerRepository.save(existing));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer patch body must not be null");
        }

        Developer existing = findDeveloperOrThrow(id);

        if (request.isNamePresent()) {
            existing.setName(requireNonBlank(request.getName(), "name"));
        }
        if (request.isPhoneNumberPresent()) {
            String phoneNumber = requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with phone number already exists: " + phoneNumber);
            }
            existing.setPhoneNumber(phoneNumber);
        }
        if (request.isEmailPresent()) {
            String email = requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with email already exists: " + email);
            }
            existing.setEmail(email);
        }
        if (request.isCityPresent()) {
            existing.setCity(requireNonBlank(request.getCity(), "city"));
        }
        if (request.isBioPresent()) {
            existing.setBio(request.getBio());
        }
        if (request.isLinkedInUrlPresent()) {
            String linkedInUrl = normalizeOptional(request.getLinkedInUrl());
            if (linkedInUrl != null && developerRepository.existsByLinkedInUrlIgnoreCaseAndIdNot(linkedInUrl, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with linkedInUrl already exists: " + linkedInUrl);
            }
            existing.setLinkedInUrl(linkedInUrl);
        }
        if (request.isGithubUrlPresent()) {
            String githubUrl = normalizeOptional(request.getGithubUrl());
            if (githubUrl != null && developerRepository.existsByGithubUrlIgnoreCaseAndIdNot(githubUrl, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with githubUrl already exists: " + githubUrl);
            }
            existing.setGithubUrl(githubUrl);
        }
        if (request.isYearsOfExperiencePresent()) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.isSkillsPresent()) {
            existing.setSkills(skillResolver.resolveSkills(request.getSkills()));
        }

        return toResponse(developerRepository.save(existing));
    }

    private Developer findDeveloperOrThrow(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Developer id must not be null");
        }
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + id));
    }

    private void validateUniqueness(
            String email,
            String phoneNumber,
            String linkedInUrl,
            String githubUrl,
            Long excludeId) {
        boolean emailExists = excludeId == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndIdNot(email, excludeId);
        if (emailExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with email already exists: " + email);
        }

        boolean phoneExists = excludeId == null
                ? developerRepository.existsByPhoneNumber(phoneNumber)
                : developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, excludeId);
        if (phoneExists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with phone number already exists: " + phoneNumber);
        }

        if (linkedInUrl != null) {
            boolean linkedInExists = excludeId == null
                    ? developerRepository.existsByLinkedInUrlIgnoreCase(linkedInUrl)
                    : developerRepository.existsByLinkedInUrlIgnoreCaseAndIdNot(linkedInUrl, excludeId);
            if (linkedInExists) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with linkedInUrl already exists: " + linkedInUrl);
            }
        }

        if (githubUrl != null) {
            boolean githubExists = excludeId == null
                    ? developerRepository.existsByGithubUrlIgnoreCase(githubUrl)
                    : developerRepository.existsByGithubUrlIgnoreCaseAndIdNot(githubUrl, excludeId);
            if (githubExists) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with githubUrl already exists: " + githubUrl);
            }
        }
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Field '" + fieldName + "' must not be null or blank");
        }
        return value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInUrl(developer.getLinkedInUrl());
        response.setGithubUrl(developer.getGithubUrl());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                if (skill != null && skill.getName() != null) {
                    skillNames.add(skill.getName());
                }
            }
        }
        response.setSkills(skillNames);

        List<Long> ownedProjectIds = new ArrayList<>();
        if (developer.getOwnedProjects() != null) {
            for (Project project : developer.getOwnedProjects()) {
                if (project != null && project.getProjectId() != null) {
                    ownedProjectIds.add(project.getProjectId());
                }
            }
        }
        response.setOwnedProjectIds(ownedProjectIds);

        Set<Long> joinedProjectIds = new LinkedHashSet<>();
        if (developer.getJoinedProjects() != null) {
            for (ProjectMember member : developer.getJoinedProjects()) {
                if (member != null && member.getProjectId() != null && member.getProjectId().getProjectId() != null) {
                    joinedProjectIds.add(member.getProjectId().getProjectId());
                }
            }
        }
        response.setJoinedProjectIds(new ArrayList<>(joinedProjectIds));

        return response;
    }

    private List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> responses = new ArrayList<>();
        if (developers != null) {
            for (Developer developer : developers) {
                responses.add(toResponse(developer));
            }
        }
        return responses;
    }
}
