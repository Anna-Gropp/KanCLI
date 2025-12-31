package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.ProjectEntity;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProjectMapper extends BaseMapper<Project, ProjectEntity> {

    @Override
    public Project toDomain(ProjectEntity entity) {
        if (entity == null) return null;

        return Project.reconstitute(
            ProjectId.of(entity.getId()),
            entity.getName(),
            entity.getDescription(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    @Override
    public ProjectEntity toEntity(Project domain) {
        if (domain == null) return null;

        final ProjectEntity entity = ProjectEntity.create();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setName(domain.getName());
        entity.setDescription(domain.getDescription());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        
        return entity;
    }
}
