package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

// The JSON we send back for a project.
// Used for one project, and also inside lists (List<ProjectResponseDTO>).
// The owner is shown as just ownerId + ownerName, not the whole developer.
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

    // Created by ProjectMapper.toResponse().
    // This class just holds the data. There are no setters, so it can't be changed after it's built.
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

    // Getters: Jackson uses these to build the JSON (each getter becomes one JSON field)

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
