package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import de.thws.kancli.adapters.out.persistence.entities.TaskEntity;
import de.thws.kancli.application.domain.models.*;

class TaskMapperTest extends MapperTestTemplate<Task, TaskEntity> {

    private final TaskMapper mapper = new TaskMapper();

    @Override
    protected BaseMapper<Task, TaskEntity> mapper() {
        return mapper;
    }

    @Override
    protected Task createDomainInstance(String suffix) {
        LocalDateTime now = LocalDateTime.now();
        return Task.reconstitute(
            TaskId.of(100L + Integer.parseInt(suffix)),
            "Title " + suffix,
            "Description " + suffix,
            TaskState.TODO,
            TaskCategory.FEATURE,
            ProjectId.of(200L + Integer.parseInt(suffix)),
            UserId.of(300L + Integer.parseInt(suffix)),
            now,
            now
        );
    }

    @Override
    protected void assertDomainEqualsEntity(Task domain, TaskEntity entity) {
        assertNotNull(domain);
        assertNotNull(entity);

        assertEquals(getDomainId(domain), entity.getId());
        assertEquals(domain.getTitle(), entity.getTitle());
        assertEquals(domain.getDescription(), entity.getDescription());
        assertEquals(domain.getState().name(), entity.getState().name());
        assertEquals(domain.getCategory().name(), entity.getCategory().name());
        assertEquals(domain.getProjectId().value(), entity.getProjectId());

        if (domain.getAssignedUserId() != null) {
            assertEquals(domain.getAssignedUserId().value(), entity.getAssignedUserId());
        } else {
            assertNull(entity.getAssignedUserId());
        }

        assertEquals(domain.getCreatedAt(), entity.getCreatedAt());
        assertEquals(domain.getUpdatedAt(), entity.getUpdatedAt());
    }

    @Override
    protected void assertDomainEqualsDomain(Task original, Task result) {
        assertNotNull(original);
        assertNotNull(result);
        
        assertEquals(original.getTitle(), result.getTitle());
        assertEquals(original.getDescription(), result.getDescription());
        assertEquals(original.getState(), result.getState());
        assertEquals(original.getCategory(), result.getCategory());
        assertEquals(original.getProjectId(), result.getProjectId());
        assertEquals(original.getAssignedUserId(), result.getAssignedUserId());
        assertEquals(original.getCreatedAt(), result.getCreatedAt());
        assertEquals(original.getUpdatedAt(), result.getUpdatedAt());
    }
}
