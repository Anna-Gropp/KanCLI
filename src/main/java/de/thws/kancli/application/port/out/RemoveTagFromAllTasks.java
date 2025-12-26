package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveTagFromAllTasks {
	NoContentResult deleteByTagId(TagId tagId);
}