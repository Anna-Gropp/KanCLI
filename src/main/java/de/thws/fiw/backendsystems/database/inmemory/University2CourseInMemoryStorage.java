package de.thws.fiw.backendsystems.database.inmemory;

import de.thws.fiw.backendsystems.database.dao.IDatabaseAccessObject;
import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.dao.University2CourseDAO;
import de.thws.fiw.backendsystems.database.models.CourseDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;

import java.util.Comparator;

public class University2CourseInMemoryStorage extends AbstractInMemoryRelationStorage<CourseDBModel> implements University2CourseDAO {
    private CourseInMemoryStorage courseInMemoryStorage;

    public University2CourseInMemoryStorage() {
    }

    @Override
    public CollectionModelResult<CourseDBModel> readByCourseName(long primaryId, boolean onlyLinked, String courseName, SearchParameter searchParameter) {
        return readSecondariesByPredicate(
                primaryId,
                onlyLinked,
                e -> e.getCourseName().equals(courseName),
                Comparator.comparing(CourseDBModel::getId),
                searchParameter.getOffset(),
                searchParameter.getSize()
        );
    }

    @Override
    protected IDatabaseAccessObject<CourseDBModel> getSecondaryStorage() {
        return this.courseInMemoryStorage;
    }
}
