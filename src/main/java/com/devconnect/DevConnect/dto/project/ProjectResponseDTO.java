package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

/**
 * Response body for a project. Used for single-object responses and,
 * as List&lt;ProjectResponseDTO&gt;, for list responses.
 * The owner is flattened to id + name so the Developer entity is never exposed.
 */
public class ProjectResponseDTO {

    private Long id;
    private String title;
    private String description;
    private ProjectStatus status;
    private Long ownerId;
    private String ownerName;
    private int memberCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Creates a {@link ProjectResponseDTO} from a {@link Project} entity.
     * Must be called inside a transaction, because owner and members are lazily loaded.
     */
    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();

        Developer owner = project.getOwner();
        if (owner != null) {
            response.ownerId = owner.getDeveloperId();
            response.ownerName = owner.getName();
        }

        response.memberCount = project.getMembers() == null ? 0 : project.getMembers().size();
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    // ─── Getters (required by Jackson to serialize the response) ───

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
