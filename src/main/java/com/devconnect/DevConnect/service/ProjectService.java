package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

/**
 * Business operations for projects.
 * Works with DTOs at its boundary so entities never leak to the controller.
 *
 * Throws ResourceNotFoundException (404) when a project or its owner does not exist and
 * DuplicateResourceException (409) when the owner already has a project with that title.
 */
public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    /** Returns projects whose owner or any member has the given skill (case insensitive). */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO);

    /** Full update (PUT): replaces every field of the project. */
    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    /** Partial update (PATCH): changes only the fields that were sent. */
    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);
}
