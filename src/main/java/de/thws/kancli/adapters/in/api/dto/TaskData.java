package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public record TaskData(
		Long id, String title, String description, String state, String category,
		Long projectId, Long assignedUserId, Instant createdAt, Instant updatedAt
) {
}
