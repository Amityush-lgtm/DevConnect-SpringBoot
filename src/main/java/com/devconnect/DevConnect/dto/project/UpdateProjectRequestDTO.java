package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/*
 * The JSON body for a full update (PUT /api/v1/projects/{id}).
 * PUT replaces everything, so every field is required.
 *
 * This is a different class from CreateProjectRequestDTO because the rules differ:
 * when creating, status is optional (it starts as OPEN), but in PUT it is required.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Status is required (OPEN, IN_PROGRESS, COMPLETED or CANCELLED)")
    private ProjectStatus status;

    @NotNull(message = "Owner id is required")
    @Positive(message = "Owner id must be a positive number")
    private Long ownerId;

    public UpdateProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
