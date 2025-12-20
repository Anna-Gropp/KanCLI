package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;;

class TaskStateTest {

    @Test
    void allEnumValuesExist() {
        Set<TaskState> expected = Set.of(TaskState.TODO, TaskState.IN_PROGRESS, TaskState.DONE);
        Set<TaskState> actual = Set.of(TaskState.values());
        assertEquals(expected, actual);
    }
}
