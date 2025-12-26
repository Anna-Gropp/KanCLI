package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface AssignUserToProject {

	Result<ProjectUser> execute(AssignUserCommand command);

	record AssignUserCommand(
			ProjectId projectId,
			UserId userId
	) {
	}
}