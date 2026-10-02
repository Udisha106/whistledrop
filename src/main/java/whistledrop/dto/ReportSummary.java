package whistledrop.dto;

import whistledrop.model.Category;
import whistledrop.model.Status;

import java.time.Instant;
import java.util.UUID;

public record ReportSummary(
        UUID id,
        Category category,
        Status status,
        String descriptionPreview,
        Instant createdAt,
        Instant updatedAt
) {}