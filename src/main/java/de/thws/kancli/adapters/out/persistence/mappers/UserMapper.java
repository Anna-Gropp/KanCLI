package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.UserEntity;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.domain.models.UserId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserMapper extends BaseMapper<User, UserEntity> {
    
    @Override
    public User toDomain(UserEntity entity) {
        if (entity == null) return null;

        return User.reconstitute(
            UserId.of(entity.getId()),
            entity.getUsername(),
            entity.getEmail(),
            entity.getPasswordHash(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }

    @Override
    public UserEntity toEntity(User domain) {
        if (domain == null) return null;
        
        final UserEntity entity = UserEntity.create();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setUsername(domain.getUsername());
        entity.setEmail(domain.getEmail());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

}
