package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Partial update payload for FilmmakerProfile.
 * Tracks which JSON properties were explicitly present in the request body:
 * - Omitted properties leave existing entity values unchanged.
 * - Explicit null on required properties (name, email) is rejected with 400 Bad Request.
 * - Explicit null on optional properties (bio, tags) clears them ("" or []).
 */
public class FilmmakerProfilePatchRequest {

    @Size(max = 120, message = "Filmmaker name must not exceed 120 characters.")
    private String name;
    private boolean nameProvided;

    @Email(message = "Contact email must be a valid email address.")
    @Size(max = 180, message = "Contact email must not exceed 180 characters.")
    private String email;
    private boolean emailProvided;

    @Size(max = 1500, message = "Bio must not exceed 1500 characters.")
    private String bio;
    private boolean bioProvided;

    private Set<String> tags;
    private boolean tagsProvided;

    public String getName() { return name; }
    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }
    public boolean isNameProvided() { return nameProvided; }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }
    public boolean isEmailProvided() { return emailProvided; }

    public String getBio() { return bio; }
    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }
    public boolean isBioProvided() { return bioProvided; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) {
        this.tags = tags;
        this.tagsProvided = true;
    }
    public boolean isTagsProvided() { return tagsProvided; }
}
