package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void createNewTask_success() {
        ProjectId projectId = ProjectId.of(1L);
        UserId userId = UserId.of(2L);
        Task task = Task.createNew("My Task", "Description", TaskCategory.FEATURE, projectId, userId);

        assertNotNull(task);
        assertNull(task.getId());
        assertEquals("My Task", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(TaskState.TODO, task.getState());
        assertEquals(TaskCategory.FEATURE, task.getCategory());
        assertEquals(projectId, task.getProjectId());
        assertEquals(userId, task.getAssignedUserId());
        assertNotNull(task.getCreatedAt());
        assertNotNull(task.getUpdatedAt());
    }

    @Test
    void createNewTask_blankTitle_throwsException() {
        ProjectId projectId = ProjectId.of(1L);
        assertThrows(IllegalArgumentException.class,
            () -> Task.createNew("", "Description", TaskCategory.FEATURE, projectId, null));
        assertThrows(IllegalArgumentException.class,
            () -> Task.createNew("   ", "Description", TaskCategory.FEATURE, projectId, null));
    }

    @Test
    void createNewTask_titleInvalidLength_throwsException() {
        ProjectId projectId = ProjectId.of(1L);

        String tooShort = "A";
        String tooLong = "A".repeat(101);

        assertThrows(IllegalArgumentException.class,
            () -> Task.createNew(tooShort, "Description", TaskCategory.FEATURE, projectId, null));

        assertThrows(IllegalArgumentException.class,
            () -> Task.createNew(tooLong, "Description", TaskCategory.FEATURE, projectId, null));
    }

    @Test
    void createNewTask_descriptionTooLong_throwsException() {
        ProjectId projectId = ProjectId.of(1L);
        String tooLong = "A".repeat(501);

        assertThrows(IllegalArgumentException.class,
            () -> Task.createNew("Valid Title", tooLong, TaskCategory.FEATURE, projectId, null));
    }

    @Test
    void reconstituteTask_success() {
        TaskId taskId = TaskId.of(1L);
        ProjectId projectId = ProjectId.of(2L);
        UserId userId = UserId.of(3L);
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        LocalDateTime updated = LocalDateTime.now();

        Task task = Task.reconstitute(
            taskId,
            "Existing Task",
            "Description",
            TaskState.IN_PROGRESS,
            TaskCategory.BUG,
            projectId,
            userId,
            created,
            updated
        );

        assertEquals(taskId, task.getId());
        assertEquals("Existing Task", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(TaskState.IN_PROGRESS, task.getState());
        assertEquals(TaskCategory.BUG, task.getCategory());
        assertEquals(projectId, task.getProjectId());
        assertEquals(userId, task.getAssignedUserId());
        assertEquals(created, task.getCreatedAt());
        assertEquals(updated, task.getUpdatedAt());
    }

    @Test
    void updateTitle_success() {
        Task task = Task.createNew("Old Title", "Description", TaskCategory.BUG, ProjectId.of(1L), null);
        String newTitle = "New Title";

        task.updateTitle(newTitle);

        assertEquals(newTitle, task.getTitle());
        assertTrue(task.getUpdatedAt().isAfter(task.getCreatedAt()));
    }

    @Test
    void updateDescription_success() {
        Task task = Task.createNew("Title", "Old Description", TaskCategory.FEATURE, ProjectId.of(1L), null);
        String newDesc = "New Description";

        task.updateDescription(newDesc);

        assertEquals(newDesc, task.getDescription());
        assertTrue(task.getUpdatedAt().isAfter(task.getCreatedAt()));
    }

    @Test
    void updateCategory_success() {
        Task task = Task.createNew("Title", "Description", TaskCategory.FEATURE, ProjectId.of(1L), null);
        task.updateCategory(TaskCategory.BUG);

        assertEquals(TaskCategory.BUG, task.getCategory());
    }

    @Test
    void assignUser_success() {
        Task task = Task.createNew("Title", "Description", TaskCategory.FEATURE, ProjectId.of(1L), null);
        UserId userId = UserId.of(5L);

        task.assignTo(userId);

        assertEquals(userId, task.getAssignedUserId());
        assertTrue(task.isAssigned());
    }

    @Test
    void unassignUser_success() {
        Task task = Task.createNew("Title", "Description", TaskCategory.FEATURE, ProjectId.of(1L), UserId.of(5L));

        task.unassign();

        assertNull(task.getAssignedUserId());
        assertFalse(task.isAssigned());
    }


    @Test
    void moveToState_success() {
        Task task = Task.createNew("Title", "Description", TaskCategory.FEATURE, ProjectId.of(1L), null);

        task.moveTo(TaskState.IN_PROGRESS);
        assertEquals(TaskState.IN_PROGRESS, task.getState());

        task.moveTo(TaskState.DONE);
        assertEquals(TaskState.DONE, task.getState());
    }
}
