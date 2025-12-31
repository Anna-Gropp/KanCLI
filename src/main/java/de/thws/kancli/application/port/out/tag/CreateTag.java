package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.results.TagResult;

public interface CreateTag {
	TagResult create(Tag tag);
}