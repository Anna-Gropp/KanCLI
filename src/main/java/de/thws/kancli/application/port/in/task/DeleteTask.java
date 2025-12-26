package de.thws.kancli.application.port.in.task;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface DeleteTask {
	Result<Void> execute(TaskId id);
}
