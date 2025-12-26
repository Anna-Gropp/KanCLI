package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.ProjectUser;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.CollectionModelResult;

public interface FindProjectsByUser {
	CollectionModelResult<ProjectUser> findByUserId(UserId userId);
}