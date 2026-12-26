package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.BadRequestException;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository profileRepository;

    public FilmmakerProfileService(FilmmakerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        String name = request.getName().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (profileRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateEmailException("A filmmaker profile with email '" + email + "' already exists.");
        }

        FilmmakerProfile profile = new FilmmakerProfile(
                name,
                email,
                normalizeOptionalText(request.getBio()),
                normalizeTags(request.getTags())
        );

        return toResponse(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return profileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filmmaker profile not found with id: " + id));
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        FilmmakerProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filmmaker profile not found with id: " + id));

        String name = request.getName().trim();
        String email = request.getEmail().trim().toLowerCase();

        profileRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateEmailException("A filmmaker profile with email '" + email + "' already exists.");
                });

        existing.setName(name);
        existing.setEmail(email);
        existing.setBio(normalizeOptionalText(request.getBio()));
        existing.setTags(normalizeTags(request.getTags()));

        return toResponse(profileRepository.save(existing));
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        FilmmakerProfile existing = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filmmaker profile not found with id: " + id));

        if (request.isNameProvided()) {
            if (request.getName() == null || request.getName().isBlank()) {
                throw new BadRequestException("Filmmaker name cannot be null or blank.");
            }
            existing.setName(request.getName().trim());
        }

        if (request.isEmailProvided()) {
            if (request.getEmail() == null || request.getEmail().isBlank()) {
                throw new BadRequestException("Contact email cannot be null or blank.");
            }
            String email = request.getEmail().trim().toLowerCase();
            profileRepository.findByEmailIgnoreCase(email)
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(other -> {
                        throw new DuplicateEmailException("A filmmaker profile with email '" + email + "' already exists.");
                    });
            existing.setEmail(email);
        }

        if (request.isBioProvided()) {
            existing.setBio(normalizeOptionalText(request.getBio()));
        }

        if (request.isTagsProvided()) {
            existing.setTags(normalizeTags(request.getTags()));
        }

        return toResponse(profileRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new BadRequestException("Search query parameter 'tag' must not be blank.");
        }
        return profileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new ArrayList<>(profile.getTags())
        );
    }

    private String normalizeOptionalText(String value) {
        return value == null ? "" : value.trim();
    }

    private Set<String> normalizeTags(Set<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags == null) {
            return normalized;
        }
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new BadRequestException("Tags cannot contain null or blank values.");
            }
            String trimmed = tag.trim();
            if (trimmed.length() > 60) {
                throw new BadRequestException("Each tag must not exceed 60 characters.");
            }
            normalized.add(trimmed);
        }
        return normalized;
    }
}
