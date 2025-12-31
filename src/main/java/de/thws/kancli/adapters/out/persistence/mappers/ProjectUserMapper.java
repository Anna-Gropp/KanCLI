package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.ProjectUserEntity;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProjectUserMapper extends BaseMapper<ProjectUser, ProjectUserEntity> {

    @Override
    public ProjectUser toDomain(ProjectUserEntity entity) {
        if (entity == null) return null;

        return ProjectUser.reconstitute(
            ProjectId.of(entity.getProjectId()),
            UserId.of(entity.getUserId()),
            entity.getAssignedAt()
        );
    }

    @Override
    public ProjectUserEntity toEntity(ProjectUser domain) {
        if (domain == null) return null;

        final ProjectUserEntity entity = ProjectUserEntity.create();
        entity.setProjectId(domain.getProjectId().value());
        entity.setUserId(domain.getUserId().value());
        entity.setAssignedAt(domain.getAssignedAt());

        return entity;
    }
}
