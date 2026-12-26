package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Partial update payload for FilmEntry.
 * Tracks which JSON properties were explicitly present in the request body:
 * - Omitted properties leave existing entity values unchanged.
 * - Explicit null on required properties (title, ownerId) is rejected with 400 Bad Request.
 * - Explicit null on optional properties (synopsis, tags) clears them ("" or []).
 */
public class FilmEntryPatchRequest {

    @Size(max = 180, message = "Film title must not exceed 180 characters.")
    private String title;
    private boolean titleProvided;

    @Size(max = 3000, message = "Synopsis must not exceed 3000 characters.")
    private String synopsis;
    private boolean synopsisProvided;

    private Set<String> tags;
    private boolean tagsProvided;

    @Positive(message = "ownerId must be a positive number.")
    private Long ownerId;
    private boolean ownerIdProvided;

    public String getTitle() { return title; }
    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }
    public boolean isTitleProvided() { return titleProvided; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
        this.synopsisProvided = true;
    }
    public boolean isSynopsisProvided() { return synopsisProvided; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) {
        this.tags = tags;
        this.tagsProvided = true;
    }
    public boolean isTagsProvided() { return tagsProvided; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }
    public boolean isOwnerIdProvided() { return ownerIdProvided; }
}
