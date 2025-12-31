package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.results.ProjectsResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindAllProjects {
	ProjectsResult findAll(PageRequest pageRequest);
}