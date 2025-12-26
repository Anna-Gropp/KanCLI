package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface CreateProject {

	Result<Project> execute(CreateProjectCommand command);

	record CreateProjectCommand(
			String name,
			String description,
			List<UserId> initialUserIds
	) {
	}
}