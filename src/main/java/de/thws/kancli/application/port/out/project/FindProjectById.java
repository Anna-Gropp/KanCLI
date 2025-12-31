package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.ProjectResult;

public interface FindProjectById {
	ProjectResult findById(ProjectId id);
}