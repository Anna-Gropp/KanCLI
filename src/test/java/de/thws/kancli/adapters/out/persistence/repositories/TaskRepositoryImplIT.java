package de.thws.kancli.adapters.out.persistence.repositories;

import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.List;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.TaskResult;
import de.thws.kancli.application.domain.results.TasksResult;
import de.thws.kancli.application.port.out.PageRequest;

@QuarkusTest
public class TaskRepositoryImplIT {

    @Inject
    EntityManager entityManager;

    @Inject
    TaskRepositoryImpl taskRepository;

    @Inject
    ProjectRepositoryImpl projectRepository;

    @Inject
    TagRepositoryImpl tagRepository;

    @Inject
    TaskTagRepositoryImpl taskTagRepository;

    private ProjectId defaultProjectId;
    private TaskResult defaultTaskResult;
    private static int projectCounter = 0;

    @BeforeEach
    public void setUp() {
        String uniqueProjectName = "Default Project " + (++projectCounter);
        defaultProjectId = createProject(uniqueProjectName);
        defaultTaskResult = createTask("Default Task", "Default Description", TaskCategory.FEATURE, defaultProjectId);
    }

    private TaskResult createTask(String title, String description, TaskCategory category, ProjectId projectId) {
        Task task = Task.createNew(title, description, category, projectId, null);
        return taskRepository.create(task);
    }

    private ProjectId createProject(String projectName) {
        Project project = Project.createNew(projectName, "desc");
        return projectRepository.create(project).getResult().getId();
    }

    private TagId createTag(String tagName) {
        Tag tag = Tag.createNew(tagName);
        return tagRepository.create(tag).getResult().getId();
    }

    @Test
    @TestTransaction
    public void create_shouldPersistTask_whenNoIdProvided() {
        assertNotNull(defaultTaskResult.getResult());
        assertEquals("Default Task", defaultTaskResult.getResult().getTitle());
    }

