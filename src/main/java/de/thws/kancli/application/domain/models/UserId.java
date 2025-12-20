package de.thws.kancli.application.domain.models;

import java.util.Objects;

public record UserId(Long value) {
    public UserId {
        Objects.requireNonNull(value, "UserId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("UserId must be positive");
        }
    }
    
    public static UserId of(Long value) {
        return new UserId(value);
    }
}
