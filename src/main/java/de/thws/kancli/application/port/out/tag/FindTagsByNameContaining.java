package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.results.TagsResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindTagsByNameContaining {
	TagsResult findByNameContaining(String name, PageRequest pageRequest);
}