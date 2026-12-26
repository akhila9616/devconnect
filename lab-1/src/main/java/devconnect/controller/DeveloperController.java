package devconnect.controller;

import devconnect.dto.DeveloperCreateRequest;
import devconnect.dto.DeveloperPatchRequest;
import devconnect.dto.DeveloperReplaceRequest;
import devconnect.dto.DeveloperResponse;
import devconnect.service.DeveloperService;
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
@RequestMapping("/api/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> create(@RequestBody DeveloperCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(developerService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> findAll() {
        return ResponseEntity.ok(developerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replace(
            @PathVariable Long id,
            @RequestBody DeveloperReplaceRequest request
    ) {
        return ResponseEntity.ok(developerService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> patch(
            @PathVariable Long id,
            @RequestBody DeveloperPatchRequest request
    ) {
        return ResponseEntity.ok(developerService.patch(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> searchBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.searchBySkill(skill));
    }
}
