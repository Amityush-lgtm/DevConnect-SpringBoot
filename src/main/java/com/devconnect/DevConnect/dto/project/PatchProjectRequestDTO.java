package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 * Every field is optional: only the fields present (non-null) are changed.
 */
public class PatchProjectRequestDTO {

    private static final String NOT_BLANK_REGEX = "(?s).*\\S.*";

    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    @Pattern(regexp = NOT_BLANK_REGEX, message = "Title must not be blank")
    private String title;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Pattern(regexp = NOT_BLANK_REGEX, message = "Description must not be blank")
    private String description;

    private ProjectStatus status;

    @Positive(message = "Owner id must be a positive number")
    private Long ownerId;

    public PatchProjectRequestDTO() {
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
