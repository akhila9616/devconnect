package devconnect.service;

import devconnect.dto.ProjectCreateRequest;
import devconnect.dto.ProjectPatchRequest;
import devconnect.dto.ProjectReplaceRequest;
import devconnect.dto.ProjectResponse;
import devconnect.entity.Developer;
import devconnect.entity.Project;
import devconnect.exception.BadRequestException;
import devconnect.exception.ResourceNotFoundException;
import devconnect.repository.DeveloperRepository;
import devconnect.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectService(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Transactional
    public ProjectResponse create(ProjectCreateRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        String title = requireNonBlank(request.getTitle(), "title");
        if (request.getOwnerId() == null) {
            throw new BadRequestException("ownerId is required.");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer owner not found with id: " + request.getOwnerId()));

        Project project = new Project(
                title,
                normalizeOptionalText(request.getDescription()),
                normalizeSkills(request.getSkills()),
                owner
        );
        return toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse replace(Long id, ProjectReplaceRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        String title = requireNonBlank(request.getTitle(), "title");
        if (request.getOwnerId() == null) {
            throw new BadRequestException("ownerId is required.");
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer owner not found with id: " + request.getOwnerId()));

        existing.setTitle(title);
        existing.setDescription(normalizeOptionalText(request.getDescription()));
        existing.setSkills(normalizeSkills(request.getSkills()));
        existing.setOwner(owner);

        return toResponse(projectRepository.save(existing));
    }

    @Transactional
    public ProjectResponse patch(Long id, ProjectPatchRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        if (request.isTitleProvided()) {
            if (request.getTitle() == null || request.getTitle().isBlank()) {
                throw new BadRequestException("title cannot be null or blank.");
            }
            existing.setTitle(request.getTitle().trim());
        }

        if (request.isDescriptionProvided()) {
            existing.setDescription(normalizeOptionalText(request.getDescription()));
        }

        if (request.isSkillsProvided()) {
            existing.setSkills(normalizeSkills(request.getSkills()));
        }

        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) {
                throw new BadRequestException("ownerId cannot be null.");
            }
            Developer owner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Developer owner not found with id: " + request.getOwnerId()));
            existing.setOwner(owner);
        }

        return toResponse(projectRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> searchBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        return projectRepository.findDistinctBySkill(skill.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findByOwnerId(Long ownerId) {
        if (!developerRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Developer owner not found with id: " + ownerId);
        }
        return projectRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                new ArrayList<>(project.getSkills()),
                project.getOwner().getId(),
                project.getOwner().getName(),
                project.getCreatedAt()
        );
    }

    private String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required and must not be blank.");
        }
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        return value == null ? "" : value.trim();
    }

    private Set<String> normalizeSkills(Set<String> skills) {
        Set<String> normalized = new LinkedHashSet<>();
        if (skills == null) {
            return normalized;
        }
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                normalized.add(skill.trim());
            }
        }
        return normalized;
    }
}
