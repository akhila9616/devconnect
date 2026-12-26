package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.BadRequestException;
import edu.sst.filmfestivalsubmissionportal.exception.ResourceNotFoundException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository profileRepository;

    public FilmEntryService(
            FilmEntryRepository filmEntryRepository,
            FilmmakerProfileRepository profileRepository
    ) {
        this.filmEntryRepository = filmEntryRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        FilmmakerProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Filmmaker owner not found with id: " + request.getOwnerId()));

        FilmEntry entry = new FilmEntry(
                request.getTitle().trim(),
                normalizeOptionalText(request.getSynopsis()),
                normalizeTags(request.getTags()),
                owner
        );

        return toResponse(filmEntryRepository.save(entry));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return filmEntryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film listing not found with id: " + id));
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        FilmEntry existing = filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film listing not found with id: " + id));

        FilmmakerProfile owner = profileRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Filmmaker owner not found with id: " + request.getOwnerId()));

        existing.setTitle(request.getTitle().trim());
        existing.setSynopsis(normalizeOptionalText(request.getSynopsis()));
        existing.setTags(normalizeTags(request.getTags()));
        existing.setOwner(owner);

        return toResponse(filmEntryRepository.save(existing));
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        FilmEntry existing = filmEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Film listing not found with id: " + id));

        if (request.isTitleProvided()) {
            if (request.getTitle() == null || request.getTitle().isBlank()) {
                throw new BadRequestException("Film title cannot be null or blank.");
            }
            existing.setTitle(request.getTitle().trim());
        }

        if (request.isSynopsisProvided()) {
            existing.setSynopsis(normalizeOptionalText(request.getSynopsis()));
        }

        if (request.isTagsProvided()) {
            existing.setTags(normalizeTags(request.getTags()));
        }

        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null) {
                throw new BadRequestException("ownerId cannot be null.");
            }
            FilmmakerProfile owner = profileRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Filmmaker owner not found with id: " + request.getOwnerId()));
            existing.setOwner(owner);
        }

        return toResponse(filmEntryRepository.save(existing));
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new BadRequestException("Search query parameter 'tag' must not be blank.");
        }
        return filmEntryRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Filmmaker owner not found with id: " + ownerId);
        }
        return filmEntryRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        FilmmakerProfile owner = entry.getOwner();
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                new ArrayList<>(entry.getTags()),
                owner.getId(),
                owner.getName()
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
