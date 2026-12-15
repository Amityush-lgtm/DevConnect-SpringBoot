package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

// The JSON we send back for a developer.
// Used for one developer, and also inside lists (List<DeveloperResponseDTO>).
// We never send the Developer entity itself, only this.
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


    // Created by DeveloperMapper.toResponse().
    // This class just holds the data. There are no setters, so it can't be changed after it's built.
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

    // Getters: Jackson uses these to build the JSON (each getter becomes one JSON field)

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

    // Named "gitHubUrl" so it matches the name used in the requests
    public String getGitHubUrl() {
        return gitHubUrl;
    }

    // Named "linkedInUrl" so it matches the name used in the requests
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
