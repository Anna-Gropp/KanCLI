package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteProject {
	Result<Void> execute(ProjectId id);
}