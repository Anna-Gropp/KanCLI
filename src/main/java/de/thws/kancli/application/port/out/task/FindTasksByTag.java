package de.thws.kancli.application.port.out.task;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByTag {
	TasksResult findByTagId(TagId tagId);
}