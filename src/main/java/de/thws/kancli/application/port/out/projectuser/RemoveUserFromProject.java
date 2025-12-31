package de.thws.kancli.application.port.out.projectuser;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveUserFromProject {
	NoContentResult delete(ProjectId projectId, UserId userId);
}