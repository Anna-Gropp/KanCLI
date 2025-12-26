package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.results.TasksResult;

public interface FindTasksByCategory {
	TasksResult findByCategory(TaskCategory category, PageRequest pageRequest);
}