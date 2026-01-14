// src/main/java/de/thws/kancli/application/domain/service/TaskService.java
package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.ProjectRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;

import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.domain.results.*;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.task.*;

import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TaskService {

//helper methods

    static boolean hasTask(TaskResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasProject(ProjectResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasUser(UserResult r) {
        return r != null && !r.isEmpty();
    }

    //fail Helper
    static Result.Failure<Task> projectNotFound(ProjectId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "Project not found: " + id.value());
    }

    static Result.Failure<Task> userNotFound(UserId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "User not found: " + id.value());
    }

    static <T> Result.Failure<T> taskNotFound(TaskId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "Task not found: " + id.value());
    }

    static Result.Failure<Task> taskCouldNotBeCreated() {
        return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Task could not be created");
    }

    static Result.Failure<Task> taskCouldNotBeUpdated(String msg) {
        return new Result.Failure<>(Result.ERROR.CONFLICT.name(), msg);
    }

    //validation helper
    private static Result.Failure<Task> validateProjectExists(ProjectRepositoryImpl projectRepo, ProjectId projectId) {
        if (!hasProject(projectRepo.findById(projectId))) {
            return projectNotFound(projectId);
        }
        return null;
    }

    private static Result.Failure<Task> validateAssigneeExists(UserRepositoryImpl userRepo, UserId assigneeId) {
        if (assigneeId != null && !hasUser(userRepo.findById(assigneeId))) {
            return userNotFound(assigneeId);
        }
        return null;
    }

    // Create task: Creates a new task -> Checks rules

    @ApplicationScoped
    public static class CreateTaskHandler implements CreateTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        @Transactional
        public Result<Task> execute(CreateTaskCommand command) {

            // 1) project must exist
            Result.Failure<Task> projectFailure = validateProjectExists(projectRepo, command.projectId());
            if (projectFailure != null) {
                return projectFailure;
            }

            // 2) assignee must exist (if specified)
            Result.Failure<Task> assigneeFailure = validateAssigneeExists(userRepo, command.assignedUserId());
            if (assigneeFailure != null) {
                return assigneeFailure;
            }

            try {
                Task toCreate = Task.createNew(
                        command.title(),
                        command.description(),
                        command.category(),
                        command.projectId(),
                        command.assignedUserId()
                );

                TaskResult created = taskRepo.create(toCreate);
                if (!hasTask(created)) {
                    return taskCouldNotBeCreated();
                }


                return new Result.Success<>(created.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }


// Get task by id: -> Loads one task by TaskId

    @ApplicationScoped
    public static class GetTaskHandler implements GetTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        public Result<Task> execute(TaskId id) {
            TaskResult r = taskRepo.findById(id);
            if (!hasTask(r)) {
                return taskNotFound(id);
            }

            return new Result.Success<>(r.getResult());
        }
    }


// Get all tasks: Returns paginated list of tasks.

    @ApplicationScoped
    public static class GetAllTasksHandler implements GetAllTasks {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        public Page<Task> execute(GetTasksQuery query) {

            PageRequest pr = query.pageRequest();

            TasksResult r;
            if (query.projectId() != null && query.state() != null) {
                r = taskRepo.findByProjectIdAndState(query.projectId(), query.state(), pr);
            } else if (query.projectId() != null) {
                r = taskRepo.findByProjectId(query.projectId(), pr);
            } else if (query.assignedUserId() != null) {
                r = taskRepo.findByAssignedUserId(query.assignedUserId(), pr);
            } else if (query.state() != null) {
                r = taskRepo.findByState(query.state(), pr);
            } else if (query.category() != null) {
                r = taskRepo.findByCategory(query.category(), pr);
            } else {
                r = taskRepo.findAll(pr);
            }

            long total = r.getTotalNumberOfResult();
            int totalPages = (int) Math.ceil((double) total / (double) pr.size());

            return new Page<>(r.getResult(), pr.page(), pr.size(), total, totalPages);
        }
    }


// Update task: Updates task fields (title/desc/category)

    @ApplicationScoped
    public static class UpdateTaskHandler implements UpdateTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        @Transactional
        public Result<Task> execute(UpdateTaskCommand command) {

            TaskResult existingRes = taskRepo.findById(command.taskId());
            if (!hasTask(existingRes)) {
                return taskNotFound(command.taskId());
            }


            Task task = existingRes.getResult();

            try {
                if (command.title() != null) {
                    task.updateTitle(command.title()); // updates updatedAt
                }
                if (command.description() != null) {
                    task.updateDescription(command.description()); // updates updatedAt
                }
                if (command.category() != null) {
                    task.updateCategory(command.category()); // updates updatedAt
                }

                TaskResult updated = taskRepo.update(task);
                if (!hasTask(updated)) {
                    return taskCouldNotBeUpdated("Task could not be updated");
                }


                return new Result.Success<>(updated.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }


// Move task state: Changes task state (TODO / IN_PROGRESS / DONE)

    @ApplicationScoped
    public static class MoveTaskStateHandler implements MoveTaskState {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        @Transactional
        public Result<Task> execute(MoveTaskStateCommand command) {

            TaskResult existingRes = taskRepo.findById(command.taskId());
            if (!hasTask(existingRes)) {
                return taskNotFound(command.taskId());
            }


            Task task = existingRes.getResult();
            try {
                task.moveTo(command.newState()); // updates updatedAt

                TaskResult updated = taskRepo.update(task);
                if (!hasTask(updated)) {
                    return taskCouldNotBeUpdated("Task state could not be updated");
                }


                return new Result.Success<>(updated.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }


// Assign task: Assigns user to a task

    @ApplicationScoped
    public static class AssignTaskHandler implements AssignTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        @Transactional
        public Result<Task> execute(AssignTaskCommand command) {

            TaskResult existingRes = taskRepo.findById(command.taskId());
            if (!hasTask(existingRes)) {
                return taskNotFound(command.taskId());
            }

            if (!hasUser(userRepo.findById(command.userId()))) {
                return userNotFound(command.userId());
            }

            Task task = existingRes.getResult();
            task.assignTo(command.userId()); // updates updatedAt

            TaskResult updated = taskRepo.update(task);
            if (!hasTask(updated)) {
                return taskCouldNotBeUpdated("Task could not be assigned");
            }

            return new Result.Success<>(updated.getResult());
        }
    }


// Unassign task: Removes assignee from task

    @ApplicationScoped
    public static class UnassignTaskHandler implements UnassignTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        @Transactional
        public Result<Task> execute(TaskId id) {

            TaskResult existingRes = taskRepo.findById(id);
            if (!hasTask(existingRes)) {
                return taskNotFound(id);
            }

            Task task = existingRes.getResult();
            task.unassign(); // updates updatedAt

            TaskResult updated = taskRepo.update(task);
            if (!hasTask(updated)) {
                return taskCouldNotBeUpdated("Task could not be unassigned");
            }

            return new Result.Success<>(updated.getResult());
        }
    }


// Delete task: Deletes task by id

    @ApplicationScoped
    public static class DeleteTaskHandler implements DeleteTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        @Transactional
        public Result<Void> execute(TaskId id) {

            TaskResult existingRes = taskRepo.findById(id);
            if (!hasTask(existingRes)) {
                return taskNotFound(id);
            }


            taskRepo.deleteById(id);
            return new Result.Success<>(null);
        }
    }
}