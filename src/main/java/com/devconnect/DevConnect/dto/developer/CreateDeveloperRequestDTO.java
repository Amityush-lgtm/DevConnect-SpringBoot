package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

// The JSON body for creating a developer (POST /api/v1/developers).
// There is no id or createdAt here on purpose: the app sets those itself.
// The annotations (@NotBlank, @Email, ...) are the rules each field must follow.
public class CreateDeveloperRequestDTO {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address")
    private String email;

    @NotBlank(message = "Phone Number is required and must not be blank")
    @Pattern(regexp = DeveloperValidation.PHONE_REGEX, message = DeveloperValidation.PHONE_MESSAGE)
    private String phoneNumber;

    @NotBlank(message = "Bio is required and must not be blank")
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    // Optional. This is a GitHub username (not a full link), e.g. "alice-dev".
    // Letters, numbers and single hyphens, max 39 characters (GitHub's own rules).
    @Pattern(regexp = DeveloperValidation.GITHUB_REGEX, message = DeveloperValidation.GITHUB_MESSAGE)
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    // Optional. Skill names like ["Java", "Spring"]. New skill names are created automatically.
    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    public CreateDeveloperRequestDTO() {
        // Empty constructor: Jackson needs it to turn the JSON into this object
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
