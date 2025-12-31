package de.thws.kancli.application.port.out.tasktag;

import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface RemoveTagFromTask {
	NoContentResult delete(TaskId taskId, TagId tagId);
}