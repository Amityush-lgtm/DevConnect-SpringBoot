package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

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


    // -------------------------------------------------------------------------
    // Static Factory Method
    // -------------------------------------------------------------------------

    /**
     * Creates a {@link DeveloperResponseDTO} from a {@link Developer} entity.
     *
     * This is a static factory method, not a mapper class. For the scale of
     * DevConnect, in-class mapping is clear and maintainable. If the project
     * grows to need more complex mapping, a dedicated mapper (MapStruct) is
     * the recommended next step.
     *
     * Must be called inside a transaction, because skills are lazily loaded.
     *
     * @param developer the Developer entity loaded from the repository; must not be null
     * @return a fully populated DeveloperResponseDTO
     */
    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.city = developer.getCity();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.gitHubUrl = developer.getGithubInURL();
        response.linkedInUrl = developer.getLinkedInURL();

        if (developer.getSkills() != null) {
            response.skills = developer.getSkills()
                    .stream()
                    .map(Skill::getName)
                    .sorted()
                    .toList();
        } else {
            response.skills = List.of();
        }

        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();

        return response;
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
