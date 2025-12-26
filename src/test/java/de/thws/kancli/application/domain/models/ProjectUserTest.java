package de.thws.kancli.application.domain.models;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ProjectUserTest {

    @Test
    void create_success() {
        ProjectId projectId = ProjectId.of(1L);
        UserId userId = UserId.of(2L);

        ProjectUser pu = ProjectUser.create(projectId, userId);

        assertNotNull(pu);
        assertEquals(projectId, pu.getProjectId());
        assertEquals(userId, pu.getUserId());
        assertNotNull(pu.getAssignedAt());
    }

    @Test
    void reconstitute_success() {
        ProjectId projectId = ProjectId.of(1L);
        UserId userId = UserId.of(2L);
        LocalDateTime timestamp = LocalDateTime.now().minusDays(1);

        ProjectUser pu = ProjectUser.reconstitute(projectId, userId, timestamp);

        assertEquals(projectId, pu.getProjectId());
        assertEquals(userId, pu.getUserId());
        assertEquals(timestamp, pu.getAssignedAt());
    }

    @Test
    void constructor_nullParameters_throwsException() {
        ProjectId projectId = ProjectId.of(1L);
        UserId userId = UserId.of(2L);
        LocalDateTime timestamp = LocalDateTime.now();

        assertThrows(NullPointerException.class, () -> ProjectUser.reconstitute(null, userId, timestamp));
        assertThrows(NullPointerException.class, () -> ProjectUser.reconstitute(projectId, null, timestamp));
        assertThrows(NullPointerException.class, () -> ProjectUser.reconstitute(projectId, userId, null));
    }
}
