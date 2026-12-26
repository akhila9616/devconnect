package devconnect.dto;

import java.time.Instant;
import java.util.List;

public record ProjectResponse(
        Long id,
        String title,
        String description,
        List<String> skills,
        Long ownerId,
        String ownerName,
        Instant createdAt
) {
}
