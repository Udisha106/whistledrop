package whistledrop.dto;

import whistledrop.model.Status;

import java.time.Instant;

public record UpdateView(
        Status status,
        String message,
        Instant createdAt
) {}