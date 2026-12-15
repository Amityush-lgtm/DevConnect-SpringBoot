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

/*
 * The actual logic for developers.
 *
 * The service is where the rules live:
 *   - load data from the database (through the repositories)
 *   - check the rules (does the developer exist? is the email already used?)
 *   - save the changes
 *
 * Copying fields between DTOs and entities is done by the mappers,
 * so this class stays focused on the rules.
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    // When someone sends a skill we don't know yet, we create it with this category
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

    // Note on @Transactional:
    // It keeps the database connection open for the whole method, so lazy fields
    // like a developer's skills can still be loaded while we build the response.
    // readOnly = true just tells Spring this method only reads data.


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
        // 1. Make sure the email and phone number are not already used (otherwise 409)
        ensureEmailAvailable(requestDTO.getEmail().trim(), null);
        ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), null);

        // 2. Turn the request into a new Developer entity
        Developer newDeveloper = developerMapper.toEntity(requestDTO, resolveSkills(requestDTO.getSkills()));

        // 3. Save it and send back the saved version (now it has an id)
        return developerMapper.toResponse(developerRepository.saveAndFlush(newDeveloper));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        // We load the existing developer and change it, instead of making a new one.
        // That way the id and createdAt stay the same.
        Developer developer = findDeveloperOrThrow(developerId);

        // The new email/phone must not belong to a different developer
        ensureEmailAvailable(requestDTO.getEmail().trim(), developerId);
        ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), developerId);

        developerMapper.applyFullUpdate(developer, requestDTO, resolveSkills(requestDTO.getSkills()));

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        // Load the existing developer (keeps the same id and createdAt)
        Developer developer = findDeveloperOrThrow(developerId);

        // Only check email/phone if they were actually sent
        if (requestDTO.getEmail() != null) {
            ensureEmailAvailable(requestDTO.getEmail().trim(), developerId);
        }
        if (requestDTO.getPhoneNumber() != null) {
            ensurePhoneNumberAvailable(requestDTO.getPhoneNumber().trim(), developerId);
        }

        // Only look up skills if they were sent.
        // Passing null to the mapper means "don't touch the skills".
        List<Skill> skills = requestDTO.getSkills() != null ? resolveSkills(requestDTO.getSkills()) : null;
        developerMapper.applyPartialUpdate(developer, requestDTO, skills);

        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // If the developer doesn't exist -> 404.
        // If they exist but own nothing -> empty list (the controller sends 204).
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", developerId);
        }

        // Find all projects whose owner is this developer
        return projectMapper.toResponseList(projectRepository.findByOwner_DeveloperIdOrderByProjectIdAsc(developerId));
    }


    // ---------- Helper methods ----------

    // Find the developer, or throw a "not found" error (404)
    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", developerId));
    }

    // Throw a 409 if the email is already used.
    // developerId is null when creating. When updating it is the developer's own id,
    // so their current email doesn't count as a duplicate.
    private void ensureEmailAvailable(String email, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.existsByEmailIgnoreCase(email)
                : developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId);
        if (taken) {
            throw new DuplicateResourceException("A developer with email '" + email + "' already exists");
        }
    }

    // Same as above, but for the phone number
    private void ensurePhoneNumberAvailable(String phoneNumber, Long developerId) {
        boolean taken = developerId == null
                ? developerRepository.existsByPhoneNumber(phoneNumber)
                : developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId);
        if (taken) {
            throw new DuplicateResourceException("A developer with phone number '" + phoneNumber + "' already exists");
        }
    }

    // Turns skill names like ["Java", "spring"] into Skill entities from the database.
    // - If the skill already exists, we reuse it ("java" matches "Java")
    // - If it doesn't exist yet, we create it
    // - The same name sent twice is only added once
    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null) {
            return new ArrayList<>();
        }

        // Remove repeated names (ignoring case), keeping the order they were sent in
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
