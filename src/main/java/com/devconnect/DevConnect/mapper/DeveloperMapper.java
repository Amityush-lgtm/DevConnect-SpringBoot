package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Converts between developer DTOs and the Developer entity. Used only by the service layer.
 *
 * The mapper copies fields and nothing else: it never touches repositories, never checks
 * business rules, and never sets server-managed fields (developerId, createdAt, updatedAt).
 * Related entities (skills) are resolved by the service through repositories and passed in.
 */
@Component
public class DeveloperMapper {

    /** Create: builds a NEW entity from the request. The id and timestamps are assigned by JPA. */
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

    /** Full update (PUT): overwrites every permitted field; omitted optional fields are cleared. */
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

    /**
     * Partial update (PATCH): only non-null fields are applied; null means "leave unchanged".
     * An empty string clears an optional field.
     *
     * @param skills the resolved skills if the request sent "skills", or null to leave skills unchanged
     */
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

    /**
     * Entity → response DTO. Skills are flattened to a sorted list of names.
     * Must be called inside a transaction, because skills are lazily loaded.
     */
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

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
