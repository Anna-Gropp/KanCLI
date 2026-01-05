package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.ProjectEntity;
import de.thws.kancli.adapters.out.persistence.mappers.ProjectMapper;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.ProjectResult;
import de.thws.kancli.application.domain.results.ProjectsResult;
import de.thws.kancli.application.port.out.PageRequest;
import de.thws.kancli.application.port.out.project.CreateProject;
import de.thws.kancli.application.port.out.project.DeleteProject;
import de.thws.kancli.application.port.out.project.UpdateProject;
import de.thws.kancli.application.port.out.project.FindAllProjects;
import de.thws.kancli.application.port.out.project.FindProjectById;
import de.thws.kancli.application.port.out.project.FindProjectByName;
import de.thws.kancli.application.port.out.project.FindProjectsByNameContaining;
import de.thws.kancli.application.port.out.project.FindProjectsByUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ProjectRepositoryImpl implements
    CreateProject,
    UpdateProject,
    DeleteProject,
    FindAllProjects,
    FindProjectsByUser,
    FindProjectsByNameContaining,
    FindProjectById,
    FindProjectByName
    {

    @Inject
    EntityManager em;

    @Inject
    ProjectMapper mapper;

    @Transactional
    public ProjectResult create(Project project) {
        if (project.hasId()) {
            throw new IllegalArgumentException("New project must not have an ID (was: " + project.getId() + ")");
        }
        ProjectEntity entity = mapper.toEntity(project);
        em.persist(entity);
        em.flush();
        return new ProjectResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public ProjectResult update(Project project) {
        if (!project.hasId()) {
            throw new IllegalArgumentException("Project to update must have an ID");
        }
        ProjectEntity entity = em.find(ProjectEntity.class, project.getId().value());
        if (entity == null) {
            throw new IllegalArgumentException("Project with ID " + project.getId() + " not found");
        }
        entity.setName(project.getName());
        entity.setDescription(project.getDescription());
        entity.setUpdatedAt(java.time.LocalDateTime.now());
        em.merge(entity);
        em.flush();
        return new ProjectResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public NoContentResult deleteById(ProjectId projectId) {
        ProjectEntity entity = em.find(ProjectEntity.class, projectId.value());
        if (entity != null) {
            em.remove(entity);
        }
        return new NoContentResult();
    }

    @Override
    @Transactional
    public ProjectsResult findAll(PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT p FROM ProjectEntity p ORDER BY p.id",
            "SELECT COUNT(p) FROM ProjectEntity p",
            null,
            null,
            pageRequest.offset(),
            pageRequest.size(),
            ProjectEntity.class,
            mapper::toDomain,
            ProjectsResult::new
        );
    }

    @Override
    @Transactional
    public ProjectsResult findByUserId(UserId userId, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT p FROM ProjectEntity p JOIN ProjectUserEntity pu ON pu.id.projectId = p.id WHERE pu.id.userId = :userId ORDER BY p.id",
            "SELECT COUNT(p) FROM ProjectEntity p JOIN ProjectUserEntity pu ON pu.id.projectId = p.id WHERE pu.id.userId = :userId",
            "userId",
            userId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            ProjectEntity.class,
            mapper::toDomain,
            ProjectsResult::new
        );
    }

    @Override
    @Transactional
    public ProjectsResult findByNameContaining(String name, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT p FROM ProjectEntity p WHERE p.name LIKE :name ORDER BY p.id",
            "SELECT COUNT(p) FROM ProjectEntity p WHERE p.name LIKE :name",
            "name",
            "%" + name + "%",
            pageRequest.offset(),
            pageRequest.size(),
            ProjectEntity.class,
            mapper::toDomain,
            ProjectsResult::new
        );
    }

    @Override
    @Transactional
    public ProjectResult findById(ProjectId projectId) {
        ProjectEntity entity = em.find(ProjectEntity.class, projectId.value());
        if (entity == null) {
            return new ProjectResult();  
        } else {
            return new ProjectResult(mapper.toDomain(entity));
        }       
    }

    @Override
    @Transactional
    public ProjectResult findByName(String name) {
        var jpql = em.createQuery("SELECT p FROM ProjectEntity p WHERE p.name = :name", ProjectEntity.class);
        var entity = jpql.setParameter("name", name).getResultStream().findFirst().orElse(null);
        if (entity == null) {
            return new ProjectResult();
        } else {
            return new ProjectResult(mapper.toDomain(entity));
        }
    }

}