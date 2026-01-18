package de.thws.kancli.adapters.in.api.mappers;

import de.thws.kancli.adapters.in.api.dto.CreateProjectRequest;
import de.thws.kancli.adapters.in.api.dto.ProjectData;
import de.thws.kancli.application.domain.models.Project;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProjectDTOMapper extends BaseDTOMapper<Project, ProjectData> {

	@Override
	public ProjectData toDTO(Project project) {
		if (project == null) {
			return null;
		}

		return new ProjectData(
				project.getId() != null ? project.getId().value() : null,
				project.getName(),
				project.getDescription(),
				toInstant(project.getCreatedAt()),
				toInstant(project.getUpdatedAt())
		);
	}

	public Project toDomain(CreateProjectRequest req) {
		if (req == null) {
			return null;
		}

		return Project.createNew(req.name(), req.description());
	}
}
