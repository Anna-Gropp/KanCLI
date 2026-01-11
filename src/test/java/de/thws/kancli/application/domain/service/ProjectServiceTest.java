package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.ProjectRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.ProjectUserRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.UserRepositoryImpl;

import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.domain.results.*;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.project.AssignUserToProject;
import de.thws.kancli.application.port.in.project.CreateProject;
import de.thws.kancli.application.port.out.PageRequest;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ProjectServiceTest {

// In-memory fakes
//In-memory replacement for ProjectRepositoryImpl
    static class FakeProjectRepo extends ProjectRepositoryImpl {
        private long seq = 1;
        private final Map<Long, Project> byId = new HashMap<>();
        private final Map<String, Project> byName = new HashMap<>();

        @Override
        public ProjectResult findByName(String name) {
            Project p = byName.get(name);
            return p == null ? new ProjectResult() : new ProjectResult(p);
        }

        @Override
        public ProjectResult findById(ProjectId id) {
            Project p = byId.get(id.value());
            return p == null ? new ProjectResult() : new ProjectResult(p);
        }

        @Override
        public ProjectResult create(Project project) {
            if (project.hasId()) throw new IllegalArgumentException("New project must not have an ID");
            if (byName.containsKey(project.getName())) throw new IllegalArgumentException("Duplicate name");
            long id = seq++;
            Project stored = Project.reconstitute(
                    ProjectId.of(id),
                    project.getName(),
                    project.getDescription(),
                    project.getCreatedAt(),
                    project.getUpdatedAt()
            );
            byId.put(id, stored);
            byName.put(stored.getName(), stored);
            return new ProjectResult(stored);
        }

        @Override
        public ProjectResult update(Project project) {
            if (!project.hasId()) throw new IllegalArgumentException("Project must have id");
            Project existing = byId.get(project.getId().value());
            if (existing == null) throw new IllegalArgumentException("Not found");

            // keep name unique
            Project other = byName.get(project.getName());
            if (other != null && !other.getId().equals(project.getId())) {
                throw new IllegalArgumentException("Duplicate name");
            }

            byName.remove(existing.getName());
            byId.put(project.getId().value(), project);
            byName.put(project.getName(), project);
            return new ProjectResult(project);
        }

        @Override
        public NoContentResult deleteById(ProjectId id) {
            Project p = byId.remove(id.value());
            if (p != null) byName.remove(p.getName());
            return new NoContentResult();
        }
    }

    //In-memory replacement for UserRepositoryImpl
    static class FakeUserRepo extends UserRepositoryImpl {
        private final Map<Long, User> byId = new HashMap<>();
        private final Map<Long, Set<Long>> usersByProject = new HashMap<>(); // projectId -> set(userId)

        void put(User u) {
            byId.put(u.getId().value(), u);
        }

        void assign(ProjectId pid, UserId uid) {
            usersByProject.computeIfAbsent(pid.value(), _k -> new HashSet<>()).add(uid.value());
        }

        void unassign(ProjectId pid, UserId uid) {
            usersByProject.computeIfAbsent(pid.value(), _k -> new HashSet<>()).remove(uid.value());
        }

        @Override
        public UserResult findById(UserId id) {
            User u = byId.get(id.value());
            return u == null ? new UserResult() : new UserResult(u);
        }

        @Override
        public UsersResult findByProjectId(ProjectId projectId, PageRequest pageRequest) {
            Set<Long> ids = usersByProject.getOrDefault(projectId.value(), Set.of());
            List<User> content = ids.stream()
                    .map(byId::get)
                    .filter(Objects::nonNull)
                    .toList();
            return new UsersResult(content, content.size());
        }
    }

//In-memory replacement for ProjectUserRepositoryImpl
    static class FakeProjectUserRepo extends ProjectUserRepositoryImpl {
        private final Set<String> assignments = new HashSet<>();
        int saveCalls = 0;
        int deleteCalls = 0;
        int deleteByProjectCalls = 0;

        FakeUserRepo userRepo;

        static String key(ProjectId pid, UserId uid) {
            return pid.value() + ":" + uid.value();
        }

        @Override
        public NoContentResult save(ProjectUser projectUser) {
            saveCalls++;
            String k = key(projectUser.getProjectId(), projectUser.getUserId());
            if (!assignments.add(k)) {
                throw new IllegalArgumentException("ProjectUser with this combination already exists");
            }
            if (userRepo != null) userRepo.assign(projectUser.getProjectId(), projectUser.getUserId());
            return new NoContentResult();
        }

        @Override
        public NoContentResult delete(ProjectId projectId, UserId userId) {
            deleteCalls++;
            assignments.remove(key(projectId, userId));
            if (userRepo != null) userRepo.unassign(projectId, userId);
            return new NoContentResult();
        }

        @Override
        public NoContentResult deleteByProjectId(ProjectId projectId) {
            deleteByProjectCalls++;
            assignments.removeIf(k -> k.startsWith(projectId.value() + ":"));
            return new NoContentResult();
        }
    }

//In-memory replacement for TaskRepositoryImpl.
    static class FakeTaskRepo extends TaskRepositoryImpl {
        int deleteByProjectCalls = 0;
        ProjectId lastDeletedProjectId;

        @Override
        public NoContentResult deleteByProjectId(ProjectId id) {
            deleteByProjectCalls++;
            lastDeletedProjectId = id;
            return new NoContentResult();
        }
    }


// Helpers
    private static User user(long id, String name) {
        return User.reconstitute(
                UserId.of(id),
                name,
                name + "@mail.com",
                "hash",
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    private static ProjectId pid(long id) { return ProjectId.of(id); }
    private static UserId uid(long id) { return UserId.of(id); }

// Tests: Create project

    @Test
    void createProject_withoutUsers_success() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        FakeUserRepo userRepo = new FakeUserRepo();
        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();

        var handler = new ProjectService.CreateProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Project> res = handler.execute(new CreateProject.CreateProjectCommand(
                "Project1", "desc", List.of()
        ));

        assertTrue(res.isSuccess());
        assertEquals("Project1", res.getValue().orElseThrow().getName());
        assertEquals(0, projectUserRepo.saveCalls);
    }

    @Test
    void createProject_withUsers_success() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));
        userRepo.put(user(11, "u11"));

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        projectUserRepo.userRepo = userRepo;

        var handler = new ProjectService.CreateProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Project> res = handler.execute(new CreateProject.CreateProjectCommand(
                "Project1", "desc", List.of(uid(10), uid(11))
        ));

        assertTrue(res.isSuccess());
        assertEquals(2, projectUserRepo.saveCalls);
    }

    @Test
    void createProject_invalidUserId() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        FakeUserRepo userRepo = new FakeUserRepo(); // empty -> user not found
        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();

        var handler = new ProjectService.CreateProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Project> res = handler.execute(new CreateProject.CreateProjectCommand(
                "Project1", "desc", List.of(uid(999))
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
        assertEquals(0, projectUserRepo.saveCalls);
    }

    @Test
    void createProject_duplicateName() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        FakeUserRepo userRepo = new FakeUserRepo();
        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();

        projectRepo.create(Project.createNew("Project1", "x"));

        var handler = new ProjectService.CreateProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Project> res = handler.execute(new CreateProject.CreateProjectCommand(
                "Project1", "desc", List.of()
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.ALREADY_EXISTS.name(), res.getErrorCode().orElseThrow());
    }

// Tests: Assign user

    @Test
    void assignUser_success() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        projectUserRepo.userRepo = userRepo;

        var handler = new ProjectService.AssignUserToProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<ProjectUser> res = handler.execute(new AssignUserToProject.AssignUserCommand(
                created.getId(), uid(10)
        ));

        assertTrue(res.isSuccess());
        assertEquals(1, projectUserRepo.saveCalls);
    }

    @Test
    void assignUser_projectNotFound() {
        FakeProjectRepo projectRepo = new FakeProjectRepo(); // empty
        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));
        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();

        var handler = new ProjectService.AssignUserToProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<ProjectUser> res = handler.execute(new AssignUserToProject.AssignUserCommand(
                pid(1), uid(10)
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
        assertEquals(0, projectUserRepo.saveCalls);
    }

    @Test
    void assignUser_userNotFound() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo(); // no users
        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();

        var handler = new ProjectService.AssignUserToProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<ProjectUser> res = handler.execute(new AssignUserToProject.AssignUserCommand(
                created.getId(), uid(10)
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
        assertEquals(0, projectUserRepo.saveCalls);
    }

    @Test
    void assignUser_alreadyAssigned() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        projectUserRepo.userRepo = userRepo;

        // pre-assign in fake
        projectUserRepo.save(ProjectUser.create(created.getId(), uid(10)));

        var handler = new ProjectService.AssignUserToProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<ProjectUser> res = handler.execute(new AssignUserToProject.AssignUserCommand(
                created.getId(), uid(10)
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.ALREADY_EXISTS.name(), res.getErrorCode().orElseThrow());
    }

// Tests: Remove user

    @Test
    void removeUser_success() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        projectUserRepo.userRepo = userRepo;
        projectUserRepo.save(ProjectUser.create(created.getId(), uid(10)));

        var handler = new ProjectService.RemoveUserFromProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Void> res = handler.execute(created.getId(), uid(10));

        assertTrue(res.isSuccess());
        assertEquals(1, projectUserRepo.deleteCalls);
    }

    @Test
    void removeUser_notFound_relation() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        projectUserRepo.userRepo = userRepo;
        // no assignment

        var handler = new ProjectService.RemoveUserFromProjectHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;
        handler.projectUserRepo = projectUserRepo;

        Result<Void> res = handler.execute(created.getId(), uid(10));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
        assertEquals(0, projectUserRepo.deleteCalls);
    }

