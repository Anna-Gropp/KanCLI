package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface RemoveUserFromProject {
	Result<Void> execute(ProjectId projectId, UserId userId);
}