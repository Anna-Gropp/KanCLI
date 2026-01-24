package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.adapters.out.persistence.entities.TaskTagEntity;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskTag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TaskTagMapperTest extends MapperTestTemplate<TaskTag, TaskTagEntity> {

	private final TaskTagMapper mapper = new TaskTagMapper();

	@Override
	protected BaseMapper<TaskTag, TaskTagEntity> mapper() {
		return mapper;
	}

	@Override
	protected TaskTag createDomainInstance(String suffix) {
		return TaskTag.create(
				TaskId.of(100L + Integer.parseInt(suffix)),
				TagId.of(200L + Integer.parseInt(suffix))
		);
	}

	// Composite key, no single ID
	@Override
	protected void setEntityId(TaskTagEntity entity, Long id) {
	}

	@Override
	protected Long getDomainId(TaskTag domain) {
		return null;
	}

	@Override
	protected void assertDomainEqualsEntity(TaskTag domain, TaskTagEntity entity) {
		assertNotNull(domain);
		assertNotNull(entity);

		assertEquals(domain.getTaskId().value(), entity.getTaskId());
		assertEquals(domain.getTagId().value(), entity.getTagId());
	}

	@Override
	protected void assertDomainEqualsDomain(TaskTag original, TaskTag result) {
		assertNotNull(original);
		assertNotNull(result);

		assertEquals(original.getTaskId(), result.getTaskId());
		assertEquals(original.getTagId(), result.getTagId());
	}
}
