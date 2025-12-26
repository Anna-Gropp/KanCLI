package de.thws.kancli.application.port.in.project;

import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

public interface GetAllProjects {

	Page<Project> execute(GetAllProjectsQuery query);

	record GetAllProjectsQuery(
			String nameFilter,
			PageRequest pageRequest
	) {
	}
}