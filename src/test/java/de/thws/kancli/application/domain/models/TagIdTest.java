package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TagIdTest {

    @Test
    void shouldCreateValidTagId() {
        TagId id = new TagId(1L);
        assertEquals(1L, id.value());
    }

    @Test
    void shouldThrowExceptionForNullValue() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new TagId(null));
        assertEquals("TagId cannot be null", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionForNonPositiveValue() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new TagId(0L));
        assertEquals("TagId must be positive", exception.getMessage());

        exception = assertThrows(IllegalArgumentException.class, () -> new TagId(-5L));
        assertEquals("TagId must be positive", exception.getMessage());
    }
}
