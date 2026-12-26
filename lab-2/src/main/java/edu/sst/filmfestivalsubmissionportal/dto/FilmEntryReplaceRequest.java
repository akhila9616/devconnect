package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class FilmEntryReplaceRequest {

    @NotBlank(message = "Film title is required.")
    @Size(max = 180, message = "Film title must not exceed 180 characters.")
    private String title;

    @Size(max = 3000, message = "Synopsis must not exceed 3000 characters.")
    private String synopsis;

    private Set<@NotBlank(message = "Tags must not be blank.") @Size(max = 60, message = "Each tag must not exceed 60 characters.") String> tags;

    @NotNull(message = "ownerId is required.")
    @Positive(message = "ownerId must be a positive number.")
    private Long ownerId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
}
