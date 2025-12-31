package de.thws.kancli.application.port.out.projectuser;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveUserFromAllProjects {
	NoContentResult deleteByUserId(UserId userId);
}