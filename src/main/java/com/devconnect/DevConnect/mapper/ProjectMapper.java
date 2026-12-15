package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between project DTOs and the Project entity. Used only by the service layer.
 *
 * The mapper copies fields and nothing else: it never touches repositories, never checks
 * business rules, and never sets server-managed fields (projectId, createdAt, updatedAt).
 * The owner is resolved by the service through DeveloperRepository and passed in.
 */
@Component
public class ProjectMapper {

    /** Create: builds a NEW entity. Status defaults to OPEN when not sent. */
    public Project toEntity(CreateProjectRequestDTO dto, Developer owner) {
        Project project = new Project();
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        return project;
    }

    /** Full update (PUT): overwrites every permitted field. */
    public void applyFullUpdate(Project project, UpdateProjectRequestDTO dto, Developer owner) {
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus());
        project.setOwner(owner);
    }

    /**
     * Partial update (PATCH): only non-null fields are applied; null means "leave unchanged".
     *
     * @param owner the resolved new owner if the request sent "ownerId", or null to keep the current owner
     */
    public void applyPartialUpdate(Project project, PatchProjectRequestDTO dto, Developer owner) {
        if (dto.getTitle() != null) {
            project.setTitle(dto.getTitle().trim());
        }
        if (dto.getDescription() != null) {
            project.setDescription(dto.getDescription());
        }
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
        if (owner != null) {
            project.setOwner(owner);
        }
    }

    /**
     * Entity → response DTO. The owner is flattened to id + name (no nested entity graph).
     * Must be called inside a transaction, because owner and members are lazily loaded.
     */
    public ProjectResponseDTO toResponse(Project project) {
        Developer owner = project.getOwner();
        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                owner != null ? owner.getDeveloperId() : null,
                owner != null ? owner.getName() : null,
                project.getMembers() == null ? 0 : project.getMembers().size(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(this::toResponse).toList();
    }
}
