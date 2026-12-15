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

/**
 * Business logic for projects: resolves the owner through DeveloperRepository (404 if missing),
 * applies the duplicate-title rule (409), and delegates all DTO ⇄ entity conversion to
 * {@link ProjectMapper}.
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
        // Resolve the related entity through its repository before assigning it.
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        ensureTitleAvailable(owner, requestDTO.getTitle().trim(), null);

        Project project = projectMapper.toEntity(requestDTO, owner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        // Load the existing entity: its id and createdAt are preserved.
        Project project = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        ensureTitleAvailable(owner, requestDTO.getTitle().trim(), projectId);

        projectMapper.applyFullUpdate(project, requestDTO, owner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        // Load the existing entity: its id and createdAt are preserved.
        Project project = findProjectOrThrow(projectId);

        // Resolve the new owner only if one was sent; null tells the mapper to keep the current owner.
        Developer newOwner = requestDTO.getOwnerId() != null
                ? findDeveloperOrThrow(requestDTO.getOwnerId())
                : null;

        // The title rule depends on the resulting owner + title, so check it if either changes.
        if (newOwner != null || requestDTO.getTitle() != null) {
            Developer resultingOwner = newOwner != null ? newOwner : project.getOwner();
            String resultingTitle = requestDTO.getTitle() != null ? requestDTO.getTitle().trim() : project.getTitle();
            ensureTitleAvailable(resultingOwner, resultingTitle, projectId);
        }

        projectMapper.applyPartialUpdate(project, requestDTO, newOwner);

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    /**
     * Rule: one developer cannot own two projects with the same title (case insensitive).
     *
     * @param projectId the project being updated (excluded from the check), or null on create
     */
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
