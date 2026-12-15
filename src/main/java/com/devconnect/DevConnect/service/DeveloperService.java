package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

/*
 * Everything the app can do with developers.
 *
 * It takes DTOs in and gives DTOs back, so the controller never
 * touches the Developer entity directly.
 *
 * If a developer doesn't exist it throws ResourceNotFoundException (404).
 * If an email or phone number is already used it throws DuplicateResourceException (409).
 */
public interface DeveloperService {

    // Get every developer
    List<DeveloperResponseDTO> getAllDevelopers();

    // Get one developer by id
    DeveloperResponseDTO getDeveloperByID(Long developerId);

    // Get developers who have this skill (ignores upper/lower case)
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    // Create a new developer
    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    // PUT: replace all the developer's fields
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    // PATCH: change only the fields that were sent
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

    // Get the projects this developer owns
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

}
