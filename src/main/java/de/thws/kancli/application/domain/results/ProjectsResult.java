package de.thws.kancli.application.domain.results;

import de.thws.kancli.application.domain.models.Project;

import java.util.List;

public class ProjectsResult extends CollectionModelResult<Project> {

    public ProjectsResult() {
        super();
    }

    public ProjectsResult(final List<Project> projects, int totalNumberOfResult) {
        super(projects);
        this.setTotalNumberOfResult(totalNumberOfResult);
    }
}