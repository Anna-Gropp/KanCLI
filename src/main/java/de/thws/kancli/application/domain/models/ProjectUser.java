package de.thws.kancli.application.domain.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class ProjectUser {
    private final ProjectId projectId;
    private final UserId userId;
    private final LocalDateTime assignedAt;

    private ProjectUser(ProjectId projectId, UserId userId, LocalDateTime assignedAt) {
        this.projectId = Objects.requireNonNull(projectId);
        this.userId = Objects.requireNonNull(userId);
        this.assignedAt = Objects.requireNonNull(assignedAt);
    }

    public static ProjectUser create(ProjectId projectId, UserId userId) {
        return new ProjectUser(projectId, userId, LocalDateTime.now());
    }

    public static ProjectUser reconstitute(ProjectId projectId, UserId userId, LocalDateTime assignedAt) {
        return new ProjectUser(projectId, userId, assignedAt);
    }

    public ProjectId getProjectId() { return projectId; }
    public UserId getUserId() { return userId; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
}
