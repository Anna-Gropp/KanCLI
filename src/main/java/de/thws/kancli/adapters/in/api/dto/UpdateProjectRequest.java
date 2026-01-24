package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateProjectRequest(
		@Size(min = 1, max = 100) String name,
		String description
) {
}
