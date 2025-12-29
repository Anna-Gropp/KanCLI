package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.adapters.out.persistence.entities.TagEntity;

public class TagMapperTest extends MapperTestTemplate<Tag, TagEntity> {

    private final TagMapper mapper = new TagMapper();

    @Override
    protected BaseMapper<Tag, TagEntity> mapper() {
        return mapper;
    }

    @Override
    protected Tag createDomainInstance(String suffix) {
        return Tag.createNew("Tag " + suffix);
    }

    @Override
    protected void assertDomainEqualsEntity(Tag domain, TagEntity entity) {
        assertNotNull(domain);
        assertNotNull(entity);
        
        assertEquals(entity.getId(), getDomainId(domain));
        assertEquals(entity.getName(), domain.getName());
    }

    @Override
    protected void assertDomainEqualsDomain(Tag original, Tag result) {
        assertNotNull(original);
        assertNotNull(result);

        assertEquals(original.getName(), result.getName());
    }
}
