package devconnect.dto;

import java.time.Instant;
import java.util.List;

public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String bio,
        List<String> skills,
        Instant createdAt
) {
}
