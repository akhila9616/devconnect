package devconnect.controller;

import devconnect.dto.ProjectCreateRequest;
import devconnect.dto.ProjectPatchRequest;
import devconnect.dto.ProjectReplaceRequest;
import devconnect.dto.ProjectResponse;
import devconnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@RequestBody ProjectCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> findAll() {
        return ResponseEntity.ok(projectService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replace(
            @PathVariable Long id,
            @RequestBody ProjectReplaceRequest request
    ) {
        return ResponseEntity.ok(projectService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> patch(
            @PathVariable Long id,
            @RequestBody ProjectPatchRequest request
    ) {
        return ResponseEntity.ok(projectService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> searchBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.searchBySkill(skill));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<List<ProjectResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(projectService.findByOwnerId(ownerId));
    }
}
