package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface UnassignTask {
	Result<Task> execute(TaskId id);
}
