package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateTaskRequest;
import de.thws.kancli.adapters.in.api.dto.TaskData;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.UserId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskDTOMapper extends BaseDTOMapper<Task, TaskData> {

	@Override
	public TaskData toDTO(Task task) {
		if (task == null) {
			return null;
		}

		return new TaskData(
				task.getId() != null ? task.getId().value() : null,
				task.getTitle(),
				task.getDescription(),
				task.getState().name(),
				task.getCategory().name(),
				task.getProjectId().value(),
				task.getAssignedUserId() != null ? task.getAssignedUserId().value() : null,
				toInstant(task.getCreatedAt()),
				toInstant(task.getUpdatedAt())
		);
	}

	public Task toDomain(CreateTaskRequest req, UserId assignedUserId) {
		if (req == null) {
			return null;
		}

		return Task.createNew(
				req.title(),
				req.description(),
				TaskCategory.valueOf(req.category()),
				ProjectId.of(req.projectId()),
				assignedUserId
		);
	}
}
