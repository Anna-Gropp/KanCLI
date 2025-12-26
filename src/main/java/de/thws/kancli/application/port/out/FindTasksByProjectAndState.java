package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByProjectAndState {
	TasksResult findByProjectIdAndState(ProjectId projectId, TaskState state, PageRequest pageRequest);
}