// Tests: Get project users

    @Test
    void getProjectUsers_success() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeUserRepo userRepo = new FakeUserRepo();
        userRepo.put(user(10, "u10"));
        userRepo.assign(created.getId(), uid(10));

        var handler = new ProjectService.GetProjectUsersHandler();
        handler.projectRepo = projectRepo;
        handler.userRepo = userRepo;

        Result<List<User>> res = handler.execute(created.getId());

        assertTrue(res.isSuccess());
        assertEquals(1, res.getValue().orElseThrow().size());
    }

// Tests: Delete project (cascade)

    @Test
    void deleteProject_cascade() {
        FakeProjectRepo projectRepo = new FakeProjectRepo();
        Project created = projectRepo.create(Project.createNew("Project1", "d")).getResult();

        FakeProjectUserRepo projectUserRepo = new FakeProjectUserRepo();
        FakeTaskRepo taskRepo = new FakeTaskRepo();

        var handler = new ProjectService.DeleteProjectHandler();
        handler.projectRepo = projectRepo;
        handler.projectUserRepo = projectUserRepo;
        handler.taskRepo = taskRepo;

        Result<Void> res = handler.execute(created.getId());

        assertTrue(res.isSuccess());
        assertEquals(1, taskRepo.deleteByProjectCalls);
        assertEquals(created.getId(), taskRepo.lastDeletedProjectId);
        assertEquals(1, projectUserRepo.deleteByProjectCalls);

        // project actually deleted
        assertTrue(projectRepo.findById(created.getId()).isEmpty());
    }
}
