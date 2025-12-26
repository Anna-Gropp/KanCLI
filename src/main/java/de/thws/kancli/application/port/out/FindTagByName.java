package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.TagResult;

public interface FindTagByName {
	TagResult findByName(String name);
}