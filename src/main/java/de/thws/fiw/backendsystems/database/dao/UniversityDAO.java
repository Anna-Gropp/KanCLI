package de.thws.fiw.backendsystems.database.dao;

import de.thws.fiw.backendsystems.database.models.UniversityDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;

public interface UniversityDAO extends IDatabaseAccessObject<UniversityDBModel> {
    CollectionModelResult<UniversityDBModel> readByQuery(String query, SearchParameter searchParameter);
}
