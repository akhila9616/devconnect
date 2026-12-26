package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class FilmmakerProfileReplaceRequest {

    @NotBlank(message = "Filmmaker name is required.")
    @Size(max = 120, message = "Filmmaker name must not exceed 120 characters.")
    private String name;

    @NotBlank(message = "Contact email is required.")
    @Email(message = "Contact email must be a valid email address.")
    @Size(max = 180, message = "Contact email must not exceed 180 characters.")
    private String email;

    @Size(max = 1500, message = "Bio must not exceed 1500 characters.")
    private String bio;

    private Set<@NotBlank(message = "Tags must not be blank.") @Size(max = 60, message = "Each tag must not exceed 60 characters.") String> tags;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public Set<String> getTags() { return tags; }
    public void setTags(Set<String> tags) { this.tags = tags; }
}
