package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * The actual logic for projects.
 *
 * Main rules:
 *   - the owner (ownerId) must be a real developer, otherwise 404
 *   - one developer can't own two projects with the same title, otherwise 409
 *
 * Copying fields between DTOs and entities is done by ProjectMapper.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectMapper.toResponseList(projectRepository.findProjectsByTeamSkill(skill.trim()));
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        // 1. The request only has the owner's id, so we load the real developer first (404 if missing)
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());

        // 2. Check the title rule (409 if this owner already has a project with this title)
        ensureTitleAvailable(owner, requestDTO.getTitle().trim(), null);

        // 3. Build the project, save it, and send it back
        Project project = projectMapper.toEntity(requestDTO, owner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        // Load the existing project so the id and createdAt stay the same
        Project project = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        ensureTitleAvailable(owner, requestDTO.getTitle().trim(), projectId);

        projectMapper.applyFullUpdate(project, requestDTO, owner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        // Load the existing project so the id and createdAt stay the same
        Project project = findProjectOrThrow(projectId);

        // Only look up a new owner if ownerId was sent.
        // null means "keep the current owner".
        Developer newOwner = requestDTO.getOwnerId() != null
                ? findDeveloperOrThrow(requestDTO.getOwnerId())
                : null;

        // If the title or the owner is changing, check the title rule
        // using what the project WILL look like after the update.
        if (newOwner != null || requestDTO.getTitle() != null) {
            Developer resultingOwner = newOwner != null ? newOwner : project.getOwner();
            String resultingTitle = requestDTO.getTitle() != null ? requestDTO.getTitle().trim() : project.getTitle();
            ensureTitleAvailable(resultingOwner, resultingTitle, projectId);
        }

        projectMapper.applyPartialUpdate(project, requestDTO, newOwner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }


    // ---------- Helper methods ----------

    // Find the project, or throw a "not found" error (404)
    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    // Find the developer, or throw a "not found" error (404)
    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    // Throw a 409 if this owner already has a project with this title (ignoring case).
    // projectId is null when creating. When updating it is the project's own id,
    // so the project doesn't count as a duplicate of itself.
    private void ensureTitleAvailable(Developer owner, String title, Long projectId) {
        boolean taken = projectId == null
                ? projectRepository.existsByOwner_DeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)
                : projectRepository.existsByOwner_DeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                        owner.getDeveloperId(), title, projectId);
        if (taken) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'");
        }
    }
}
