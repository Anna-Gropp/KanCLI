package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskTagTest {

    @Test
    void createTaskTag_success() {
        TaskId taskId = TaskId.of(1L);
        TagId tagId = TagId.of(2L);

        TaskTag taskTag = TaskTag.create(taskId, tagId);

        assertNotNull(taskTag);
        assertEquals(taskId, taskTag.getTaskId());
        assertEquals(tagId, taskTag.getTagId());
    }

    @Test
    void createTaskTag_nullTaskId_throwsException() {
        TagId tagId = TagId.of(2L);
        assertThrows(NullPointerException.class, () -> TaskTag.create(null, tagId));
    }

    @Test
    void createTaskTag_nullTagId_throwsException() {
        TaskId taskId = TaskId.of(1L);
        assertThrows(NullPointerException.class, () -> TaskTag.create(taskId, null));
    }
}
