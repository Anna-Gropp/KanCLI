package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.results.TaskResult;

public interface UpdateTask {
	TaskResult update(Task task);
}