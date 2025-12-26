package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByAssignee {
	TasksResult findByAssignedUserId(UserId userId, PageRequest pageRequest);
}