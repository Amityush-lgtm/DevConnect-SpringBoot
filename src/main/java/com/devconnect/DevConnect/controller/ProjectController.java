package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * HTTP layer for projects. Each method only binds input, delegates to the
 * service and builds the response. Errors (404 / 409 / 400) are turned into
 * responses by GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /api/v1/projects → 200 with the list, or 204 if there are none. */
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        List<ProjectResponseDTO> projects = projectService.getAllProjects();

        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

    /** GET /api/v1/projects/{id} → 200, or 404 if not found. */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    /** GET /api/v1/projects/search?skill=Java → projects whose owner or members have the skill; 204 if none. */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(
            @RequestParam @NotBlank(message = "skill must not be blank") String skill) {

        List<ProjectResponseDTO> projects = projectService.getProjectsBySkill(skill);

        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

    /** POST /api/v1/projects → 201 with Location header, 400 if invalid, 404 if owner missing, 409 if title taken. */
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        ProjectResponseDTO responseDTO = projectService.addProject(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.getId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    /** PUT /api/v1/projects/{id} → 200, 400 if invalid, 404 if project/owner missing, 409 if title taken. */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    /** PATCH /api/v1/projects/{id} → 200, 400 if invalid, 404 if project/owner missing, 409 if title taken. */
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
