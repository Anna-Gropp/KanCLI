package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.results.CollectionModelResult;

public interface FindTasksByTag {
	CollectionModelResult<TaskTag> findByTagId(TagId tagId);
}