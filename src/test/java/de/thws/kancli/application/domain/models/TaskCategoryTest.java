package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;;

class TaskCategoryTest {

    @Test
    void allEnumValuesExist() {
        Set<TaskCategory> expected = Set.of(TaskCategory.BUG, TaskCategory.FEATURE, TaskCategory.IMPROVEMENT, TaskCategory.RESEARCH);
        Set<TaskCategory> actual = Set.of(TaskCategory.values());
        assertEquals(expected, actual);
    }
}
