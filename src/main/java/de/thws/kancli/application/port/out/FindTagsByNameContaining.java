package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.TagsResult;

public interface FindTagsByNameContaining {
	TagsResult findByNameContaining(String name, PageRequest pageRequest);
}