package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProjectIdTest {

    @Test
    void shouldCreateValidProjectId() {
        ProjectId id = new ProjectId(1L);
        assertEquals(1L, id.value());
    }

    @Test
    void shouldThrowExceptionForNullValue() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new ProjectId(null));
        assertEquals("ProjectId cannot be null", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForNonPositiveValue() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new ProjectId(0L));
        assertEquals("ProjectId must be positive", exception.getMessage());

        exception = assertThrows(IllegalArgumentException.class, () -> new ProjectId(-5L));
        assertEquals("ProjectId must be positive", exception.getMessage());
    }
}
