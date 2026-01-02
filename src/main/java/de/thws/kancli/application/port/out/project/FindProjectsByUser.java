package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.ProjectsResult;
import de.thws.kancli.application.port.out.PageRequest;

public interface FindProjectsByUser {
    ProjectsResult findByUserId(UserId userId, PageRequest pageRequest);
}
