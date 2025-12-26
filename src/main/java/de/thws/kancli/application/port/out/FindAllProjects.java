package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.ProjectsResult;

public interface FindAllProjects {
	ProjectsResult findAll(PageRequest pageRequest);
}