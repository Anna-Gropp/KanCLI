package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.port.in.Result;

public interface CreateTask {

	Result<Task> execute(CreateTaskCommand command);

	record CreateTaskCommand(
			String title,
			String description,
			TaskCategory category,
			ProjectId projectId,
			UserId assignedUserId
	) {
	}
}
