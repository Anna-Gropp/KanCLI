package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.results.ProjectResult;

public interface UpdateProject {
	ProjectResult update(Project project);
}