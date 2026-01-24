package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.TagEntity;
import de.thws.kancli.application.domain.models.Tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
