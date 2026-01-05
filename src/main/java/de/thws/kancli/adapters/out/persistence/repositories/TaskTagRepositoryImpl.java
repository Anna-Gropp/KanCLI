package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.adapters.out.persistence.entities.TagEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskTagEntity;
import de.thws.kancli.adapters.out.persistence.mappers.TaskTagMapper;
import de.thws.kancli.application.port.out.tasktag.AddTagToTask;
import de.thws.kancli.application.port.out.tasktag.RemoveAllTagsFromTask;
import de.thws.kancli.application.port.out.tasktag.RemoveTagFromAllTasks;
import de.thws.kancli.application.port.out.tasktag.RemoveTagFromTask;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TaskTagRepositoryImpl implements 
    AddTagToTask,
    RemoveAllTagsFromTask,
    RemoveTagFromAllTasks,
    RemoveTagFromTask
{

    @Inject
    EntityManager em;

    @Inject
    TaskTagMapper mapper;

    @Override
    @Transactional
    public NoContentResult save(TaskTag taskTag) {
        TaskTagEntity entity = mapper.toEntity(taskTag);
        if (entity == null || entity.getTaskId() == null || entity.getTagId() == null) {
            throw new IllegalArgumentException("TaskTag, TaskId or TagId is null");
        }
        if (em.find(TaskEntity.class, entity.getTaskId()) == null) {
            throw new IllegalArgumentException("Task with id " + taskTag.getTaskId().value() + " does not exist");
        }
        if (em.find(TagEntity.class, entity.getTagId()) == null) {
            throw new IllegalArgumentException("Tag with id " + taskTag.getTagId().value() + " does not exist");
        }
        TaskTagEntity.TaskTagId id = new TaskTagEntity.TaskTagId(entity.getTaskId(), entity.getTagId());
        if (em.find(TaskTagEntity.class, id) != null) {
            throw new IllegalArgumentException("TaskTag with this combination already exists (taskId: " + taskTag.getTaskId().value() + ", tagId: " + taskTag.getTagId().value() + ")");
        }
        em.persist(entity);
        em.flush();
        return new NoContentResult();
    } 

    @Override
    @Transactional
    public NoContentResult deleteByTaskId(TaskId taskId) {
        String jpql = "DELETE FROM TaskTagEntity tt WHERE tt.id.taskId = :taskId";
        em.createQuery(jpql)
            .setParameter("taskId", taskId.value())
            .executeUpdate();
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult deleteByTagId(TagId tagId) {
        String jpql = "DELETE FROM TaskTagEntity tt WHERE tt.id.tagId = :tagId";
        em.createQuery(jpql)
            .setParameter("tagId", tagId.value())
            .executeUpdate();
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult delete(TaskId taskId, TagId tagId) {
        String jpql = "DELETE FROM TaskTagEntity tt WHERE tt.id.taskId = :taskId AND tt.id.tagId = :tagId";
        em.createQuery(jpql)
            .setParameter("taskId", taskId.value())
            .setParameter("tagId", tagId.value())
            .executeUpdate();
        return new NoContentResult();
    }
}
