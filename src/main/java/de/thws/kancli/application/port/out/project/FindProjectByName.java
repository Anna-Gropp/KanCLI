package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.results.ProjectResult;

public interface FindProjectByName {
	ProjectResult findByName(String name);
}