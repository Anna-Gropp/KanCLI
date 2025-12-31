package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.TaskCategoryEnum;
import de.thws.kancli.adapters.out.persistence.entities.TaskEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskStateEnum;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskMapper extends BaseMapper<Task, TaskEntity> {

    @Override
    public Task toDomain(TaskEntity entity) {
        if (entity == null) return null;

        return Task.reconstitute(
            TaskId.of(entity.getId()),
            entity.getTitle(),
            entity.getDescription(),
            toDomain(entity.getState()),
            toDomain(entity.getCategory()),
            ProjectId.of(entity.getProjectId()),
            entity.getAssignedUserId() != null ? UserId.of(entity.getAssignedUserId()) : null,
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    @Override
    public TaskEntity toEntity(Task domain) {
        if (domain == null) return null;
        
        final TaskEntity entity = TaskEntity.create();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setState(toEntity(domain.getState()));
        entity.setCategory(toEntity(domain.getCategory()));
        entity.setProjectId(domain.getProjectId().value());
        entity.setAssignedUserId(domain.getAssignedUserId() != null ? domain.getAssignedUserId().value() : null);
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        
        return entity;
    }

    private TaskState toDomain(TaskStateEnum e) {
        if (e == null) return null;
        return TaskState.valueOf(e.name()); 
    }

    private TaskStateEnum toEntity(TaskState s) {
        if (s == null) return null;
        return TaskStateEnum.valueOf(s.name());
    }

    private TaskCategory toDomain(TaskCategoryEnum e) {
        if (e == null) return null;
        return TaskCategory.valueOf(e.name());
    }

    private TaskCategoryEnum toEntity(TaskCategory c) {
        if (c == null) return null;
        return TaskCategoryEnum.valueOf(c.name());
    }  
}