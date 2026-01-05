package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.TaskCategoryEnum;
import de.thws.kancli.adapters.out.persistence.entities.TaskEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskStateEnum;
import de.thws.kancli.adapters.out.persistence.mappers.TaskMapper;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.TaskResult;
import de.thws.kancli.application.domain.results.TasksResult;
import de.thws.kancli.application.port.out.PageRequest;
import de.thws.kancli.application.port.out.task.CreateTask;
import de.thws.kancli.application.port.out.task.DeleteTask;
import de.thws.kancli.application.port.out.task.DeleteTasksByProject;
import de.thws.kancli.application.port.out.task.FindAllTasks;
import de.thws.kancli.application.port.out.task.FindTaskById;
import de.thws.kancli.application.port.out.task.FindTasksByAssignee;
import de.thws.kancli.application.port.out.task.FindTasksByCategory;
import de.thws.kancli.application.port.out.task.FindTasksByProject;
import de.thws.kancli.application.port.out.task.FindTasksByProjectAndState;
import de.thws.kancli.application.port.out.task.FindTasksByState;
import de.thws.kancli.application.port.out.task.FindTasksByTag;
import de.thws.kancli.application.port.out.task.UpdateTask;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TaskRepositoryImpl implements
    CreateTask,
    UpdateTask,
    DeleteTask,
    DeleteTasksByProject,
    FindAllTasks,
    FindTaskById,
    FindTasksByProject,
    FindTasksByProjectAndState,
    FindTasksByAssignee,
    FindTasksByState,
    FindTasksByCategory,
    FindTasksByTag {

    @Inject
    EntityManager em;

    @Inject
    TaskMapper mapper;


    @Override
    @Transactional
    public TaskResult create(Task task) {
        if (task.hasId()) {
            throw new IllegalArgumentException("New task must not have an ID (was: " + task.getId() + ")");
        }
        TaskEntity entity = mapper.toEntity(task);
        em.persist(entity);
        em.flush();
        return new TaskResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public TaskResult update(Task task) {
        if (!task.hasId()) {
            throw new IllegalArgumentException("Task to update must have an ID");
        }
        TaskEntity entity = em.find(TaskEntity.class, task.getId().value());
        if (entity == null) {
            throw new IllegalArgumentException("Task with ID " + task.getId() + " not found");
        }
        entity.setTitle(task.getTitle());
        entity.setDescription(task.getDescription());
        entity.setState(mapper.toEntity(task.getState()));
        entity.setCategory(mapper.toEntity(task.getCategory()));
        entity.setProjectId(task.getProjectId().value());
        entity.setAssignedUserId(task.getAssignedUserId() != null ? task.getAssignedUserId().value() : null);
        entity.setUpdatedAt(java.time.LocalDateTime.now());
        em.merge(entity);
        em.flush();
        return new TaskResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public NoContentResult deleteById(TaskId id) {
        TaskEntity entity = em.find(TaskEntity.class, id.value());
        if (entity != null) {
            em.remove(entity);
        }
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult deleteByProjectId(ProjectId id) {
        String jpql = "DELETE FROM TaskEntity t WHERE t.projectId = :projectId";
        em.createQuery(jpql)
            .setParameter("projectId", id.value())
            .executeUpdate();
        return new NoContentResult();
    }

    @Override
    @Transactional
    public TasksResult findAll(PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t",
            null,
            null,
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }

    @Override
    @Transactional
    public TasksResult findByProjectId(ProjectId projectId, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t WHERE t.projectId = :projectId ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t WHERE t.projectId = :projectId",
            "projectId",
            projectId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }


    @Override
    @Transactional
    public TasksResult findByProjectIdAndState(ProjectId projectId, TaskState state, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t WHERE t.projectId = :projectId AND t.state = :state ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t WHERE t.projectId = :projectId AND t.state = :state",
            "projectId",
            projectId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }

    @Override
    @Transactional
    public TasksResult findByAssignedUserId(UserId userId, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t WHERE t.assignedUserId = :assignedUserId ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t WHERE t.assignedUserId = :assignedUserId",
            "assignedUserId",
            userId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }

    @Override
    @Transactional
    public TasksResult findByState(TaskState state, PageRequest pageRequest) {
        TaskStateEnum persistenceState = TaskStateEnum.valueOf(state.name());
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t WHERE t.state = :state ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t WHERE t.state = :state",
            "state",
            persistenceState,
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }

    @Override
    @Transactional
    public TasksResult findByCategory(TaskCategory category, PageRequest pageRequest) {
        TaskCategoryEnum persistenceCategory = TaskCategoryEnum.valueOf(category.name());
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TaskEntity t WHERE t.category = :category ORDER BY t.id",
            "SELECT COUNT(t) FROM TaskEntity t WHERE t.category = :category",
            "category",
            persistenceCategory,
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }

    @Override
    @Transactional
    public TasksResult findByTagId(TagId tagId, PageRequest pageRequest) {
        String jpql = "SELECT t FROM TaskEntity t JOIN TaskTagEntity tt ON t.id = tt.id.taskId WHERE tt.id.tagId = :tagId ORDER BY t.id";
        String countJpql = "SELECT COUNT(t) FROM TaskEntity t JOIN TaskTagEntity tt ON t.id = tt.id.taskId WHERE tt.id.tagId = :tagId";
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            jpql,
            countJpql,
            "tagId",
            tagId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            TaskEntity.class,
            mapper::toDomain,
            TasksResult::new
        );
    }


    @Override
    @Transactional
    public TaskResult findById(TaskId id) {
        TaskEntity entity = em.find(TaskEntity.class, id.value());
        if (entity == null) {
            return new TaskResult();  
        } else {
            return new TaskResult(mapper.toDomain(entity));
        }   
    }
}