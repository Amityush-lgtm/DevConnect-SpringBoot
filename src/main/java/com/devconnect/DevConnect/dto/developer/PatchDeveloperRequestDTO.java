package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/*
 * The JSON body for a partial update (PATCH /api/v1/developers/{id}).
 *
 * Every field is optional. How it works:
 *   - Fields you leave out stay the same.
 *   - Fields you send as null ALSO stay the same (null = "no change").
 *     This way you can't accidentally wipe out a required field like name or email.
 *   - Fields you do send are checked with the same rules as when creating.
 *   - To clear an optional field, send an empty string: "city": ""
 *   - If you send "skills", it replaces the whole list. Send [] to remove all skills.
 *   - id, createdAt and updatedAt can't be changed (extra fields in the JSON are ignored).
 *
 * This has its own class because here nothing is required,
 * while in create and PUT most fields are required.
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
