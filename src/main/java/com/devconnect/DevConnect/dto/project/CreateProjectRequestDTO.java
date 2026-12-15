package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// The JSON body for creating a project (POST /api/v1/projects).
// The owner is sent as just an id (ownerId). The service looks up the real developer.
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    // Optional. If not sent, the project starts as OPEN.
    // Allowed values: OPEN, IN_PROGRESS, COMPLETED, CANCELLED
    private ProjectStatus status;

    @NotNull(message = "Owner id is required")
    @Positive(message = "Owner id must be a positive number")
    private Long ownerId;

    public CreateProjectRequestDTO() {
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
