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

/*
 * Handles all the project URLs.
 * Same idea as DeveloperController: read the input, call the service,
 * send back the response. Errors are handled by GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects
    // 200 with the list, or 204 if there are no projects yet
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        List<ProjectResponseDTO> projects = projectService.getAllProjects();

        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

    // GET /api/v1/projects/{id}
    // 200 with the project, or 404 if the id does not exist
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // GET /api/v1/projects/search?skill=Java
    // Finds projects where the owner (or a member) has this skill.
    // 200 with the projects, or 204 if none match
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(
            @RequestParam @NotBlank(message = "skill must not be blank") String skill) {

        List<ProjectResponseDTO> projects = projectService.getProjectsBySkill(skill);

        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(projects);
    }

    // POST /api/v1/projects
    // 201 with the new project (and a Location header)
    // 400 if the body is invalid, 404 if the owner does not exist,
    // 409 if this owner already has a project with the same title
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(@Valid @RequestBody CreateProjectRequestDTO request) {
        ProjectResponseDTO responseDTO = projectService.addProject(request);

        // Builds the URL of the new project, e.g. /api/v1/projects/3
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(responseDTO.getId())
                .toUri();

        return ResponseEntity.created(location).body(responseDTO);
    }

    // PUT /api/v1/projects/{id}  (full update - replaces everything)
    // 200, or 400 / 404 / 409
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                             @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    // PATCH /api/v1/projects/{id}  (partial update - only the fields sent)
    // 200, or 400 / 404 / 409
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                            @Valid @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }
}
