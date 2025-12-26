package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Task;

public class TaskResult extends SingleModelResult<Task> {

    public TaskResult() {
        super();
    }

    public TaskResult(final Task task) {
        super(task);
    }
}