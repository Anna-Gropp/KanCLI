package de.thws.kancli.application.domain.models;

import java.util.Objects;

public record TagId(Long value) {
    public TagId {
        Objects.requireNonNull(value, "TagId cannot be null");
        if (value <= 0) {
            throw new IllegalArgumentException("TagId must be positive");
        }
    }

    public static TagId of(Long value) {
        return new TagId(value);
    }
}
