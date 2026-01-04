package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.UserEntity;
import de.thws.kancli.adapters.out.persistence.mappers.UserMapper;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.UserResult;
import de.thws.kancli.application.domain.results.UsersResult;
import de.thws.kancli.application.port.out.PageRequest;
import de.thws.kancli.application.port.out.user.CreateUser;
import de.thws.kancli.application.port.out.user.UpdateUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import de.thws.kancli.application.port.out.user.DeleteUser;
import de.thws.kancli.application.port.out.user.FindAllUsers;
import de.thws.kancli.application.port.out.user.FindUserByEmail;
import de.thws.kancli.application.port.out.user.FindUserById;
import de.thws.kancli.application.port.out.user.FindUserByUsername;
import de.thws.kancli.application.port.out.user.FindUsersByProject;
import de.thws.kancli.application.port.out.user.FindUsersByUsernameContaining;

@ApplicationScoped
public class UserRepositoryImpl implements
    CreateUser, 
    UpdateUser, 
    DeleteUser, 
    FindAllUsers, 
    FindUsersByProject, 
    FindUsersByUsernameContaining, 
    FindUserById,
    FindUserByEmail, 
    FindUserByUsername {
    
    @Inject
    EntityManager em;

    @Inject
    UserMapper mapper;

    @Override
    @Transactional
    public UserResult create(User user) {
        if (user.hasId()) {
            throw new IllegalArgumentException("New user must not have an ID (was: " + user.getId() + ")");
        }
        UserEntity entity = mapper.toEntity(user);
        em.persist(entity);
        em.flush();
        return new UserResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public UserResult update(User user) {
        if (!user.hasId()) {
            throw new IllegalArgumentException("User to update must have an ID");
        }
        UserEntity entity = em.find(UserEntity.class, user.getId().value());
        if (entity == null) {
            throw new IllegalArgumentException("User with ID " + user.getId() + " not found");
        }
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setPasswordHash(user.getPasswordHash());
        entity.setUpdatedAt(java.time.LocalDateTime.now());
        em.merge(entity);
        em.flush();
        return new UserResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public NoContentResult deleteById(UserId userId) {
        UserEntity entity = em.find(UserEntity.class, userId.value());
        if (entity != null) {
            em.remove(entity);
        }
        return new NoContentResult();
    }

    @Override
    @Transactional
    public UsersResult findAll(PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT u FROM UserEntity u ORDER BY u.id",
            "SELECT COUNT(u) FROM UserEntity u",
            null,
            null,
            pageRequest.offset(),
            pageRequest.size(),
            UserEntity.class,
            mapper::toDomain,
            UsersResult::new
        );
    }

    @Override
    @Transactional
    public UsersResult findByProjectId(ProjectId projectId, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT u FROM UserEntity u JOIN ProjectUserEntity pu ON pu.id.userId = u.id WHERE pu.id.projectId = :projectId ORDER BY u.id",
            "SELECT COUNT(u) FROM UserEntity u JOIN ProjectUserEntity pu ON pu.id.userId = u.id WHERE pu.id.projectId = :projectId",
            "projectId",
            projectId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            UserEntity.class,
            mapper::toDomain,
            UsersResult::new
        );
    }

    @Override
    @Transactional
    public UsersResult findByUsernameContaining(String username, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT u FROM UserEntity u WHERE u.username LIKE :username ORDER BY u.id",
            "SELECT COUNT(u) FROM UserEntity u WHERE u.username LIKE :username",
            "username",
            "%" + username + "%",
            pageRequest.offset(),
            pageRequest.size(),
            UserEntity.class,
            mapper::toDomain,
            UsersResult::new
        );
    }

    @Override
    @Transactional
    public UserResult findById(UserId userId) {
        UserEntity entity = em.find(UserEntity.class, userId.value());
        if (entity == null) {
            return new UserResult();  
        } else {
            return new UserResult(mapper.toDomain(entity)); 
        }
    }

    @Override
    @Transactional
    public UserResult findByEmail(String email) {
        var query = em.createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class);
        var entity = query.setParameter("email", email).getResultStream().findFirst().orElse(null);
        if (entity == null) {
            return new UserResult();
        } else {
            return new UserResult(mapper.toDomain(entity));
        }
    }

    @Override
    @Transactional
    public UserResult findByUsername(String username) {
        var query = em.createQuery("SELECT u FROM UserEntity u WHERE u.username = :username", UserEntity.class);
        var entity = query.setParameter("username", username).getResultStream().findFirst().orElse(null);
        if (entity == null) {
            return new UserResult();
        } else {
            return new UserResult(mapper.toDomain(entity));
        }
    }
}