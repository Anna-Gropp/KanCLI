package de.thws.kancli.adapters.out.persistence.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "task_tags")
public class TaskTagEntity {

    @EmbeddedId
    private TaskTagId id;

    public TaskTagEntity(Long taskId, Long tagId) {
        this.id = new TaskTagId(taskId, tagId);
    }

    @Embeddable
    public static class TaskTagId implements Serializable {

        @Column(name = "task_id")
        private Long taskId;

        @Column(name = "tag_id")
        private Long tagId;
        
        public TaskTagId() {}
        
        public TaskTagId(Long taskId, Long tagId) {
            this.taskId = taskId;
            this.tagId = tagId;
        }

        public Long getTaskId() { return taskId; }
        public void setTaskId(Long taskId) { this.taskId = taskId; }

        public Long getTagId() { return tagId; }
        public void setTagId(Long tagId) { this.tagId = tagId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TaskTagId)) return false;
            TaskTagId that = (TaskTagId) o;
            return Objects.equals(taskId, that.taskId) && Objects.equals(tagId, that.tagId);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(taskId, tagId);
        }
    }

    protected TaskTagEntity() {}

    public static TaskTagEntity create() {
        return new TaskTagEntity();
    }

    public Long getTaskId() { return id != null ? id.getTaskId() : null; }
    public void setTaskId(Long taskId) {
        if (id == null) id = new TaskTagId();
        id.setTaskId(taskId);
    }

    public Long getTagId() { return id != null ? id.getTagId() : null; }
    public void setTagId(Long tagId) {
        if (id == null) id = new TaskTagId();
        id.setTagId(tagId);
    }

    public TaskTagId getId() { return id; }
    public void setId(TaskTagId id) { this.id = id; }
}
