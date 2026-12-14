package com.devconnect.Devconnect.service;

import com.devconnect.Devconnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperReplaceRequest;
import com.devconnect.Devconnect.dto.developer.DeveloperResponse;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDevelopersBySkill(String skill, String name, int count);

    DeveloperResponse createDeveloper(DeveloperCreateRequest request);

    DeveloperResponse replaceDeveloper(Long id, DeveloperReplaceRequest request);

    DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request);
}
