package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    @Test
    void createNewProject_success() {
        String name = "My Project";
        String description = "This is a sample project description.";
        Project project = Project.createNew(name, description);

        assertNotNull(project);
        assertNull(project.getId()); 
        assertEquals(name, project.getName());
        assertEquals(description, project.getDescription());
        assertNotNull(project.getCreatedAt());
        assertNotNull(project.getUpdatedAt());
    }

    @Test
    void createNew_blankName_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> Project.createNew("", "Description"));
        assertThrows(IllegalArgumentException.class, () -> Project.createNew("   ", "Description"));
    }


    @Test
    void reconstituteProject_success() {
        ProjectId id = ProjectId.of(1L);
        String name = "Existing Project";
        String description = "Existing description";
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        LocalDateTime updated = LocalDateTime.now();

        Project project = Project.reconstitute(id, name, description, created, updated);

        assertEquals(id, project.getId());
        assertEquals(name, project.getName());
        assertEquals(description, project.getDescription());
        assertEquals(created, project.getCreatedAt());
        assertEquals(updated, project.getUpdatedAt());
    }

    @Test
    void updateName_success() {
        Project project = Project.createNew("Old Name", "Description");
        String newName = "New Name";

        project.updateName(newName);

        assertEquals(newName, project.getName());
        assertTrue(project.getUpdatedAt().isAfter(project.getCreatedAt()));
    }

    @Test
    void updateName_invalidLength_throwsException() {
        Project project = Project.createNew("Valid Name", "Desc");

        String tooShort = "A";
        String tooLong = "A".repeat(101);

        assertThrows(IllegalArgumentException.class, () -> project.updateName(tooShort));
        assertThrows(IllegalArgumentException.class, () -> project.updateName(tooLong));
    }

    @Test
    void updateName_null_throwsException() {
        Project project = Project.createNew("Valid Name", "Description");

        assertThrows(IllegalArgumentException.class, () -> project.updateName(null));
    }

    @Test
    void updateDescription_success() {
        Project project = Project.createNew("Name", "Old Description");
        String newDescription = "New Description";

        project.updateDescription(newDescription);

        assertEquals(newDescription, project.getDescription());
        assertTrue(project.getUpdatedAt().isAfter(project.getCreatedAt()));
    }

    @Test
    void updateDescription_tooLong_throwsException() {
        Project project = Project.createNew("Name", "Desc");
        String tooLong = "A".repeat(501);

        assertThrows(IllegalArgumentException.class, () -> project.updateDescription(tooLong));
    }

    @Test
    void updateDescription_nullAllowed() {
        Project project = Project.createNew("Name", "Desc");
        project.updateDescription(null);

        assertNull(project.getDescription());
    }
}
