package de.thws.kancli.adapters.out.persistence.repositories;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.ProjectResult;
import de.thws.kancli.application.domain.results.UserResult;
import de.thws.kancli.application.domain.results.UsersResult;
import de.thws.kancli.application.port.out.PageRequest;

@QuarkusTest
@QuarkusTestResource(MySqlTestResource.class)
public class UserRepositoryImplIT {

    @Inject
    jakarta.persistence.EntityManager entityManager;

    @Inject
    UserRepositoryImpl userRepository;

    @Inject
    ProjectRepositoryImpl projectRepository;

    @Inject
    ProjectUserRepositoryImpl projectUserRepository;

    @Test
    @TestTransaction
    public void createWithIdShouldNotThrow() {
        User user = User.createNew("user", "user@example.com", "pwHash");
        UserResult created = userRepository.create(user);
        UserId id = created.getResult().getId();
        UserResult found = userRepository.findById(id);
        assertNotNull(found.getResult());
        assertEquals("user", found.getResult().getUsername());
        assertEquals("user@example.com", found.getResult().getEmail());
    }

    @Test
    @TestTransaction
    public void createWithIdShouldThrow() {
        User user = User.reconstitute(
            new UserId(999999L),
            "testUser",
            "test@example.com",
            "pwHash",
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now()
        );
        assertThrows(IllegalArgumentException.class, () -> userRepository.create(user));
    }

    @Test
    @TestTransaction
    public void updateWithNonExistingIdShouldThrow() {
        User user = User.reconstitute(
            new UserId(999999L),
            "testUser",
            "test@example.com",
            "pwHash",
            java.time.LocalDateTime.now(),
            java.time.LocalDateTime.now()
        );
        assertThrows(IllegalArgumentException.class, () -> userRepository.update(user));
    }

    @Test
    @TestTransaction
    public void updateWithoutIdShouldThrow() {
        User user = User.createNew("noIdUser", "noid@example.com", "pwHash");
        assertThrows(IllegalArgumentException.class, () -> userRepository.update(user));
    }

    @Test
    @TestTransaction
    public void shouldUpdateUser() {
        User user = User.createNew("updateUser", "update@example.com", "pwHash");
        UserResult created = userRepository.create(user);
        
        User updatedUser = created.getResult();
        updatedUser.updateUsername("updatedUser");
        updatedUser.updateEmail("updated@example.com");
        updatedUser.updatePassword("updatedHash");  

        UserResult updated = userRepository.update(updatedUser);

        assertEquals("updatedUser", updated.getResult().getUsername());
        assertEquals("updated@example.com", updated.getResult().getEmail());
        assertEquals("updatedHash", updated.getResult().getPasswordHash());
    }

    @Test
    @TestTransaction
    public void shouldDeleteUser() {
        User user = User.createNew("deleteUser", "delete@example.com", "pwHash");
        UserResult created = userRepository.create(user);
        UserId id = created.getResult().getId();

        NoContentResult deleted = userRepository.deleteById(id);
        assertNotNull(deleted);

        UserResult found = userRepository.findById(id);
        assertNull(found.getResult());
    }

    @Test
    @TestTransaction
    public void deleteNonExistingUserShouldNotFail() {
        NoContentResult deleted = userRepository.deleteById(new UserId(99999L));
        assertNotNull(deleted);
    }

    @Test
    @TestTransaction
    public void shouldFindAllUsers() {
        User user1 = User.createNew("allUsers1", "1@example.com", "pwHash");
        User user2 = User.createNew("allUsers2", "2@example.com", "pwHash");
        userRepository.create(user1);
        userRepository.create(user2);

        UsersResult result = userRepository.findAll(PageRequest.of(0, 10));
        List<String> usernames = result.getResult().stream()
                .map(User::getUsername)
                .toList();
        assertTrue(usernames.contains("allUsers1"));
        assertTrue(usernames.contains("allUsers2"));
    }

