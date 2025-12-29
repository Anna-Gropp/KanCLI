package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "project_users")
public class ProjectUserEntity {

    @EmbeddedId
    private ProjectUserId id;

    public ProjectUserEntity(Long projectId, Long userId, LocalDateTime assignedAt) {
        this.id = new ProjectUserId(projectId, userId);
        this.assignedAt = assignedAt;
    }

    @Embeddable
    public static class ProjectUserId implements Serializable {

        @Column(name = "project_id")
        private Long projectId;

        @Column(name = "user_id")
        private Long userId;

        public ProjectUserId() {}

        public ProjectUserId(Long projectId, Long userId) {
            this.projectId = projectId;
            this.userId = userId;
        }

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ProjectUserId)) return false;
            ProjectUserId that = (ProjectUserId) o;
            return Objects.equals(projectId, that.projectId) &&
                Objects.equals(userId, that.userId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(projectId, userId);
        }
    }

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    protected ProjectUserEntity() {}

    public static ProjectUserEntity create() {
        return new ProjectUserEntity();
    }

    public Long getProjectId() { return id != null ? id.getProjectId() : null; }
    public void setProjectId(Long projectId) {
        if (id == null) id = new ProjectUserId();
        id.setProjectId(projectId);
    }

    public Long getUserId() { return id != null ? id.getUserId() : null; }
    public void setUserId(Long userId) {
        if (id == null) id = new ProjectUserId();
        id.setUserId(userId);
    }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }
}
