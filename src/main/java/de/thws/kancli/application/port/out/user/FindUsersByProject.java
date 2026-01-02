package de.thws.kancli.application.port.out.user;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.UsersResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindUsersByProject {
	UsersResult findByProjectId(ProjectId projectId, PageRequest pageRequest);
}