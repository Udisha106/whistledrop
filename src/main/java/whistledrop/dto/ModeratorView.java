package whistledrop.dto;

import whistledrop.model.Role;

import java.util.UUID;

public record ModeratorView(UUID id, String email, Role role) {}