    @Test
    @TestTransaction
    public void create_shouldFail_whenIdProvided() {
        ProjectId projectId = createProject("Project 2");
        UserId userId = new UserId(1L);
        Task task = Task.reconstitute(
            new TaskId(9999L),
            "Title",
            "Description",
            TaskState.TODO,
            TaskCategory.FEATURE,
            projectId,
            userId,
            LocalDateTime.now(),
            LocalDateTime.now()
        );

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> taskRepository.create(task));
        assertTrue(exception.getMessage().contains("must not have an ID"));
    }

    @Test
    @TestTransaction
    public void update_shouldModifyTaskFieldsCorrectly() {
        Task updatedTask = defaultTaskResult.getResult();
        updatedTask.updateTitle("Updated Title");
        updatedTask.updateDescription("Updated Desc");
        updatedTask.updateCategory(TaskCategory.FEATURE);
        updatedTask.moveTo(TaskState.IN_PROGRESS);

        TaskResult updatedResult = taskRepository.update(updatedTask);
        entityManager.clear();
        TaskResult reloadedResult = taskRepository.findById(updatedTask.getId());
        assertEquals("Updated Title", reloadedResult.getResult().getTitle());
        assertEquals("Updated Desc", reloadedResult.getResult().getDescription());
        assertEquals(TaskCategory.FEATURE, reloadedResult.getResult().getCategory());
        assertEquals(TaskState.IN_PROGRESS, reloadedResult.getResult().getState());
    }

    @Test
    @TestTransaction
    public void update_shouldFail_whenTaskDoesNotExist() {
        ProjectId projectId = createProject("Nonexistent Project");
        Task task = Task.reconstitute(
            new TaskId(999999L),
            "Nonexistent Task",
            "No Desc",
            TaskState.TODO,
            TaskCategory.FEATURE,
            projectId,
            null,
            LocalDateTime.now(),
            LocalDateTime.now()
        );
        assertThrows(IllegalArgumentException.class, () -> taskRepository.update(task));
    }

    @Test
    @TestTransaction
    public void deleteById_shouldNotFail_whenTaskDoesNotExist() {
        NoContentResult deleted = taskRepository.deleteById(new TaskId(999999L));
        assertNotNull(deleted);
    }


    @Test
    @TestTransaction
    public void deleteById_shouldRemoveTask() {
        NoContentResult deleted = taskRepository.deleteById(defaultTaskResult.getResult().getId());
        assertNotNull(deleted);

        TaskResult foundResult = taskRepository.findById(defaultTaskResult.getResult().getId());
        assertNull(foundResult.getResult());
    }

    @Test
    @TestTransaction
    public void deleteByProjectId_shouldRemoveAllTasksForProject() {
        ProjectId projectId = createProject("Project 5");
        TaskResult taskResult1 = createTask("Task 1", "Desc1", TaskCategory.FEATURE, projectId);
        TaskResult taskResult2 = createTask("Task 2", "Desc2", TaskCategory.BUG, projectId);

        taskRepository.deleteByProjectId(projectId);
        entityManager.clear();

        assertNull(taskRepository.findById(taskResult1.getResult().getId()).getResult());
        assertNull(taskRepository.findById(taskResult2.getResult().getId()).getResult());
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnTask_whenExists() {
        ProjectId projectId = createProject("Project 6");
        TaskResult taskResult = createTask("Task 6", "Desc 6", TaskCategory.FEATURE, projectId);

        TaskResult foundResult = taskRepository.findById(taskResult.getResult().getId());
        assertNotNull(foundResult.getResult());
        assertEquals(taskResult.getResult().getId(), foundResult.getResult().getId());
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnEmpty_whenNotExists() {
        TaskResult foundResult = taskRepository.findById(new TaskId(9999L));
        assertNull(foundResult.getResult());
    }

    @Test
    @TestTransaction
    public void findByProjectId_shouldReturnTasksForProject() {
        ProjectId projectId = createProject("Project 7");
        createTask("Task 1", "Desc1", TaskCategory.FEATURE, projectId);
        createTask("Task 2", "Desc2", TaskCategory.BUG, projectId);

        TasksResult tasksResult = taskRepository.findByProjectId(projectId, PageRequest.of(0, 10));
        List<Task> tasks = tasksResult.getResult();
        assertEquals(2, tasks.size());
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 1")));
        assertTrue(tasks.stream().anyMatch(t -> t.getTitle().equals("Task 2")));
    }

    @Test
    @TestTransaction
    public void findByState_shouldReturnTasksWithState() {
        ProjectId projectId = createProject("Project 8");
        TaskResult taskResult1 = createTask("Task 1", "Desc1", TaskCategory.FEATURE, projectId);
        taskResult1.getResult().moveTo(TaskState.IN_PROGRESS);
        taskRepository.update(taskResult1.getResult());

        TaskResult taskResult2 = createTask("Task 2", "Desc2", TaskCategory.BUG, projectId);
        taskResult2.getResult().moveTo(TaskState.IN_PROGRESS);
        taskRepository.update(taskResult2.getResult());

        TasksResult openTasksResult = taskRepository.findByState(TaskState.IN_PROGRESS, PageRequest.of(0, 10));
        assertEquals(2, openTasksResult.getResult().size());
        assertTrue(openTasksResult.getResult().stream().allMatch(t -> t.getState() == TaskState.IN_PROGRESS));
    }

    @Test
    @TestTransaction
    public void findByCategory_shouldReturnTasksOfCategory() {
        ProjectId projectId = createProject("Project 9 " + (++projectCounter));
        TaskResult featureTask = createTask("Task 1", "Desc1", TaskCategory.FEATURE, projectId);
        createTask("Task 2", "Desc2", TaskCategory.BUG, projectId);

        TasksResult featureTasksResult = taskRepository.findByCategory(TaskCategory.FEATURE, PageRequest.of(0, 10));
        long count = featureTasksResult.getResult().stream()
            .filter(t -> t.getProjectId().equals(projectId))
            .count();
        assertEquals(1, count);
        assertTrue(featureTasksResult.getResult().stream()
            .filter(t -> t.getProjectId().equals(projectId))
            .allMatch(t -> t.getCategory() == TaskCategory.FEATURE));
    }

    @Test
    @TestTransaction
    public void findByAssignedUserId_shouldReturnTasksAssignedToUser() {
        ProjectId projectId = createProject("Project 10");
        UserId userId = new UserId(1L);
        TaskResult taskResult = createTask("Task 231", "Desc 1234", TaskCategory.FEATURE, projectId);

        taskResult.getResult().assignTo(userId);
        taskRepository.update(taskResult.getResult());

        TasksResult assignedTasksResult = taskRepository.findByAssignedUserId(userId, PageRequest.of(0, 10));
        assertEquals(1, assignedTasksResult.getResult().size());
        assertEquals(userId, assignedTasksResult.getResult().get(0).getAssignedUserId());
    }

    @Test
    @TestTransaction
    public void findByTagId_shouldReturnTasksWithTag() {
        ProjectId projectId = createProject("Project 11");
        TaskResult taskResult = createTask("Task 11", "Desc", TaskCategory.FEATURE, projectId);
        TagId tagId = createTag("AnotherTag");
        taskTagRepository.save(TaskTag.create(taskResult.getResult().getId(), tagId));
        entityManager.flush();

        TasksResult taggedTasksResult = taskRepository.findByTagId(tagId, PageRequest.of(0, 10));
        assertEquals(1, taggedTasksResult.getResult().size());
        assertEquals(taskResult.getResult().getId(), taggedTasksResult.getResult().get(0).getId());
    }

}
