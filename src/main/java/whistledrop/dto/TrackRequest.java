package whistledrop.dto;

import jakarta.validation.constraints.NotBlank;

public record TrackRequest(
        @NotBlank(message = "caseCode is required")
        String caseCode
) {}