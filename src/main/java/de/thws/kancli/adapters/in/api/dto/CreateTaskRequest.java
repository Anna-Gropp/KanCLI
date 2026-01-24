package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
		@NotBlank @Size(min = 3, max = 200) String title,
		String description,
		@NotNull String category,
		@NotNull Long projectId,
		Long assignedUserId
) {
}
