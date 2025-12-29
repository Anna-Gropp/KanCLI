package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import de.thws.kancli.adapters.out.persistence.entities.ProjectUserEntity;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.UserId;

class ProjectUserMapperTest extends MapperTestTemplate<ProjectUser, ProjectUserEntity> {

    private final ProjectUserMapper mapper = new ProjectUserMapper();

    @Override
    protected BaseMapper<ProjectUser, ProjectUserEntity> mapper() {
        return mapper;
    }

    @Override
    protected ProjectUser createDomainInstance(String suffix) {
        LocalDateTime now = LocalDateTime.now();
        return ProjectUser.reconstitute(
            ProjectId.of(100L + Integer.parseInt(suffix)),
            UserId.of(200L + Integer.parseInt(suffix)),
            now
        );
    }

    // Composite key, no single ID
    @Override
    protected void setEntityId(ProjectUserEntity entity, Long id) {} 

    @Override
    protected Long getDomainId(ProjectUser domain) {
        return null; 
    }

    @Override
    protected void assertDomainEqualsEntity(ProjectUser domain, ProjectUserEntity entity) {
        assertNotNull(domain);
        assertNotNull(entity);
        
        assertEquals(domain.getProjectId().value(), entity.getProjectId());
        assertEquals(domain.getUserId().value(), entity.getUserId());
        assertEquals(domain.getAssignedAt(), entity.getAssignedAt());
    }

    @Override
    protected void assertDomainEqualsDomain(ProjectUser original, ProjectUser result) {
        assertNotNull(original);
        assertNotNull(result);

        assertEquals(original.getProjectId(), result.getProjectId());
        assertEquals(original.getUserId(), result.getUserId());
        assertEquals(original.getAssignedAt(), result.getAssignedAt());
    }
}
