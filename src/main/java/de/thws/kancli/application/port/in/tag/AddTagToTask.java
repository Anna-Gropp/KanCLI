package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.port.in.Result;

public interface AddTagToTask {

	Result<Task> execute(AddTagCommand command);

	record AddTagCommand(
			TaskId taskId,
			TagId tagId
	) {
	}
}