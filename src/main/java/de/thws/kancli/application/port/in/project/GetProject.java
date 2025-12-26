package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface GetProject {
	Result<Project> execute(ProjectId id);
}