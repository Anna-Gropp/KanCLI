package de.thws.kancli.application.port.out.tag;

import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.TagsResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindTagsByTask {
	TagsResult findByTaskId(TaskId taskId, PageRequest pageRequest);
}