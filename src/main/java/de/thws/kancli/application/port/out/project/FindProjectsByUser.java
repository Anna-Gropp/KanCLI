package de.thws.kancli.application.port.out.project;

import de.thws.kancli.application.domain.models.UserId;
import de.thws.kancli.application.domain.results.ProjectsResult;

public interface FindProjectsByUser {
    ProjectsResult findByUserId(UserId userId);
}
