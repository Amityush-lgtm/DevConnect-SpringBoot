package com.devconnect.DevConnect.dto.project;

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
     * Built by {@link com.devconnect.DevConnect.mapper.ProjectMapper#toResponse}.
     * The DTO is a plain, immutable data holder; it has no knowledge of entities.
     */
    public ProjectResponseDTO(Long id,
                              String title,
                              String description,
                              ProjectStatus status,
                              Long ownerId,
                              String ownerName,
                              int memberCount,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.memberCount = memberCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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
