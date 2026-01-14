package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.ProjectRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.ProjectUserRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;

import de.thws.kancli.application.domain.results.ProjectResult;
import de.thws.kancli.application.domain.results.ProjectsResult;
import de.thws.kancli.application.domain.results.UserResult;
import de.thws.kancli.application.domain.results.UsersResult;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.project.*;

import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Helper methods -> Check that *Result is not empty and whether a string is null/ blank.
@ApplicationScoped
public class ProjectService {

    static boolean hasProject(ProjectResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasUser(UserResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasUsers(UsersResult r) {
        return r != null && !r.isEmpty();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static Result.Failure<Project> projectNameAlreadyExists(String name) {
        return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                "Project name already exists: " + name);
    }

    private static Result.Failure<Project> userIdMustNotBeNull() {
        return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(),
                "UserId must not be null");
    }

    private static Result.Failure<Project> userAssignedTwice(UserId uid) {
        return new Result.Failure<>(Result.ERROR.CONFLICT.name(),
                "Cannot assign same user twice: " + uid.value());
    }

    private static Result.Failure<Project> userNotFound(UserId uid) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "User not found: " + uid.value());
    }

    private static Result.Failure<Project> validateUniqueProjectName(ProjectRepositoryImpl projectRepo, String name) {
        if (!isBlank(name) && hasProject(projectRepo.findByName(name))) {
            return projectNameAlreadyExists(name);
        }
        return null;
    }

    private static List<UserId> getInitialUserIds(CreateProject.CreateProjectCommand command) {
        return command.initialUserIds() != null ? command.initialUserIds() : List.of();
    }

    //Creates a new project with enforced Rules
    @ApplicationScoped
    public static class CreateProjectHandler implements CreateProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        ProjectUserRepositoryImpl projectUserRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        @Transactional
        public Result<Project> execute(CreateProjectCommand command) {

            Result.Failure<Project> nameFailure = validateUniqueProjectName(projectRepo, command.name());
            if (nameFailure != null) {
                return nameFailure;
            }

            List<UserId> initialUserIds = getInitialUserIds(command);


            Set<UserId> seen = new HashSet<>();
            for (UserId uid : initialUserIds) {
                if (uid == null) {
                    return userIdMustNotBeNull();
                }
                if (!seen.add(uid)) {
                    return userAssignedTwice(uid);
                }
                if (!hasUser(userRepo.findById(uid))) {
                    return userNotFound(uid);
                }
            }

            try {
                Project toCreate = Project.createNew(command.name(), command.description());
                ProjectResult created = projectRepo.create(toCreate);

                if (!hasProject(created)) {
                    return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Project could not be created");
                }

                Project createdProject = created.getResult();

                // Assign initial users
                for (UserId uid : initialUserIds) {
                    projectUserRepo.save(ProjectUser.create(createdProject.getId(), uid));
                }

                return new Result.Success<>(createdProject);

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            } catch (Exception e) {
                return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Project creation failed");
            }
        }
    }

//Loads project by ProjectId.
    @ApplicationScoped
    public static class GetProjectHandler implements GetProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Override
        public Result<Project> execute(ProjectId id) {
            ProjectResult r = projectRepo.findById(id);
            if (!hasProject(r)) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + id.value());
            }
            return new Result.Success<>(r.getResult());
        }
    }


//Loads projects with pagination
    @ApplicationScoped
    public static class GetAllProjectsHandler implements GetAllProjects {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Override
        public Page<Project> execute(GetAllProjectsQuery query) {

            PageRequest pr = query.pageRequest();
            ProjectsResult r = projectRepo.findAll(pr);
            if (query.nameFilter() != null && !query.nameFilter().isBlank()) {
                r = projectRepo.findByNameContaining(query.nameFilter(), pr);
            }


            long total = r.getTotalNumberOfResult();
            int totalPages = (int) Math.ceil((double) total / (double) pr.size());

            return new Page<>(r.getResult(), pr.page(), pr.size(), total, totalPages);
        }
    }

