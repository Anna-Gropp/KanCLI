package de.thws.kancli.application.port.out.tasktag;

import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.results.NoContentResult;

public interface AddTagToTask {
	NoContentResult save(TaskTag taskTag);
}