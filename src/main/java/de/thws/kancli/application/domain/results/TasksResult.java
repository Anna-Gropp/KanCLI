package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Task;

import java.util.List;

public class TasksResult extends CollectionModelResult<Task> {

    public TasksResult() {
        super();
    }

    public TasksResult(final List<Task> tasks, int totalNumberOfResult) {
        super(tasks);
    }
}