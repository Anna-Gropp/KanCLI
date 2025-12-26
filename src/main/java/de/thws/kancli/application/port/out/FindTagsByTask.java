package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.results.CollectionModelResult;

public interface FindTagsByTask {
	CollectionModelResult<TaskTag> findByTaskId(TaskId taskId);
}