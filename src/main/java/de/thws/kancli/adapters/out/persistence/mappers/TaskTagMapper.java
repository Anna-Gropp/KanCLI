package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.TaskTagEntity;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TagId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskTagMapper extends BaseMapper<TaskTag, TaskTagEntity> {

    @Override
    public TaskTag toDomain(TaskTagEntity entity) {
        if (entity == null) return null;

        return TaskTag.create(
            TaskId.of(entity.getTaskId()),
            TagId.of(entity.getTagId())
        );
    }

    @Override
    public TaskTagEntity toEntity(TaskTag domain) {
        if (domain == null) return null;

        final TaskTagEntity entity = TaskTagEntity.create();
        entity.setTaskId(domain.getTaskId().value());
        entity.setTagId(domain.getTagId().value());

        return entity;
    }
}
