package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.TagsResult;

public interface FindAllTags {
	TagsResult findAll(PageRequest pageRequest);
}