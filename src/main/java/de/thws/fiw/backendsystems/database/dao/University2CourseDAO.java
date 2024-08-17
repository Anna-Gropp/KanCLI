package de.thws.fiw.backendsystems.database.dao;

import de.thws.fiw.backendsystems.database.models.CourseDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;

public interface University2CourseDAO extends IDatabaseRelationAccessObject<CourseDBModel> {

    CollectionModelResult<CourseDBModel> readByCourseName(long primaryId, boolean onlyLinked, String courseName, SearchParameter searchParameter);

}
