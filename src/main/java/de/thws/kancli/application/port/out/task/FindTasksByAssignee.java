package de.thws.kancli.application.port.out.task;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.TasksResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindTasksByAssignee {
	TasksResult findByAssignedUserId(UserId userId, PageRequest pageRequest);
}