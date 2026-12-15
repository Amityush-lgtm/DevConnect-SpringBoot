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

/*
 * Copies data between the project DTOs and the Project entity.
 * Only the service uses this class.
 *
 * Like DeveloperMapper, it ONLY copies fields: no database calls, no rule checks,
 * and it never sets the id, createdAt or updatedAt.
 *
 * The owner comes in already loaded from the database by the service.
 */
@Component
public class ProjectMapper {

    // For POST: makes a brand new Project. If no status was sent, it starts as OPEN.
    public Project toEntity(CreateProjectRequestDTO dto, Developer owner) {
        Project project = new Project();
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        return project;
    }

    // For PUT: overwrites every field on the existing project.
    public void applyFullUpdate(Project project, UpdateProjectRequestDTO dto, Developer owner) {
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription());
        project.setStatus(dto.getStatus());
        project.setOwner(owner);
    }

    // For PATCH: only changes the fields that were sent.
    // A null field is left as it is. owner is null if no new ownerId was sent.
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

    // Turns a Project entity into the JSON we send back.
    // We only send the owner's id and name, not the whole developer object.
    // (Sending the whole object would also send their projects, which send the owner again... forever.)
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
