package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    /** Category given to skills that are created on the fly from a developer request. */
    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll()
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill.trim())
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();

        // Duplicate checks → 409 Conflict
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new DuplicateResourceException("A developer with phone number '" + phoneNumber + "' already exists");
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName().trim());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setCity(blankToNull(requestDTO.getCity()));
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setGithubInURL(blankToNull(requestDTO.getGitHubUrl()));
        newDeveloper.setLinkedInURL(blankToNull(requestDTO.getLinkedInUrl()));
        newDeveloper.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.saveAndFlush(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        String email = requestDTO.getEmail().trim();
        String phoneNumber = requestDTO.getPhoneNumber().trim();
        ensureEmailAvailable(email, developerId);
        ensurePhoneNumberAvailable(phoneNumber, developerId);

        // Full update: every field is overwritten, omitted optional fields are cleared.
        developer.setName(requestDTO.getName().trim());
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(requestDTO.getBio());
        developer.setCity(blankToNull(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(blankToNull(requestDTO.getGitHubUrl()));
        developer.setLinkedInURL(blankToNull(requestDTO.getLinkedInUrl()));
        developer.setSkills(resolveSkills(requestDTO.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        // Partial update: only fields that were sent (non-null) are changed.
        if (requestDTO.getName() != null) {
            developer.setName(requestDTO.getName().trim());
        }
        if (requestDTO.getEmail() != null) {
            String email = requestDTO.getEmail().trim();
            ensureEmailAvailable(email, developerId);
            developer.setEmail(email);
        }
        if (requestDTO.getPhoneNumber() != null) {
            String phoneNumber = requestDTO.getPhoneNumber().trim();
            ensurePhoneNumberAvailable(phoneNumber, developerId);
            developer.setPhoneNumber(phoneNumber);
        }
        if (requestDTO.getBio() != null) {
            developer.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            developer.setCity(blankToNull(requestDTO.getCity()));
        }
        if (requestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            developer.setGithubInURL(blankToNull(requestDTO.getGitHubUrl()));
        }
        if (requestDTO.getLinkedInUrl() != null) {
            developer.setLinkedInURL(blankToNull(requestDTO.getLinkedInUrl()));
        }
        if (requestDTO.getSkills() != null) {
            developer.setSkills(resolveSkills(requestDTO.getSkills()));
        }

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);

        // Navigates the @OneToMany(mappedBy = "owner") relationship defined on Developer.
        return developer.getOwnedProjects()
                .stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    private void ensureEmailAvailable(String email, Long developerId) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
    }

    private void ensurePhoneNumberAvailable(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("A developer with phone number '" + phoneNumber + "' already exists");
        }
    }

    /**
     * Turns skill names into Skill entities: existing skills are reused (matched
     * case insensitively), unknown ones are created. Duplicate names are ignored.
     */
    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }

        Map<String, String> uniqueNames = new LinkedHashMap<>();
        for (String name : skillNames) {
            String trimmed = name.trim();
            uniqueNames.putIfAbsent(trimmed.toLowerCase(), trimmed);
        }

        List<Skill> skills = new ArrayList<>();
        for (String name : uniqueNames.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_SKILL_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
