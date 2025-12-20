package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskIdTest {

    @Test
    void shouldCreateValidTaskId() {
        TaskId id = new TaskId(1L);
        assertEquals(1L, id.value());
    }

    @Test
    void shouldThrowExceptionForNullValue() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new TaskId(null));
        assertEquals("TaskId cannot be null", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForNonPositiveValue() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new TaskId(0L));
        assertEquals("TaskId must be positive", exception.getMessage());

        exception = assertThrows(IllegalArgumentException.class, () -> new TaskId(-5L));
        assertEquals("TaskId must be positive", exception.getMessage());
    }
}
