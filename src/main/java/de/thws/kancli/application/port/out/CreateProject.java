package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.results.ProjectResult;

public interface CreateProject {
	ProjectResult create(Project project);
}