package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
		@Size(min = 3, max = 50) String username,
		@Email String email,
		@Size(min = 8) String password
) {
}
