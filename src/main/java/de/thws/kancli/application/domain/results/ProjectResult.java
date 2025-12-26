package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Project;

public class ProjectResult extends SingleModelResult<Project> {

    public ProjectResult() {
        super();
    }

    public ProjectResult(final Project project) {
        super(project);
    }
}