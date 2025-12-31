package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface DeleteProject {
	NoContentResult deleteById(ProjectId id);
}