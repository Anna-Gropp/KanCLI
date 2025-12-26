package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveAllTagsFromTask {
	NoContentResult deleteByTaskId(TaskId taskId);
}