//Updates project name and/or description
    @ApplicationScoped
    public static class UpdateProjectHandler implements UpdateProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Override
        @Transactional
        public Result<Project> execute(UpdateProjectCommand command) {

            ProjectResult existing = projectRepo.findById(command.projectId());
            if (!hasProject(existing)) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + command.projectId().value());
            }

            Project project = existing.getResult();

            try {
                // Unique name check if changed
                if (command.name() != null) {
                    if (!project.getName().equals(command.name())
                            && hasProject(projectRepo.findByName(command.name()))) {
                        return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                                "Project name already exists: " + command.name());
                    }
                    project.updateName(command.name());
                }

                if (command.description() != null) {
                    project.updateDescription(command.description());
                }

                ProjectResult updated = projectRepo.update(project);
                if (!hasProject(updated)) {
                    return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Project could not be updated");
                }

                return new Result.Success<>(updated.getResult());

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            }
        }
    }

//Assigns a user to a project
    @ApplicationScoped
    public static class AssignUserToProjectHandler implements AssignUserToProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Inject
        ProjectUserRepositoryImpl projectUserRepo;

        @Override
        @Transactional
        public Result<ProjectUser> execute(AssignUserCommand command) {

            // project exists
            if (!hasProject(projectRepo.findById(command.projectId()))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + command.projectId().value());
            }

            // user exists
            if (!hasUser(userRepo.findById(command.userId()))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "User not found: " + command.userId().value());
            }

            // fetch first 100 users of project and check
            UsersResult usersInProject = userRepo.findByProjectId(command.projectId(), PageRequest.of(0, PageRequest.MAX_SIZE));
            if (hasUsers(usersInProject)) {
                boolean already = usersInProject.getResult().stream()
                        .anyMatch(u -> u.getId() != null && u.getId().equals(command.userId()));
                if (already) {
                    return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                            "User already assigned to project (userId: " + command.userId().value()
                                    + ", projectId: " + command.projectId().value() + ")");
                }
            }

            try {
                ProjectUser pu = ProjectUser.create(command.projectId(), command.userId());
                projectUserRepo.save(pu);
                return new Result.Success<>(pu);
            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(), e.getMessage());
            } catch (Exception e) {
                return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Could not assign user to project");
            }
        }
    }

//Removes a user from a project
    @ApplicationScoped
    public static class RemoveUserFromProjectHandler implements RemoveUserFromProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Inject
        ProjectUserRepositoryImpl projectUserRepo;

        @Override
        @Transactional
        public Result<Void> execute(ProjectId projectId, UserId userId) {

            if (!hasProject(projectRepo.findById(projectId))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + projectId.value());
            }

            if (!hasUser(userRepo.findById(userId))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "User not found: " + userId.value());
            }

            UsersResult usersInProject = userRepo.findByProjectId(projectId, PageRequest.of(0, PageRequest.MAX_SIZE));
            boolean isAssigned = hasUsers(usersInProject) && usersInProject.getResult().stream()
                    .anyMatch(u -> u.getId() != null && u.getId().equals(userId));

            if (!isAssigned) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "User is not assigned to project (userId: " + userId.value()
                                + ", projectId: " + projectId.value() + ")");
            }

            projectUserRepo.delete(projectId, userId);
            return new Result.Success<>(null);
        }
    }

//Returns all users assigned to a project
    @ApplicationScoped
    public static class GetProjectUsersHandler implements GetProjectUsers {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        UserRepositoryImpl userRepo;

        @Override
        public Result<List<User>> execute(ProjectId projectId) {

            if (!hasProject(projectRepo.findById(projectId))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + projectId.value());
            }

            // fetch first 100
            UsersResult r = userRepo.findByProjectId(projectId, PageRequest.of(0, PageRequest.MAX_SIZE));
            List<User> users = r != null ? r.getResult() : new ArrayList<>();
            return new Result.Success<>(users);
        }
    }

//Deletes a project with cascade behavior
    @ApplicationScoped
    public static class DeleteProjectHandler implements DeleteProject {

        @Inject
        ProjectRepositoryImpl projectRepo;

        @Inject
        ProjectUserRepositoryImpl projectUserRepo;

        @Inject
        TaskRepositoryImpl taskRepo;

        @Override
        @Transactional
        public Result<Void> execute(ProjectId id) {

            if (!hasProject(projectRepo.findById(id))) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Project not found: " + id.value());
            }

            // cascade: project_users + tasks + project
            taskRepo.deleteByProjectId(id);
            projectUserRepo.deleteByProjectId(id);
            projectRepo.deleteById(id);

            return new Result.Success<>(null);
        }
    }
}
