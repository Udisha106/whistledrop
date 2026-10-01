package whistledrop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import whistledrop.model.Category;

public record CreateReportRequest(
        @NotNull(message = "category is required")
        Category category,

        @NotBlank(message = "description is required")
        @Size(min = 20, max = 5000, message = "description must be 20-5000 characters")
        String description,

        @Size(max = 2048, message = "evidenceUrl must be at most 2048 characters")
        @Pattern(regexp = "^https?://\\S+$", message = "evidenceUrl must be a valid http(s) URL")
        String evidenceUrl
) {}