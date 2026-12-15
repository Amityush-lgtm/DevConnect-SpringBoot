package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

/*
 * Everything the app can do with projects.
 *
 * Takes DTOs in and gives DTOs back, like DeveloperService.
 *
 * If the project or its owner doesn't exist it throws ResourceNotFoundException (404).
 * If the owner already has a project with the same title it throws DuplicateResourceException (409).
 */
public interface ProjectService {

    // Get every project
    List<ProjectResponseDTO> getAllProjects();

    // Get one project by id
    ProjectResponseDTO getProjectById(Long projectId);

    // Get projects where the owner or a member has this skill (ignores upper/lower case)
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    // Create a new project
    ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO);

    // PUT: replace all the project's fields
    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO);

    // PATCH: change only the fields that were sent
    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO);
}
