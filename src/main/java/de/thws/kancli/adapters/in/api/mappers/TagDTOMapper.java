package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateTagRequest;
import de.thws.kancli.adapters.in.api.dto.TagData;
import de.thws.kancli.application.domain.models.Tag;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TagDTOMapper extends BaseDTOMapper<Tag, TagData> {

	@Override
	public TagData toDTO(Tag tag) {
		if (tag == null) {
			return null;
		}

		return new TagData(
				tag.getId() != null ? tag.getId().value() : null,
				tag.getName()
		);
	}

	public Tag toDomain(CreateTagRequest req) {
		if (req == null) {
			return null;
		}

		return Tag.createNew(req.name());
	}
}
