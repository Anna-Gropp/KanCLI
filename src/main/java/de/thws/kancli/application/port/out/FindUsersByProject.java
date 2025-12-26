package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.results.CollectionModelResult;

public interface FindUsersByProject {
	CollectionModelResult<ProjectUser> findByProjectId(ProjectId projectId);
}