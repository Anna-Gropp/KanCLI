package de.thws.kancli.application.port.out.task;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface DeleteTask {
	NoContentResult deleteById(TaskId id);
}