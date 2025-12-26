package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TagTest {

    @Test
    void createNewTag_success() {
        Tag tag = Tag.createNew("Example");

        assertNotNull(tag);
        assertNull(tag.getId());
        assertEquals("Example", tag.getName());
        assertFalse(tag.hasId());
    }

    @Test
    void createNewTag_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> Tag.createNew(""));
        assertThrows(IllegalArgumentException.class, () -> Tag.createNew("   "));
        assertThrows(IllegalArgumentException.class, () -> Tag.createNew(null));
    }

    @Test
    void createNewTag_tooLongName_throwsException() {
        String tooLong = "A".repeat(51);
        assertThrows(IllegalArgumentException.class, () -> Tag.createNew(tooLong));
    }

    @Test
    void reconstituteTag_success() {
        TagId id = TagId.of(1L);
        Tag tag = Tag.reconstitute(id, "Example");

        assertNotNull(tag);
        assertEquals(id, tag.getId());
        assertEquals("Example", tag.getName());
        assertTrue(tag.hasId());
    }
}
