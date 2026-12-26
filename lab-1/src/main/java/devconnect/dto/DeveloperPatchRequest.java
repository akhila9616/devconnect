package devconnect.dto;

import java.util.Set;

/**
 * Partial update DTO for Developer.
 * Omitted fields remain unchanged.
 * Explicit null on required fields (name, email) is rejected with 400 Bad Request;
 * explicit null on optional fields (bio, skills) clears them.
 */
public class DeveloperPatchRequest {
    private String name;
    private boolean nameProvided;

    private String email;
    private boolean emailProvided;

    private String bio;
    private boolean bioProvided;

    private Set<String> skills;
    private boolean skillsProvided;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; this.nameProvided = true; }
    public boolean isNameProvided() { return nameProvided; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; this.emailProvided = true; }
    public boolean isEmailProvided() { return emailProvided; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; this.bioProvided = true; }
    public boolean isBioProvided() { return bioProvided; }

    public Set<String> getSkills() { return skills; }
    public void setSkills(Set<String> skills) { this.skills = skills; this.skillsProvided = true; }
    public boolean isSkillsProvided() { return skillsProvided; }
}
