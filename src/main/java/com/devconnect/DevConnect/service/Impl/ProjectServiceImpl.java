package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsByTeamSkill(skill.trim())
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        if (projectRepository.existsByOwner_DeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw duplicateTitle(owner, title);
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus() != null ? requestDTO.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(requestDTO.getOwnerId());
        String title = requestDTO.getTitle().trim();

        ensureTitleAvailable(owner, title, projectId);

        // Full update: every field is overwritten.
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(owner);

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);

        // Partial update: only fields that were sent (non-null) are changed.
        Developer owner = requestDTO.getOwnerId() != null
                ? findDeveloperOrThrow(requestDTO.getOwnerId())
                : project.getOwner();
        String title = requestDTO.getTitle() != null
                ? requestDTO.getTitle().trim()
                : project.getTitle();

        if (requestDTO.getOwnerId() != null || requestDTO.getTitle() != null) {
            ensureTitleAvailable(owner, title, projectId);
        }

        project.setOwner(owner);
        project.setTitle(title);
        if (requestDTO.getDescription() != null) {
            project.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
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

    private void ensureTitleAvailable(Developer owner, String title, Long projectId) {
        if (projectRepository.existsByOwner_DeveloperIdAndTitleIgnoreCaseAndProjectIdNot(
                owner.getDeveloperId(), title, projectId)) {
            throw duplicateTitle(owner, title);
        }
    }

    private static DuplicateResourceException duplicateTitle(Developer owner, String title) {
        return new DuplicateResourceException(
                "Developer " + owner.getDeveloperId() + " already owns a project titled '" + title + "'");
    }
}
