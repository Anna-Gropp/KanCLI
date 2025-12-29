package de.thws.kancli.application.domain.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Task {
    private final TaskId id;
    private String title;
    private String description;
    private TaskState state;
    private TaskCategory category;
    private final ProjectId projectId;
    private UserId assignedUserId; 
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Task(
        TaskId id, 
        String title, 
        String description, 
        TaskState state,
        TaskCategory category, 
        ProjectId projectId, 
        UserId assignedUserId,
        LocalDateTime createdAt, 
        LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = validateTitle(title);
        this.description = validateDescription(description);
        this.state = Objects.requireNonNull(state);
        this.category = Objects.requireNonNull(category);
        this.projectId = Objects.requireNonNull(projectId);
        this.assignedUserId = assignedUserId; // nullable
        this.createdAt = Objects.requireNonNull(createdAt);
        this.updatedAt = Objects.requireNonNull(updatedAt);
    }

    public static Task createNew(
        String title, 
        String description, 
        TaskCategory category,
        ProjectId projectId, 
        UserId assignedUserId
    ) {
        LocalDateTime now = LocalDateTime.now();
        return new Task(
            null, 
            title, 
            description, 
            TaskState.TODO, 
            category,
            projectId, 
            assignedUserId, 
            now, 
            now);
    }

    public static Task reconstitute(
        TaskId id, 
        String title, 
        String description,     
        TaskState state, 
        TaskCategory category,
        ProjectId projectId, 
        UserId assignedUserId,
        LocalDateTime createdAt, 
        LocalDateTime updatedAt
    ) {
        return new Task(
            id, 
            title, 
            description, 
            state, 
            category, 
            projectId,
            assignedUserId, 
            createdAt, 
            updatedAt);
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank() || title.length() < 3 || title.length() > 100) {
            throw new IllegalArgumentException("Task title must be non-blank and 3-100 characters");
        }
        return title;
    }

    private static String validateDescription(String description) {
        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("Task description must be 0-500 characters"); 
        }
        return description;
    }

    public void moveTo(TaskState newState) {
        this.state = Objects.requireNonNull(newState);
        this.updatedAt = LocalDateTime.now();
    }

    public void assignTo(UserId userId) {
        this.assignedUserId = userId; // can be null to unassign
        this.updatedAt = LocalDateTime.now();
    }

    public void unassign() {
        this.assignedUserId = null;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateTitle(String newTitle) {
        this.title = validateTitle(newTitle);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDescription(String newDescription) {
        this.description = validateDescription(newDescription);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateCategory(TaskCategory newCategory) {
        this.category = Objects.requireNonNull(newCategory);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isAssigned() {
        return assignedUserId != null;
    }

    public TaskId getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskState getState() { return state; }
    public TaskCategory getCategory() { return category; }
    public ProjectId getProjectId() { return projectId; }
    public UserId getAssignedUserId() { return assignedUserId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public boolean hasId() { return id != null; }
}
