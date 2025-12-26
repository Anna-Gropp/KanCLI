package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllTags {

	Page<Tag> execute(GetAllTagsQuery query);

	record GetAllTagsQuery(
			String nameFilter,
			PageRequest pageRequest
	) {
	}
}