package de.thws.kancli.adapters.out.persistence.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import de.thws.kancli.adapters.out.persistence.entities.TaskTagEntity;
import de.thws.kancli.adapters.out.persistence.entities.TaskTagEntity.TaskTagId;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.results.TagResult;
import de.thws.kancli.application.domain.results.TaskResult;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
public class TaskTagRepositoryImplIT {

    @Inject
    jakarta.persistence.EntityManager entityManager;

    @Inject
    TaskTagRepositoryImpl taskTagRepository;
    
    @Inject
    TaskRepositoryImpl taskRepository;

    @Inject
    TagRepositoryImpl tagRepository;

    private TaskResult createAndPersistTask(String title, String description, TaskCategory category, long projectId) {
        Task task = Task.createNew(title, description, category, new ProjectId(projectId), null);
        return taskRepository.create(task);
    }

    private TagResult createAndPersistTag(String name) {
        Tag tag = Tag.createNew(name);
        return tagRepository.create(tag);
    }

    @Test
    @TestTransaction
    public void save_shouldPersistTaskTag_whenTaskAndTagExist() {
        TaskResult taskResult = createAndPersistTask("taskTitle", "taskDescription", TaskCategory.FEATURE, 1L);
        TagResult tagResult = createAndPersistTag("tagName");

        TaskTag taskTag = TaskTag.create(
            taskResult.getResult().getId(),
            tagResult.getResult().getId()
        );
        taskTagRepository.save(taskTag);

        TaskTagId id = new TaskTagId(
            taskResult.getResult().getId().value(),
            tagResult.getResult().getId().value()
        );
        var persisted = entityManager.find(TaskTagEntity.class, id);

        assertNotNull(persisted);
        assertEquals(taskResult.getResult().getId().value(), persisted.getTaskId());
        assertEquals(tagResult.getResult().getId().value(), persisted.getTagId());
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenTaskDoesNotExist() {
        TagResult tagResult = createAndPersistTag("tag");

        TaskId id = new TaskId(999L);
        TaskTag taskTag = TaskTag.create(
            id,
            tagResult.getResult().getId()
        );

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
            taskTagRepository.save(taskTag)
        );
        String expectedMessage = "Task with id " + id.value() + " does not exist";
        assertEquals(expectedMessage, e.getMessage());
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenTagDoesNotExist() {
        TaskResult taskResult = createAndPersistTask("taskTitle", "taskDescription", TaskCategory.FEATURE, 1L);

        TagId id = new TagId(999L);
        TaskTag taskTag = TaskTag.create(
            taskResult.getResult().getId(),
            id
        );

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
            taskTagRepository.save(taskTag)
        );
        String expectedMessage = "Tag with id " + id.value() + " does not exist";
        assertEquals(expectedMessage, e.getMessage());
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenTaskTagAlreadyExists() {
        TaskResult taskResult = createAndPersistTask("taskTitle", "taskDescription", TaskCategory.FEATURE, 1L);
        TagResult tagResult = createAndPersistTag("tagName");

        TaskTag taskTag = TaskTag.create(
            taskResult.getResult().getId(),
            tagResult.getResult().getId()
        );

        taskTagRepository.save(taskTag);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> taskTagRepository.save(taskTag));
        assertTrue(e.getMessage().contains("TaskTag with this combination already exists"));
    }

    @Test
    @TestTransaction
    public void delete_shouldRemoveSingleTaskTag() {
        TaskResult taskResult = createAndPersistTask(
            "taskTitle", 
            "taskDescription", 
            TaskCategory.FEATURE, 
            1L
        );
        TagResult tagResult = createAndPersistTag("tagName");

        taskTagRepository.save(
            TaskTag.create(
                taskResult.getResult().getId(),
                tagResult.getResult().getId()
            )
        );

        taskTagRepository.delete(
            taskResult.getResult().getId(),
            tagResult.getResult().getId()
        );
        entityManager.clear();
        TaskTagEntity.TaskTagId id = new TaskTagEntity.TaskTagId(
            taskResult.getResult().getId().value(),
            tagResult.getResult().getId().value()
        );
        assertNull(entityManager.find(TaskTagEntity.class, id));
    }

    @Test
    @TestTransaction
    public void deleteByTagId_shouldRemoveTagFromAllTasks() {
        TaskResult taskResult1 = createAndPersistTask(
            "task1Title", 
            "task1Description", 
            TaskCategory.FEATURE, 
            1L
        );
        TaskResult taskResult2 = createAndPersistTask(
            "task2Title", 
            "task2Description", 
            TaskCategory.FEATURE, 
            1L
        );
        TagResult tagResult = createAndPersistTag("tagName");

        taskTagRepository.save(TaskTag.create(taskResult1.getResult().getId(), tagResult.getResult().getId()));
        taskTagRepository.save(TaskTag.create(taskResult2.getResult().getId(), tagResult.getResult().getId()));

        taskTagRepository.deleteByTagId(tagResult.getResult().getId());
        entityManager.clear();
        assertNull(entityManager.find(TaskTagEntity.class, new TaskTagEntity.TaskTagId(
            taskResult1.getResult().getId().value(),
            tagResult.getResult().getId().value()
        )));
    }

    @Test
    @TestTransaction
    public void deleteByTaskId_shouldRemoveAllTagsForTask() {
        TaskResult taskResult = createAndPersistTask(
            "taskTitle", 
            "taskDescription", 
            TaskCategory.FEATURE, 
            1L
        );
        TagResult tagResult1 = createAndPersistTag("t1");
        TagResult tagResult2 = createAndPersistTag("t2");

        taskTagRepository.save(
            TaskTag.create(
                taskResult.getResult().getId(),
                tagResult1.getResult().getId()
            )
        );

        taskTagRepository.save(
            TaskTag.create(
                taskResult.getResult().getId(),
                tagResult2.getResult().getId()
            )
        );

        taskTagRepository.deleteByTaskId(taskResult.getResult().getId());
        entityManager.clear();
        assertNull(entityManager.find(TaskTagEntity.class, new TaskTagEntity.TaskTagId(
            taskResult.getResult().getId().value(),
            tagResult1.getResult().getId().value()
        )));
        assertNull(entityManager.find(TaskTagEntity.class, new TaskTagEntity.TaskTagId(
            taskResult.getResult().getId().value(),
            tagResult2.getResult().getId().value()
        )));
    }


}
