package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

/**
 * Business operations for developers.
 * Works with DTOs at its boundary so entities never leak to the controller.
 *
 * Throws ResourceNotFoundException (404) when a developer does not exist and
 * DuplicateResourceException (409) when an email or phone number is already in use.
 */
public interface DeveloperService {

    /** Returns all the developers present in the database. */
    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    /** Returns developers who have the given skill (case insensitive). */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO);

    /** Full update (PUT): replaces every field of the developer. */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO);

    /** Partial update (PATCH): changes only the fields that were sent. */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO);

    /** Returns the projects owned by the developer, via the Developer.ownedProjects relationship. */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

}
