package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveAllUsersFromProject {
	NoContentResult deleteByProjectId(ProjectId projectId);
}