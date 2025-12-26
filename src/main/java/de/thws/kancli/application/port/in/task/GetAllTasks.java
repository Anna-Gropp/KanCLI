package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllTasks {

	Page<Task> execute(GetTasksQuery query);

	record GetTasksQuery(
			ProjectId projectId,
			UserId assignedUserId,
			TaskState state,
			TaskCategory category,
			PageRequest pageRequest
	) {
	}
}
