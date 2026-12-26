package devconnect.dto;

import java.util.Set;

/**
 * Partial update DTO for Project.
 * Omitted fields remain unchanged.
 * Explicit null on required fields (title, ownerId) is rejected with 400 Bad Request;
 * explicit null on optional fields (description, skills) clears them.
 */
public class ProjectPatchRequest {
    private String title;
    private boolean titleProvided;

    private String description;
    private boolean descriptionProvided;

    private Set<String> skills;
    private boolean skillsProvided;

    private Long ownerId;
    private boolean ownerIdProvided;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; this.titleProvided = true; }
    public boolean isTitleProvided() { return titleProvided; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; this.descriptionProvided = true; }
    public boolean isDescriptionProvided() { return descriptionProvided; }

    public Set<String> getSkills() { return skills; }
    public void setSkills(Set<String> skills) { this.skills = skills; this.skillsProvided = true; }
    public boolean isSkillsProvided() { return skillsProvided; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; this.ownerIdProvided = true; }
    public boolean isOwnerIdProvided() { return ownerIdProvided; }
}
