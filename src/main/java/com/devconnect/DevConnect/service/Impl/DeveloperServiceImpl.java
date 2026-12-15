package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for developers: loads entities through repositories, applies the
 * duplicate rules (409) and existence rules (404), and delegates all DTO ⇄ entity
 * conversion to {@link DeveloperMapper} / {@link ProjectMapper}.
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    /** Category given to skills that are created on the fly from a developer request. */
    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;
    private final DeveloperMapper developerMapper;
    private final ProjectMapper projectMapper;

    DeveloperServiceImpl(DeveloperRepository developerRepository,
                         SkillRepository skillRepository,
                         ProjectRepository projectRepository,
                         DeveloperMapper developerMapper,
                         ProjectMapper projectMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
        this.developerMapper = developerMapper;
        this.projectMapper = projectMapper;
    }


    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerMapper.toResponse(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerMapper.toResponseList(developerRepository.findDevelopersBySkill(skill.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        // Duplicate rules → 409 Conflict
        ensureEmailAvailable(requestDTO.getEmail().trim(), null);
        ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), null);

        Developer newDeveloper = developerMapper.toEntity(requestDTO, resolveSkills(requestDTO.getSkills()));

        return developerMapper.toResponse(developerRepository.saveAndFlush(newDeveloper));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        // Load the existing entity: its id and createdAt are preserved.
        Developer developer = findDeveloperOrThrow(developerId);

        ensureEmailAvailable(requestDTO.getEmail().trim(), developerId);
        ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), developerId);

        developerMapper.applyFullUpdate(developer, requestDTO, resolveSkills(requestDTO.getSkills()));

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        // Load the existing entity: its id and createdAt are preserved.
        Developer developer = findDeveloperOrThrow(developerId);

        // Duplicate rules apply only to the unique fields that were actually sent.
        if (requestDTO.getEmail() != null) {
            ensureEmailAvailable(requestDTO.getEmail().trim(), developerId);
        }
        if (requestDTO.getPhoneNumber() != null) {
            ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), developerId);
        }

        // Skills are resolved only if sent; null tells the mapper to leave them unchanged.
        List<Skill> skills = requestDTO.getSkills() != null ? resolveSkills(requestDTO.getSkills()) : null;
        developerMapper.applyPartialUpdate(developer, requestDTO, skills);

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // Missing developer → 404 (an existing developer with no projects → empty list → 204).
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }

        // Query over the Project.owner relationship (the owning side of Developer.ownedProjects).
        return projectMapper.toResponseList(projectRepository.findByOwner_DeveloperIdOrderByProjectIdAsc(developerId));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    /** @param developerId the developer being updated (excluded from the check), or null on create */
    private void ensureEmailAvailable(String email, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId);
        if (taken) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
    }

    /** @param developerId the developer being updated (excluded from the check), or null on create */
    private void ensurePhoneNumberAvailable(String phoneNumber, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.existsByPhoneNumber(phoneNumber)
                : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId);
        if (taken) {
            throw new DuplicateResourceException("A developer with phone number '" + phoneNumber + "' already exists");
        }
    }

    /**
     * Resolves skill names to Skill entities through SkillRepository: existing skills are
     * reused (matched case insensitively), unknown ones are created. Duplicate names are ignored.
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
}
