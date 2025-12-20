package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserIdTest {

    @Test
    void shouldCreateValidUserId() {
        UserId id = new UserId(1L);
        assertEquals(1L, id.value());
    }

    @Test
    void shouldThrowExceptionForNullValue() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new UserId(null));
        assertEquals("UserId cannot be null", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForNonPositiveValue() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new UserId(0L));
        assertEquals("UserId must be positive", exception.getMessage());

        exception = assertThrows(IllegalArgumentException.class, () -> new UserId(-5L));
        assertEquals("UserId must be positive", exception.getMessage());
    }
}
