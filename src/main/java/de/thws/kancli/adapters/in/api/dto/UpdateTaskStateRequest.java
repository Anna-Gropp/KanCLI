package de.thws.kancli.adapters.in.api.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTaskStateRequest(@NotNull String state) {
}
