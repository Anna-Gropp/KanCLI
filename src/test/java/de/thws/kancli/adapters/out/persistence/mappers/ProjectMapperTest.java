package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import de.thws.kancli.adapters.out.persistence.entities.ProjectEntity;
import de.thws.kancli.application.domain.models.Project;

class ProjectMapperTest extends MapperTestTemplate<Project, ProjectEntity> {

    private final ProjectMapper mapper = new ProjectMapper();

    @Override
    protected BaseMapper<Project, ProjectEntity> mapper() {
        return mapper;
    }

    @Override
    protected Project createDomainInstance(String suffix) {
        return Project.createNew("Project " + suffix, "Desc " + suffix);
    }

    @Override
    protected void assertDomainEqualsEntity(Project domain, ProjectEntity entity) {
        assertNotNull(domain);
        assertNotNull(entity);
        
        assertEquals(entity.getId(), getDomainId(domain));
        assertEquals(entity.getName(), domain.getName());
        assertEquals(entity.getDescription(), domain.getDescription());
        assertEquals(entity.getCreatedAt(), domain.getCreatedAt());
        assertEquals(entity.getUpdatedAt(), domain.getUpdatedAt());
    }

    @Override
    protected void assertDomainEqualsDomain(Project original, Project result) {
        assertNotNull(original);
        assertNotNull(result);

        assertEquals(original.getName(), result.getName());
        assertEquals(original.getDescription(), result.getDescription());
        assertEquals(original.getCreatedAt(), result.getCreatedAt());
        assertEquals(original.getUpdatedAt(), result.getUpdatedAt());
    }
}
