package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateProject {

	Result<Project> execute(UpdateProjectCommand command);

	record UpdateProjectCommand(
			ProjectId projectId,
			String name,
			String description
	) {
	}
}