package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void createNew_validInput_shouldCreateUser() {
        User user = User.createNew("john_doe", "john@example.com", "hashedPass123");

        assertNull(user.getId(), "New user should not have an ID yet");
        assertEquals("john_doe", user.getUsername());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("hashedPass123", user.getPasswordHash());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertTrue(user.hasId() == false);
    }

    @Test
    void reconstitute_validInput_shouldCreateUserWithId() {
        UserId id = UserId.of(1L);
        LocalDateTime now = LocalDateTime.now();
        User user = User.reconstitute(id, "jane", "jane@example.com", "hashedPass456", now, now);

        assertEquals(id, user.getId());
        assertEquals("jane", user.getUsername());
        assertEquals("jane@example.com", user.getEmail());
        assertEquals("hashedPass456", user.getPasswordHash());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
        assertTrue(user.hasId());
    }

    @Test
    void createNew_nullOrInvalidUsername_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> User.createNew(null, "a@b.com", "pass"));
        assertThrows(IllegalArgumentException.class, () -> User.createNew("  ", "a@b.com", "pass"));
        assertThrows(IllegalArgumentException.class, () -> User.createNew("ab", "a@b.com", "pass")); // <3 chars
        assertThrows(IllegalArgumentException.class, () -> User.createNew("a".repeat(51), "a@b.com", "pass")); // >50 chars
    }

    @Test
    void createNew_invalidEmail_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> User.createNew("user", "not-an-email", "pass"));
        assertThrows(IllegalArgumentException.class, () -> User.createNew("user", null, "pass"));
    }

    @Test
    void createNew_nullOrBlankPassword_shouldThrow() {
        assertThrows(IllegalArgumentException.class, () -> User.createNew("user", "a@b.com", null));
        assertThrows(IllegalArgumentException.class, () -> User.createNew("user", "a@b.com", "   "));
    }

    @Test
    void updateUsername_valid_shouldChangeUsernameAndUpdatedAt() {
        User user = User.createNew("oldName", "a@b.com", "pass");
        LocalDateTime before = user.getUpdatedAt();

        user.updateUsername("newName");

        assertEquals("newName", user.getUsername());
        assertTrue(user.getUpdatedAt().isAfter(before));
    }

    @Test
    void updateUsername_invalid_shouldThrow() {
        User user = User.createNew("user", "a@b.com", "pass");
        assertThrows(IllegalArgumentException.class, () -> user.updateUsername(null));
        assertThrows(IllegalArgumentException.class, () -> user.updateUsername("  "));
        assertThrows(IllegalArgumentException.class, () -> user.updateUsername("ab"));
        assertThrows(IllegalArgumentException.class, () -> user.updateUsername("a".repeat(51)));
    }

    @Test
    void updateEmail_valid_shouldChangeEmailAndUpdatedAt() {
        User user = User.createNew("user", "old@b.com", "pass");
        LocalDateTime before = user.getUpdatedAt();

        user.updateEmail("new@b.com");

        assertEquals("new@b.com", user.getEmail());
        assertTrue(user.getUpdatedAt().isAfter(before));
    }

    @Test
    void updateEmail_invalid_shouldThrow() {
        User user = User.createNew("user", "a@b.com", "pass");
        assertThrows(IllegalArgumentException.class, () -> user.updateEmail(null));
        assertThrows(IllegalArgumentException.class, () -> user.updateEmail("invalid-email"));
    }

    @Test
    void updatePassword_valid_shouldChangePasswordAndUpdatedAt() {
        User user = User.createNew("user", "a@b.com", "oldPass");
        LocalDateTime before = user.getUpdatedAt();

        user.updatePassword("newPass");

        assertEquals("newPass", user.getPasswordHash());
        assertTrue(user.getUpdatedAt().isAfter(before));
    }

    @Test
    void updatePassword_invalid_shouldThrow() {
        User user = User.createNew("user", "a@b.com", "pass");
        assertThrows(IllegalArgumentException.class, () -> user.updatePassword(null));
        assertThrows(IllegalArgumentException.class, () -> user.updatePassword("   "));
    }
}
