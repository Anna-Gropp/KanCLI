package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.results.TagResult;

public interface FindTagById {
	TagResult findById(TagId id);
}