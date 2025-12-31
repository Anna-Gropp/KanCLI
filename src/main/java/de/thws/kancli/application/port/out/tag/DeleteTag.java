package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface DeleteTag {
	NoContentResult deleteById(TagId id);
}