package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.results.TagResult;

public interface FindTagByName {
	TagResult findByName(String name);
}