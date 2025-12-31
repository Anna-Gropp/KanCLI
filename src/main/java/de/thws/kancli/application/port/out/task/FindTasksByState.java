package de.thws.kancli.application.port.out.task;

import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.results.TasksResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindTasksByState {
	TasksResult findByState(TaskState state, PageRequest pageRequest);
}