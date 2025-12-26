package de.thws.kancli.application.port.in.tag;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.port.in.Result;

import java.util.List;

public interface GetTaskTags {
	Result<List<Tag>> execute(TaskId taskId);
}
