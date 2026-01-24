package de.thws.kancli.adapters.in.api.dto;

import java.time.Instant;

public record UserData(Long id, String username, String email, Instant createdAt, Instant updatedAt) {
}
