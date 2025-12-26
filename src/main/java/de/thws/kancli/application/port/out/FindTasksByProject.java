package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByProject {
	TasksResult findByProjectId(ProjectId projectId, PageRequest pageRequest);
}