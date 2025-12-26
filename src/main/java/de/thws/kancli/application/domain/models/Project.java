package de.thws.kancli.application.domain.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Project {
    private final ProjectId id;
    private String name;
    private String description;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Project(
        ProjectId id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.name = validateName(name);
        this.description = validateDescription(description);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Project createNew(String name, String description) {
        LocalDateTime now = LocalDateTime.now();
        return new Project(null, name, description, now, now);
    }

    public static Project reconstitute(
        ProjectId id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {
        return new Project(id, name, description, createdAt, updatedAt);
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank() || name.length() < 3 || name.length() > 100) {
            throw new IllegalArgumentException("Project name must be non-blank and 3-100 characters");
        }
        return name;
    }

    private static String validateDescription(String description) {
        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("Project description must be 0-500 characters"); 
        }
        return description;
    }

    public void updateName(String newName) {
        this.name = validateName(newName);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDescription(String newDescription) {
        this.description = validateDescription(newDescription);
        this.updatedAt = LocalDateTime.now();
    }

    public ProjectId getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public boolean hasId() { return id != null; }

}
