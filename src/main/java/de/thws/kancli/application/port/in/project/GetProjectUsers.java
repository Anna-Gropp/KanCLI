package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.User;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface GetProjectUsers {
	Result<List<User>> execute(ProjectId projectId);
}