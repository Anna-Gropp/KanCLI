package de.thws.kancli.adapters.out.persistence.repositories;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.TestTransaction;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.ProjectsResult;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.port.out.PageRequest;

@QuarkusTest
public class ProjectRepositoryImplIT {

    @Inject
    ProjectRepositoryImpl projectRepository;

    @Inject
    ProjectUserRepositoryImpl projectUserRepository;

    @Inject
    EntityManager entityManager;

    private static int projectCounter = 0;

    private Project createAndPersistProject(String name) {
        Project project = Project.createNew(name, "desc");
        return projectRepository.create(project).getResult();
    }

    private UserId createUserAndAssignProjects(String username, Project... projects) {
        User user = User.createNew(username, username + "@mail.de", "pw");
        User persistedUser = userRepository.create(user).getResult();
        for (Project p : projects) {
            projectUserRepository.save(ProjectUser.create(p.getId(), persistedUser.getId()));
        }
        entityManager.flush();
        return persistedUser.getId();
    }

    @Test
    @TestTransaction
    public void create_shouldPersistProject_whenNoIdProvided() {
        String name = "Project-" + (++projectCounter);
        Project project = Project.createNew(name, "desc");
        Project persisted = projectRepository.create(project).getResult();
        assertNotNull(persisted);
        assertNotNull(persisted.getId());
        assertEquals(name, persisted.getName());
        assertEquals("desc", persisted.getDescription());
    }

    @Test
    @TestTransaction
    public void create_shouldFail_whenIdProvided() {
        LocalDateTime now = LocalDateTime.now();
        Project project = Project.reconstitute(new ProjectId(9999L), "WithId", "desc", now, now);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> projectRepository.create(project));
        assertTrue(e.getMessage().contains("must not have an ID"));
    }

    @Test
    @TestTransaction
    public void update_shouldModifyProjectFieldsCorrectly() {
        Project project = createAndPersistProject("OldName-" + (++projectCounter));
        LocalDateTime beforeUpdate = project.getUpdatedAt();
        try { Thread.sleep(5); } catch (InterruptedException ignored) {}
        LocalDateTime now = LocalDateTime.now();
        Project updated = Project.reconstitute(project.getId(), "NewName-" + projectCounter, "NewDesc", project.getCreatedAt(), now);
        Project result = projectRepository.update(updated).getResult();

        assertEquals("NewName-" + projectCounter, result.getName());
        assertEquals("NewDesc", result.getDescription());
        assertTrue(result.getUpdatedAt().isAfter(beforeUpdate), "updatedAt should be after beforeUpdate");
    }

    @Test
    @TestTransaction
    public void update_shouldFail_whenProjectDoesNotExist() {
        LocalDateTime now = LocalDateTime.now();
        Project project = Project.reconstitute(new ProjectId(999999L), "Nonexistent", "desc", now, now);
        assertThrows(IllegalArgumentException.class, () -> projectRepository.update(project));
    }

    @Test
    @TestTransaction
    public void update_shouldFail_whenIdNotProvided() {
        Project project = Project.createNew("NoIdProject", "desc");
        assertThrows(IllegalArgumentException.class, () -> projectRepository.update(project));
    }

    @Test
    @TestTransaction
    public void deleteById_shouldRemoveProject() {
        Project project = createAndPersistProject("ToDelete-" + (++projectCounter));
        NoContentResult result = projectRepository.deleteById(project.getId());
        assertNotNull(result);

        Project found = projectRepository.findById(project.getId()).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void deleteById_shouldNotFail_whenProjectDoesNotExist() {
        NoContentResult result = projectRepository.deleteById(new ProjectId(999999L));
        assertNotNull(result);
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnProject_whenExists() {
        Project project = createAndPersistProject("Find" + (++projectCounter));
        Project found = projectRepository.findById(project.getId()).getResult();
        assertNotNull(found);
        assertEquals(project.getId(), found.getId());
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnEmpty_whenNotExists() {
        Project found = projectRepository.findById(new ProjectId(999999L)).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void findByName_shouldReturnProject_whenExists() {
        String name = "ProjectByName-" + (++projectCounter);
        Project project = createAndPersistProject(name);

        Project found = projectRepository.findByName(name).getResult();
        assertNotNull(found);
        assertEquals(project.getId(), found.getId());
        assertEquals(name, found.getName());
    }

    @Test
    @TestTransaction
    public void findByName_shouldReturnEmpty_whenNotExists() {
        Project found = projectRepository.findByName("NonexistentProject-" + (++projectCounter)).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void findByNameContaining_shouldReturnMatchingProjects() {
        String baseName = "ContainsProject-" + (++projectCounter);
        Project p1 = createAndPersistProject(baseName + "-A");
        Project p2 = createAndPersistProject(baseName + "-B");
        createAndPersistProject("OtherProject-" + (++projectCounter));

        ProjectsResult result = projectRepository.findByNameContaining(baseName, PageRequest.of(0, 10));
        assertEquals(2, result.getResult().size());
        assertTrue(result.getResult().stream().allMatch(p -> p.getName().contains(baseName)));
    }

    @Test
    @TestTransaction
    public void findByNameContaining_shouldReturnEmpty_whenNoMatch() {
        ProjectsResult result = projectRepository.findByNameContaining("NoMatchProject-" + (++projectCounter), PageRequest.of(0, 10));
        assertEquals(0, result.getResult().size());
    }

    @Inject
    UserRepositoryImpl userRepository;

    @Test
    @TestTransaction
    public void findByUserId_shouldReturnProjectsAssignedToUser() {
        Project p1 = createAndPersistProject("UserProject1-" + (++projectCounter));
        Project p2 = createAndPersistProject("UserProject2-" + (++projectCounter));
        String username = "user-" + (++projectCounter);
        UserId userId = createUserAndAssignProjects(username, p1, p2);

        ProjectsResult result = projectRepository.findByUserId(userId, PageRequest.of(0, 10));
        assertEquals(2, result.getResult().size());
        assertTrue(result.getResult().stream().anyMatch(p -> p.getId().equals(p1.getId())));
        assertTrue(result.getResult().stream().anyMatch(p -> p.getId().equals(p2.getId())));
    }

    @Test
    @TestTransaction
    public void findByUserId_shouldReturnEmpty_whenNoProjectsAssigned() {
        ProjectsResult result = projectRepository.findByUserId(new UserId(9999L), PageRequest.of(0, 10));
        assertEquals(0, result.getResult().size());
    }

    @Test
    @TestTransaction
    public void findAll_shouldReturnAllProjectsPaged() {
        Project p1 = createAndPersistProject("Project1-" + (++projectCounter));
        Project p2 = createAndPersistProject("Project2-" + (++projectCounter));

        ProjectsResult result = projectRepository.findAll(PageRequest.of(0, 10));
        List<Project> projects = result.getResult();

        assertTrue(projects.stream().anyMatch(p -> p.getId().equals(p1.getId())));
        assertTrue(projects.stream().anyMatch(p -> p.getId().equals(p2.getId())));
    }
}
