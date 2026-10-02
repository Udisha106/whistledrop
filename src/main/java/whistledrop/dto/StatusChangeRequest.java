package whistledrop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import whistledrop.model.Status;

public record StatusChangeRequest(
        @NotNull(message = "status is required") Status status,
        @NotBlank(message = "message is required")
        @Size(max = 500, message = "message must be at most 500 characters") String message
) {}