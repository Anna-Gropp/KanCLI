package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface AssignTask {

	Result<Task> execute(AssignTaskCommand command);

	record AssignTaskCommand(
			TaskId taskId,
			UserId userId
	) {
	}
}
