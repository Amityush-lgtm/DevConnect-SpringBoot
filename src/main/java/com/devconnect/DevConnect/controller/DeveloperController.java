package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * Handles all the developer URLs.
 *
 * The controller only does three things:
 *   1. reads the input (path id, query param or JSON body)
 *   2. calls the service
 *   3. sends back the response with the right status code
 *
 * If the service throws an error (not found, duplicate, ...), the
 * GlobalExceptionHandler turns it into a 404 / 409 / 400 response.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    // Spring gives us the service through the constructor (constructor injection)
    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }


    // GET /api/v1/developers
    // 200 with the list, or 204 if there are no developers yet
    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        List<DeveloperResponseDTO> allDevelopers = developerService.getAllDevelopers();

        if (allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(allDevelopers);
    }

    // GET /api/v1/developers/{id}
    // 200 with the developer, or 404 if the id does not exist
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperByID(id));
    }

    // GET /api/v1/developers/search?skill=Java
    // 200 with matching developers, or 204 if nobody has that skill
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam @NotBlank(message = "skill must not be blank") String skill) {

        List<DeveloperResponseDTO> developersWithSkill = developerService.getDevelopersBySkill(skill);

        if (developersWithSkill.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(developersWithSkill);
    }

    // POST /api/v1/developers
    // 201 with the new developer (and a Location header pointing to it)
    // 400 if the body is invalid, 409 if the email or phone is already used
    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(@Valid @RequestBody CreateDeveloperRequestDTO request) {
        DeveloperResponseDTO responseDTO = developerService.addDeveloper(request);

        // Builds the URL of the new developer, e.g. /api/v1/developers/5
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.getId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    // PUT /api/v1/developers/{id}  (full update - replaces everything)
    // 200, or 400 / 404 / 409
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(@PathVariable Long id,
                                                                 @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    // PATCH /api/v1/developers/{id}  (partial update - only the fields sent)
    // 200, or 400 / 404 / 409
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(@PathVariable Long id,
                                                                @Valid @RequestBody PatchDeveloperRequestDTO request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }

    // GET /api/v1/developers/{id}/projects
    // 200 with the projects this developer owns, 204 if they own none,
    // 404 if the developer does not exist
    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(@PathVariable Long id) {
        List<ProjectResponseDTO> projects = developerService.getProjectsByDeveloperId(id);

        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

}
