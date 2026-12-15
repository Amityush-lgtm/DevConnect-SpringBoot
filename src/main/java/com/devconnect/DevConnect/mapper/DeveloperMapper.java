package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/*
 * Copies data between the developer DTOs and the Developer entity.
 * Only the service uses this class.
 *
 * The mapper ONLY copies fields. It does not:
 *   - talk to the database
 *   - check any rules (that is the service's job)
 *   - set the id, createdAt or updatedAt (the database / JPA sets those)
 *
 * Skills come in already loaded from the database by the service.
 */
@Component
public class DeveloperMapper {

    // For POST: makes a brand new Developer from the request.
    // We don't set the id or the dates here; they are filled in when it is saved.
    public Developer toEntity(CreateDeveloperRequestDTO dto, List<Skill> skills) {
        Developer developer = new Developer();
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio());
        developer.setCity(blankToNull(dto.getCity()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setGithubInURL(blankToNull(dto.getGitHubUrl()));
        developer.setLinkedInURL(blankToNull(dto.getLinkedInUrl()));
        developer.setSkills(skills);
        return developer;
    }

    // For PUT: overwrites every field on the existing developer.
    // Optional fields that were left out become empty (null).
    public void applyFullUpdate(Developer developer, UpdateDeveloperRequestDTO dto, List<Skill> skills) {
        developer.setName(dto.getName().trim());
        developer.setEmail(dto.getEmail().trim());
        developer.setPhoneNumber(dto.getPhoneNumber().trim());
        developer.setBio(dto.getBio());
        developer.setCity(blankToNull(dto.getCity()));
        developer.setYearsOfExperience(dto.getYearsOfExperience());
        developer.setGithubInURL(blankToNull(dto.getGitHubUrl()));
        developer.setLinkedInURL(blankToNull(dto.getLinkedInUrl()));
        developer.setSkills(skills);
    }

    // For PATCH: only changes the fields that were sent.
    //   - a field that is null (not sent, or sent as null) is left as it is
    //   - an empty string "" clears an optional field (city, gitHubUrl, linkedInUrl)
    //   - skills is null if the request didn't send skills, so we leave them alone
    public void applyPartialUpdate(Developer developer, PatchDeveloperRequestDTO dto, List<Skill> skills) {
        if (dto.getName() != null) {
            developer.setName(dto.getName().trim());
        }
        if (dto.getEmail() != null) {
            developer.setEmail(dto.getEmail().trim());
        }
        if (dto.getPhoneNumber() != null) {
            developer.setPhoneNumber(dto.getPhoneNumber().trim());
        }
        if (dto.getBio() != null) {
            developer.setBio(dto.getBio());
        }
        if (dto.getCity() != null) {
            developer.setCity(blankToNull(dto.getCity()));
        }
        if (dto.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(dto.getYearsOfExperience());
        }
        if (dto.getGitHubUrl() != null) {
            developer.setGithubInURL(blankToNull(dto.getGitHubUrl()));
        }
        if (dto.getLinkedInUrl() != null) {
            developer.setLinkedInURL(blankToNull(dto.getLinkedInUrl()));
        }
        if (skills != null) {
            developer.setSkills(skills);
        }
    }

    // Turns a Developer entity into the JSON we send back.
    // Skills are sent as a simple sorted list of names, e.g. ["Java", "Spring"].
    public DeveloperResponseDTO toResponse(Developer developer) {
        List<String> skillNames = developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(Skill::getName).sorted().toList();

        return new DeveloperResponseDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                developer.getYearsOfExperience(),
                developer.getGithubInURL(),
                developer.getLinkedInURL(),
                skillNames,
                developer.getCreatedAt(),
                developer.getUpdatedAt());
    }

    public List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        return developers.stream().map(this::toResponse).toList();
    }

    // "" or "   " becomes null, anything else is trimmed
    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
