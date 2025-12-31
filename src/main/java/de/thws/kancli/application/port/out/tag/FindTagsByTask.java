package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.TagsResult;

public interface FindTagsByTask {
	TagsResult findByTaskId(TaskId taskId);
}