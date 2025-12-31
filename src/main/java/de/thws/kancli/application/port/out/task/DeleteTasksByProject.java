package de.thws.kancli.application.port.out.task;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface DeleteTasksByProject {
	NoContentResult deleteByProjectId(ProjectId projectId);
}