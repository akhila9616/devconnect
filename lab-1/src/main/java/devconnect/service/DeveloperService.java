package devconnect.service;

import devconnect.dto.DeveloperCreateRequest;
import devconnect.dto.DeveloperPatchRequest;
import devconnect.dto.DeveloperReplaceRequest;
import devconnect.dto.DeveloperResponse;
import devconnect.entity.Developer;
import devconnect.exception.BadRequestException;
import devconnect.exception.ConflictException;
import devconnect.exception.ResourceNotFoundException;
import devconnect.repository.DeveloperRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperService(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Transactional
    public DeveloperResponse create(DeveloperCreateRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A developer with email '" + email + "' already exists.");
        }

        Developer developer = new Developer(
                name,
                email,
                normalizeOptionalText(request.getBio()),
                normalizeSkills(request.getSkills())
        );
        return toResponse(developerRepository.save(developer));
    }

    @Transactional(readOnly = true)
    public List<DeveloperResponse> findAll() {
        return developerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeveloperResponse findById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
        return toResponse(developer);
    }

    @Transactional
    public DeveloperResponse replace(Long id, DeveloperReplaceRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        String name = requireNonBlank(request.getName(), "name");
        String email = requireNonBlank(request.getEmail(), "email");

        developerRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ConflictException("A developer with email '" + email + "' already exists.");
                });

        existing.setName(name);
        existing.setEmail(email);
        existing.setBio(normalizeOptionalText(request.getBio()));
        existing.setSkills(normalizeSkills(request.getSkills()));

        return toResponse(developerRepository.save(existing));
    }

    @Transactional
    public DeveloperResponse patch(Long id, DeveloperPatchRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        Developer existing = developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));

        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new BadRequestException("name cannot be null or blank.");
            }
            existing.setName(request.getName().trim());
        }

        if (request.isEmailProvided()) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new BadRequestException("email cannot be null or blank.");
            }
            String email = request.getEmail().trim();
            developerRepository.findByEmailIgnoreCase(email)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new ConflictException("A developer with email '" + email + "' already exists.");
                    });
            existing.setEmail(email);
        }

        if (request.isBioProvided()) {
            existing.setBio(normalizeOptionalText(request.getBio()));
        }

        if (request.isSkillsProvided()) {
            existing.setSkills(normalizeSkills(request.getSkills()));
        }

        return toResponse(developerRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<DeveloperResponse> searchBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Query parameter 'skill' must not be blank.");
        }
        return developerRepository.findDistinctBySkill(skill.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private DeveloperResponse toResponse(Developer developer) {
        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getBio(),
                new ArrayList<>(developer.getSkills()),
                developer.getCreatedAt()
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
