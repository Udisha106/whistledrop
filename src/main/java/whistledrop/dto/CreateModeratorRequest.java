package whistledrop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import whistledrop.model.Role;

public record CreateModeratorRequest(
        @NotBlank(message = "email is required") @Email(message = "email must be valid") String email,
        @NotBlank(message = "password is required")
        @Size(min = 10, max = 72, message = "password must be 10-72 characters") String password,
        @NotNull(message = "role is required") Role role
) {}