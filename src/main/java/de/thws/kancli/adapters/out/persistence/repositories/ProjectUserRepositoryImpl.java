package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.ProjectUserEntity;
import de.thws.kancli.adapters.out.persistence.mappers.ProjectUserMapper;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.port.out.projectuser.AddUserToProject;
import de.thws.kancli.application.port.out.projectuser.RemoveUserFromProject;
import de.thws.kancli.application.port.out.projectuser.RemoveAllUsersFromProject;
import de.thws.kancli.application.port.out.projectuser.RemoveUserFromAllProjects;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ProjectUserRepositoryImpl implements
    AddUserToProject, 
    RemoveAllUsersFromProject, 
    RemoveUserFromAllProjects, 
    RemoveUserFromProject {


    @Inject
    EntityManager em;

    @Inject
    ProjectUserMapper mapper;

    @Override
    @Transactional    
    public NoContentResult save(ProjectUser projectUser) {
        ProjectUserEntity entity = mapper.toEntity(projectUser);
        if (entity == null || entity.getProjectId() == null || entity.getUserId() == null) {
            throw new IllegalArgumentException("ProjectUser, ProjectId or UserId is null");
        }
        ProjectUserEntity.ProjectUserId id = new ProjectUserEntity.ProjectUserId(entity.getProjectId(), entity.getUserId());
        if (em.find(ProjectUserEntity.class, id) != null) {
            throw new IllegalArgumentException("ProjectUser with this combination already exists (projectId: " + entity.getProjectId() + ", userId: " + entity.getUserId() + ")");
        }
        em.persist(entity);
        em.flush();
        return new NoContentResult();
    }


    @Override
    @Transactional
    public NoContentResult delete(ProjectId projectId, UserId userId) {
        ProjectUserEntity.ProjectUserId id = new ProjectUserEntity.ProjectUserId(projectId.value(), userId.value());
        ProjectUserEntity entity = em.find(ProjectUserEntity.class, id);
        if (entity != null) {
            em.remove(entity);
        }
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult deleteByProjectId(ProjectId projectId) {
        String jpql = "DELETE FROM ProjectUserEntity pu WHERE pu.id.projectId = :projectId";
        em.createQuery(jpql)
            .setParameter("projectId", projectId.value())
            .executeUpdate();
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult deleteByUserId(UserId userId) {
        String jpql = "DELETE FROM ProjectUserEntity pu WHERE pu.id.userId = :userId";
        em.createQuery(jpql)
            .setParameter("userId", userId.value())
            .executeUpdate();
        return new NoContentResult();
    }

}