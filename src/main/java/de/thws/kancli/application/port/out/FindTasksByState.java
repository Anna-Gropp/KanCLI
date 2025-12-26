package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByState {
	TasksResult findByState(TaskState state, PageRequest pageRequest);
}