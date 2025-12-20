package de.thws.kancli.application.domain.models;

import java.util.Objects;

public record TaskId(Long value) {
    public TaskId {
        Objects.requireNonNull(value, "TaskId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("TaskId must be positive");
        }
    }

    public static TaskId of(Long value) {
        return new TaskId(value);
    }
}
