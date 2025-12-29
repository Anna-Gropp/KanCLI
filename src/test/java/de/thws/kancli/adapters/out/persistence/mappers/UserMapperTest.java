package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import de.thws.kancli.adapters.out.persistence.entities.UserEntity;
import de.thws.kancli.application.domain.models.User;

class UserMapperTest extends MapperTestTemplate<User, UserEntity> {

    private final UserMapper mapper = new UserMapper();

    @Override
    protected BaseMapper<User, UserEntity> mapper() {
        return mapper;
    }

    @Override
    protected User createDomainInstance(String suffix) {
        return User.createNew(
            "user" + suffix,
            "user" + suffix + "@example.com",
            "passwordHash" + suffix
        );
    }

    @Override
    protected void assertDomainEqualsEntity(User domain, UserEntity entity) {
        assertNotNull(domain);
        assertNotNull(entity);

        assertEquals(entity.getId(), getDomainId(domain));
        assertEquals(entity.getUsername(), domain.getUsername());
        assertEquals(entity.getEmail(), domain.getEmail());
        assertEquals(entity.getPasswordHash(), domain.getPasswordHash());
        assertEquals(entity.getCreatedAt(), domain.getCreatedAt());
        assertEquals(entity.getUpdatedAt(), domain.getUpdatedAt());
    }

    @Override
    protected void assertDomainEqualsDomain(User original, User result) {
        assertNotNull(original);
        assertNotNull(result);
        
        assertEquals(original.getUsername(), result.getUsername());
        assertEquals(original.getEmail(), result.getEmail());
        assertEquals(original.getPasswordHash(), result.getPasswordHash());
        assertEquals(original.getCreatedAt(), result.getCreatedAt());
        assertEquals(original.getUpdatedAt(), result.getUpdatedAt());
    }
}
