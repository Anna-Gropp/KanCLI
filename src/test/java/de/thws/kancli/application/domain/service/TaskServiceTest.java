// src/test/java/de/thws/kancli/application/domain/service/TaskServiceTest.java
package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.ProjectRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;

import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.domain.results.*;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.task.CreateTask;
import de.thws.kancli.application.port.in.task.AssignTask;
import de.thws.kancli.application.port.in.task.MoveTaskState;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {


// In-memory fakes

    static class FakeProjectRepo extends ProjectRepositoryImpl {
        private final Map<Long, Project> byId = new HashMap<>();

        void put(Project p) {
            byId.put(p.getId().value(), p);
        }

        @Override
        public ProjectResult findById(ProjectId id) {
            Project p = byId.get(id.value());
            return p == null ? new ProjectResult() : new ProjectResult(p);
        }
    }

    static class FakeUserRepo extends UserRepositoryImpl {
        private final Map<Long, User> byId = new HashMap<>();

        void put(User u) {
            byId.put(u.getId().value(), u);
        }

        @Override
        public UserResult findById(UserId id) {
            User u = byId.get(id.value());
            return u == null ? new UserResult() : new UserResult(u);
        }
    }

    static class FakeTaskRepo extends TaskRepositoryImpl {
        private long seq = 1;
        private final Map<Long, Task> byId = new HashMap<>();

        @Override
        public TaskResult create(Task task) {
            if (task.hasId()) throw new IllegalArgumentException("New task must not have an ID");
            long id = seq++;

            Task stored = Task.reconstitute(
                    TaskId.of(id),
                    task.getTitle(),
                    task.getDescription(),
                    task.getState(),
                    task.getCategory(),
                    task.getProjectId(),
                    task.getAssignedUserId(),
                    task.getCreatedAt(),
                    task.getUpdatedAt()
            );

            byId.put(id, stored);
            return new TaskResult(stored);
        }

        @Override
        public TaskResult update(Task task) {
            if (!task.hasId()) throw new IllegalArgumentException("Task must have an ID");
            if (!byId.containsKey(task.getId().value())) throw new IllegalArgumentException("Not found");
            byId.put(task.getId().value(), task);
            return new TaskResult(task);
        }

        @Override
        public TaskResult findById(TaskId id) {
            Task t = byId.get(id.value());
            return t == null ? new TaskResult() : new TaskResult(t);
        }

        @Override
        public NoContentResult deleteById(TaskId id) {
            byId.remove(id.value());
            return new NoContentResult();
        }
    }


// Helpers


    private static Project project(long id) {
        LocalDateTime now = LocalDateTime.now();
        return Project.reconstitute(ProjectId.of(id), "Proj" + id, "desc", now, now);
    }

    private static User user(long id) {
        LocalDateTime now = LocalDateTime.now();
        return User.reconstitute(UserId.of(id), "u" + id, "u" + id + "@mail.com", "hash", now, now);
    }

    private static ProjectId pid(long id) { return ProjectId.of(id); }
    private static UserId uid(long id) { return UserId.of(id); }


// Tests: Create task


    @Test
    void createTask_withAssignee_success() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();

        FakeProjectRepo projectRepo = new FakeProjectRepo();
        projectRepo.put(project(1));

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10));

        var handler = new TaskService.CreateTaskHandler();
        handler.taskRepo = taskRepo;
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;

        Result<Task> res = handler.execute(new CreateTask.CreateTaskCommand(
                "Task1", "d", TaskCategory.FEATURE, pid(1), uid(10)
        ));

        assertTrue(res.isSuccess());
        assertTrue(res.getValue().orElseThrow().isAssigned());
        assertEquals(uid(10), res.getValue().orElseThrow().getAssignedUserId());
    }

    @Test
    void createTask_withoutAssignee_success() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();

        FakeProjectRepo projectRepo = new FakeProjectRepo();
        projectRepo.put(project(1));

        FakeUserRepo userRepo = new FakeUserRepo();

        var handler = new TaskService.CreateTaskHandler();
        handler.taskRepo = taskRepo;
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;

        Result<Task> res = handler.execute(new CreateTask.CreateTaskCommand(
                "Task1", "d", TaskCategory.BUG, pid(1), null
        ));

        assertTrue(res.isSuccess());
        assertFalse(res.getValue().orElseThrow().isAssigned());
    }

    @Test
    void createTask_invalidProject() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        FakeProjectRepo projectRepo = new FakeProjectRepo(); // empty => project not found
        FakeUserRepo userRepo = new FakeUserRepo();

        var handler = new TaskService.CreateTaskHandler();
        handler.taskRepo = taskRepo;
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;

        Result<Task> res = handler.execute(new CreateTask.CreateTaskCommand(
                "Task1", "d", TaskCategory.BUG, pid(999), null
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
    }

    @Test
    void createTask_invalidAssignee() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();

        FakeProjectRepo projectRepo = new FakeProjectRepo();
        projectRepo.put(project(1));

        FakeUserRepo userRepo = new FakeUserRepo(); // empty => user not found

        var handler = new TaskService.CreateTaskHandler();
        handler.taskRepo = taskRepo;
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;

        Result<Task> res = handler.execute(new CreateTask.CreateTaskCommand(
                "Task1", "d", TaskCategory.BUG, pid(1), uid(999)
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
    }


// Tests: Move state (all transitions)


    @Test
    void moveState_allTransitions() throws Exception {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        Task created = taskRepo.create(Task.createNew("Task1", "d", TaskCategory.FEATURE, pid(1), null)).getResult();

        var handler = new TaskService.MoveTaskStateHandler();
        handler.taskRepo = taskRepo;

        // TODO -> IN_PROGRESS
        LocalDateTime before1 = created.getUpdatedAt();
        Thread.sleep(2);
        Result<Task> r1 = handler.execute(new MoveTaskState.MoveTaskStateCommand(created.getId(), TaskState.IN_PROGRESS));
        assertTrue(r1.isSuccess());
        assertEquals(TaskState.IN_PROGRESS, r1.getValue().orElseThrow().getState());
        assertTrue(r1.getValue().orElseThrow().getUpdatedAt().isAfter(before1));

        // IN_PROGRESS -> DONE
        LocalDateTime before2 = r1.getValue().orElseThrow().getUpdatedAt();
        Thread.sleep(2);
        Result<Task> r2 = handler.execute(new MoveTaskState.MoveTaskStateCommand(created.getId(), TaskState.DONE));
        assertTrue(r2.isSuccess());
        assertEquals(TaskState.DONE, r2.getValue().orElseThrow().getState());
        assertTrue(r2.getValue().orElseThrow().getUpdatedAt().isAfter(before2));

        // DONE -> TODO
        LocalDateTime before3 = r2.getValue().orElseThrow().getUpdatedAt();
        Thread.sleep(2);
        Result<Task> r3 = handler.execute(new MoveTaskState.MoveTaskStateCommand(created.getId(), TaskState.TODO));
        assertTrue(r3.isSuccess());
        assertEquals(TaskState.TODO, r3.getValue().orElseThrow().getState());
        assertTrue(r3.getValue().orElseThrow().getUpdatedAt().isAfter(before3));
    }


// Tests: Assign / unassign


    @Test
    void assignAndUnassign_updatesUpdatedAt() throws Exception {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        Task created = taskRepo.create(Task.createNew("Task1", "d", TaskCategory.FEATURE, pid(1), null)).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10));

        var assignHandler = new TaskService.AssignTaskHandler();
        assignHandler.taskRepo = taskRepo;
        assignHandler.userRepo = userRepo;

        LocalDateTime beforeAssign = created.getUpdatedAt();
        Thread.sleep(2);

        Result<Task> assigned = assignHandler.execute(new AssignTask.AssignTaskCommand(created.getId(), uid(10)));
        assertTrue(assigned.isSuccess());
        assertTrue(assigned.getValue().orElseThrow().isAssigned());
        assertEquals(uid(10), assigned.getValue().orElseThrow().getAssignedUserId());
        assertTrue(assigned.getValue().orElseThrow().getUpdatedAt().isAfter(beforeAssign));

        var unassignHandler = new TaskService.UnassignTaskHandler();
        unassignHandler.taskRepo = taskRepo;

        LocalDateTime beforeUnassign = assigned.getValue().orElseThrow().getUpdatedAt();
        Thread.sleep(2);

        Result<Task> unassigned = unassignHandler.execute(created.getId());
        assertTrue(unassigned.isSuccess());
        assertFalse(unassigned.getValue().orElseThrow().isAssigned());
        assertTrue(unassigned.getValue().orElseThrow().getUpdatedAt().isAfter(beforeUnassign));
    }


// Tests: Delete task


    @Test
    void deleteTask_success() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        Task created = taskRepo.create(Task.createNew("Task1", "d", TaskCategory.FEATURE, pid(1), null)).getResult();

        var handler = new TaskService.DeleteTaskHandler();
        handler.taskRepo = taskRepo;

        Result<Void> res = handler.execute(created.getId());
        assertTrue(res.isSuccess());
        assertTrue(taskRepo.findById(created.getId()).isEmpty());
    }
}