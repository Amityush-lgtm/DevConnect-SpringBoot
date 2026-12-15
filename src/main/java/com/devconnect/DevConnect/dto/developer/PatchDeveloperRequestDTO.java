package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id} (partial update).
 *
 * Contract:
 *  - Omitted fields stay unchanged.
 *  - Explicit null is treated exactly like an omitted field: the value stays unchanged.
 *    (So a required field such as name or email can never be nulled out by PATCH.)
 *  - Fields that ARE sent are validated with the same rules as create.
 *  - To clear an optional field send an empty string: "city": "", "gitHubUrl": "", "linkedInUrl": "".
 *  - "skills", if sent, REPLACES the whole skill list; send [] to remove all skills.
 *  - id, createdAt and updatedAt are server-controlled and cannot be patched
 *    (unknown/extra JSON fields are ignored).
 *
 * Kept separate from the create/PUT DTOs because every field is optional here
 * and the required-field rules do not apply.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = DeveloperValidation.NOT_BLANK_REGEX, message = "Name must not be blank")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Pattern(regexp = DeveloperValidation.NOT_BLANK_REGEX, message = "Email must not be blank")
    private String email;

    @Pattern(regexp = DeveloperValidation.PHONE_REGEX, message = DeveloperValidation.PHONE_MESSAGE)
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    @Pattern(regexp = DeveloperValidation.NOT_BLANK_REGEX, message = "Bio must not be blank")
    private String bio;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(regexp = DeveloperValidation.GITHUB_REGEX, message = DeveloperValidation.GITHUB_MESSAGE)
    private String gitHubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    public PatchDeveloperRequestDTO() {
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
