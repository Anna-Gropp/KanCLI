package de.thws.kancli.application.domain.models;

import java.util.Objects;

public class TaskTag {
    private final TaskId taskId;
    private final TagId tagId;

    private TaskTag(TaskId taskId, TagId tagId) {
        this.taskId = Objects.requireNonNull(taskId);
        this.tagId = Objects.requireNonNull(tagId);
    }

    public static TaskTag create(TaskId taskId, TagId tagId) {
        return new TaskTag(taskId, tagId);
    }

    public TaskId getTaskId() { return taskId; }
    public TagId getTagId() { return tagId; }
}
