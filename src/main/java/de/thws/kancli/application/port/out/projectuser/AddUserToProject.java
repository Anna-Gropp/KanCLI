package de.thws.kancli.application.port.out.projectuser;

import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface AddUserToProject {
	NoContentResult save(ProjectUser projectUser);
}