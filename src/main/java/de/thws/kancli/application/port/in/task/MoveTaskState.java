package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskState;
import de.thws.kancli.application.port.in.Result;

public interface MoveTaskState {

	Result<Task> execute(MoveTaskStateCommand command);

	record MoveTaskStateCommand(
			TaskId taskId,
			TaskState newState
	) {
	}
}
