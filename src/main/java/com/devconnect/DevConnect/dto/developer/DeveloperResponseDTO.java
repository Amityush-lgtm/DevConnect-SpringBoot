package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response body for a developer. Used for single-object responses and,
 * as List&lt;DeveloperResponseDTO&gt;, for list responses.
 * The Developer entity itself is never returned from a controller.
 */
public class DeveloperResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private Double yearsOfExperience;
    private String gitHubUrl;
    private String linkedInUrl;
    private List<String> skills;    // Flattened from List<Skill> — client gets names only
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    /**
     * Built by {@link com.devconnect.DevConnect.mapper.DeveloperMapper#toResponse}.
     * The DTO is a plain, immutable data holder; it has no knowledge of entities.
     */
    public DeveloperResponseDTO(Long id,
                                String name,
                                String email,
                                String phoneNumber,
                                String bio,
                                String city,
                                Double yearsOfExperience,
                                String gitHubUrl,
                                String linkedInUrl,
                                List<String> skills,
                                LocalDateTime createdAt,
                                LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.bio = bio;
        this.city = city;
        this.yearsOfExperience = yearsOfExperience;
        this.gitHubUrl = gitHubUrl;
        this.linkedInUrl = linkedInUrl;
        this.skills = skills;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // ─── Getters (required by Jackson to serialize the response) ───

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    /** Same JSON name ("gitHubUrl") as in the request DTOs. */
    public String getGitHubUrl() {
        return gitHubUrl;
    }

    /** Same JSON name ("linkedInUrl") as in the request DTOs. */
    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
