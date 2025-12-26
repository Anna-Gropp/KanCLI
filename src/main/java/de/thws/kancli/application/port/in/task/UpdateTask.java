package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface UpdateTask {

	Result<Task> execute(UpdateTaskCommand command);

	record UpdateTaskCommand(
			TaskId taskId,
			String title,
			String description,
			TaskCategory category
	) {
	}
}