    @Test
    @TestTransaction
    public void shouldPageAllUsers() {
        for (int i = 1; i <= 15; i++) {
            userRepository.create(User.createNew("user" + i, i + "@example.com", "pwHash"));
        }

        UsersResult page1 = userRepository.findAll(PageRequest.of(0, 10));
        UsersResult page2 = userRepository.findAll(PageRequest.of(1, 10));

        assertEquals(10, page1.getResult().size());
        assertEquals(5, page2.getResult().size());

        List<String> usernames1 = page1.getResult().stream().map(User::getUsername).toList();
        List<String> usernames2 = page2.getResult().stream().map(User::getUsername).toList();

        for (String name : usernames1) {
            assertFalse(usernames2.contains(name));
        }

        List<String> allUsernames = new ArrayList<>();
        allUsernames.addAll(usernames1);
        allUsernames.addAll(usernames2);

        for (int i = 1; i <= 15; i++) {
            assertTrue(allUsernames.contains("user" + i));
        }
    }


    @Test
    @TestTransaction
    public void shouldFindByUsernameContaining() {
        User user1 = User.createNew("name1", "user1@example.com", "pw1Hash");
        userRepository.create(user1);

        User user2 = User.createNew("name2", "user2@example.com", "pw2Hash");
        userRepository.create(user2);

        UsersResult result = userRepository.findByUsernameContaining("name", PageRequest.of(0, 10));
        
        List<String> usernames = result.getResult().stream()
            .map(User::getUsername)
            .toList();
        
        assertTrue(usernames.contains("name1"));
        assertTrue(usernames.contains("name2"));
    }

    @Test
    @TestTransaction
    public void shouldFindByEmail() {
        User user = User.createNew("emailUser", "email@example.com", "pwHash");
        userRepository.create(user);

        UserResult found = userRepository.findByEmail("email@example.com");
        assertNotNull(found.getResult());
        assertEquals("emailUser", found.getResult().getUsername());
    }

    @Test
    @TestTransaction
    public void shouldFindByUsername() {
        User user = User.createNew("usernameUser", "user@example.com", "pwHash");
        userRepository.create(user);

        UserResult found = userRepository.findByUsername("usernameUser");
        assertNotNull(found.getResult());
        assertEquals("user@example.com", found.getResult().getEmail());
    }

    @Test
    @TestTransaction
    public void shouldNotFindUsersWhenUsernameDoesNotMatch() {
        User user = User.createNew("someUser", "user@example.com", "pwHash");
        userRepository.create(user);

        UsersResult result = userRepository.findByUsernameContaining("xyz", PageRequest.of(0, 10));
        assertTrue(result.getResult().isEmpty());
    }

    @Test
    @TestTransaction
    public void shouldFindByProjectId() {
        Project project = Project.createNew("ProjectForUsers", "A project to test users");
        ProjectResult createdProject = projectRepository.create(project);
        ProjectId projectId = createdProject.getResult().getId();
        
        User user1 = User.createNew("projectUser1", "user1@example.com", "pw1Hash");
        UserResult createdUser1 = userRepository.create(user1);
        UserId userId1 = createdUser1.getResult().getId();

        User user2 = User.createNew("projectUser2", "user2@example.com", "pw2Hash");
        UserResult createdUser2 = userRepository.create(user2);
        UserId userId2 = createdUser2.getResult().getId();

        ProjectUser projectUser1 = ProjectUser.create(projectId, userId1);
        projectUserRepository.save(projectUser1);

        ProjectUser projectUser2 = ProjectUser.create(projectId, userId2);
        projectUserRepository.save(projectUser2);

        UsersResult result = userRepository.findByProjectId(projectId, PageRequest.of(0, 10));
        assertNotNull(result);

        List<String> usernames = result.getResult().stream()
            .map(User::getUsername)
            .toList();

        assertTrue(usernames.contains("projectUser1"));
        assertTrue(usernames.contains("projectUser2"));
    }

    @Test
    @TestTransaction
    public void shouldFindNoUserByUnknownProjectId() {
        ProjectId unknownProjectId = new ProjectId(999999L);
        UsersResult result = userRepository.findByProjectId(unknownProjectId, PageRequest.of(0, 10));
        assertNotNull(result);
        assertTrue(result.getResult().isEmpty());
    }
}
