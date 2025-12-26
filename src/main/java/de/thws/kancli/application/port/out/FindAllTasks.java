package de.thws.kancli.application.port.out;

import de.thws.kancli.application.domain.results.TasksResult;

public interface FindAllTasks {
	TasksResult findAll(PageRequest pageRequest);
}