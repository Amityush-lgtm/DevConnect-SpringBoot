package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/*
 * The JSON body for a partial update (PATCH /api/v1/projects/{id}).
 *
 * Every field is optional. How it works:
 *   - Fields you leave out stay the same.
 *   - Fields you send as null also stay the same (null = "no change").
 *     All project fields are required in the database, so none of them can be cleared.
 *   - Fields you do send are checked with the same rules as when creating.
 *   - Sending ownerId moves the project to that developer (404 if they don't exist).
 *   - id, createdAt and updatedAt can't be changed (extra fields in the JSON are ignored).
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
