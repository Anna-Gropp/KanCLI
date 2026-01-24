package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateTaskRequest(
		@Size(min = 3, max = 200) String title,
		String description,
		String category
) {
}
