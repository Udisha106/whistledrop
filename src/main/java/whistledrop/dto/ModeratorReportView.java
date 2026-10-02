package whistledrop.dto;

import whistledrop.model.Category;
import whistledrop.model.Status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ModeratorReportView(
        UUID id,
        Category category,
        String description,
        String evidenceUrl,
        Status status,
        Instant createdAt,
        Instant updatedAt,
        List<UpdateView> updates
) {}