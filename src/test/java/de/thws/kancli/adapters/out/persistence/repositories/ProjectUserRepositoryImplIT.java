package de.thws.kancli.adapters.out.persistence.repositories;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.TestTransaction;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import de.thws.kancli.adapters.out.persistence.entities.ProjectUserEntity;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;

@QuarkusTest
public class ProjectUserRepositoryImplIT {

    @Inject
    ProjectUserRepositoryImpl projectUserRepository;

    @Inject
    EntityManager entityManager;

    @Inject
    UserRepositoryImpl userRepository;

    @Inject
    ProjectRepositoryImpl projectRepository;

    private ProjectId createProject(String name) {
        return projectRepository.create(
            Project.createNew(name, "desc")
        ).getResult().getId();
    }

    private UserId createUser(String username) {
        return userRepository.create(
            User.createNew(username, username + "@mail.de", "pw")
        ).getResult().getId();
    }

    @Test
    @TestTransaction
    public void save_shouldPersistProjectUser() {
        ProjectId projectId = createProject("Project1");
        UserId userId = createUser("User1");

        ProjectUser pu = ProjectUser.create(projectId, userId);
        NoContentResult result = projectUserRepository.save(pu);
        assertNotNull(result);

        ProjectUserEntity entity = entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(projectId.value(), userId.value()));
        assertNotNull(entity);
        assertEquals(projectId.value(), entity.getProjectId());
        assertEquals(userId.value(), entity.getUserId());
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenDuplicate() {
        ProjectId projectId = createProject("Project2");
        UserId userId = createUser("User2");

        ProjectUser projectUser = ProjectUser.create(projectId, userId);
        projectUserRepository.save(projectUser);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> projectUserRepository.save(projectUser));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @TestTransaction
    public void delete_shouldRemoveProjectUser() {
        ProjectId projectId = createProject("Project3");
        UserId userId = createUser("User3");

        ProjectUser projectUser = ProjectUser.create(projectId, userId);
        projectUserRepository.save(projectUser);

        NoContentResult result = projectUserRepository.delete(projectId, userId);
        assertNotNull(result);

        ProjectUserEntity entity = entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(projectId.value(), userId.value()));
        assertNull(entity);
    }

    @Test
    @TestTransaction
    public void deleteByProjectId_shouldRemoveAllUsersFromProject() {
        ProjectId projectId = createProject("Project4");
        UserId userAnna = createUser("User4a");
        UserId userBen = createUser("User4b");

        projectUserRepository.save(ProjectUser.create(projectId, userAnna));
        projectUserRepository.save(ProjectUser.create(projectId, userBen));
        entityManager.flush();

        projectUserRepository.deleteByProjectId(projectId);
        entityManager.clear();

        assertNull(entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(projectId.value(), userAnna.value())));
        assertNull(entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(projectId.value(), userBen.value())));
    }

    @Test
    @TestTransaction
    public void deleteByUserId_shouldRemoveUserFromAllProjects() {
        ProjectId p1 = createProject("Project5a");
        ProjectId p2 = createProject("Project5b");
        UserId userId = createUser("User5");

        projectUserRepository.save(ProjectUser.create(p1, userId));
        projectUserRepository.save(ProjectUser.create(p2, userId));
        entityManager.flush();

        projectUserRepository.deleteByUserId(userId);
        entityManager.clear();

        assertNull(entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(p1.value(), userId.value())));
        assertNull(entityManager.find(ProjectUserEntity.class, new ProjectUserEntity.ProjectUserId(p2.value(), userId.value())));
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenProjectDoesNotExist() {
        UserId userId = createUser("UserX");
        ProjectId projectId = new ProjectId(999L);
        ProjectUser projectUser = ProjectUser.create(projectId, userId);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> projectUserRepository.save(projectUser));
        assertEquals("Project with id " + projectId.value() + " does not exist", ex.getMessage());
    }

    @Test
    @TestTransaction
    public void save_shouldFail_whenUserDoesNotExist() {
        ProjectId projectId = createProject("ProjectX");
        UserId userId = new UserId(998L);
        ProjectUser projectUser = ProjectUser.create(projectId, userId);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> projectUserRepository.save(projectUser));
        assertEquals("User with id " + userId.value() + " does not exist", ex.getMessage());
    }
}
