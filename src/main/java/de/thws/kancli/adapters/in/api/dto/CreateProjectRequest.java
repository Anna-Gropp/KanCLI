package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateProjectRequest(
		@NotBlank @Size(min = 1, max = 100) String name,
		String description,
		List<Long> initialUserIds
) {
}
