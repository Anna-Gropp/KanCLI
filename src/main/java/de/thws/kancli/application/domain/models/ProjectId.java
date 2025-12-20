package de.thws.kancli.application.domain.models;

import java.util.Objects;

public record ProjectId(Long value) {
    public ProjectId {
        Objects.requireNonNull(value, "ProjectId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("ProjectId must be positive");
        }
    }

    public static ProjectId of(Long value) {
        return new ProjectId(value);
    }
}
