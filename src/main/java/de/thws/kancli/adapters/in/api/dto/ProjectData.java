package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public record ProjectData(Long id, String name, String description, Instant createdAt, Instant updatedAt) {
}
