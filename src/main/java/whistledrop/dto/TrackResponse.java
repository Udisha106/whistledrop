package whistledrop.dto;

import whistledrop.model.Category;
import whistledrop.model.Status;

import java.time.Instant;
import java.util.List;

public record TrackResponse(
        Category category,
        Status status,
        Instant submittedAt,
        Instant lastUpdatedAt,
        List<UpdateView> updates
) {}