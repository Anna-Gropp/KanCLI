package de.thws.kancli.application.port.out.user;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.UsersResult;

public interface FindUsersByProject {
	UsersResult findByProjectId(ProjectId projectId);
}