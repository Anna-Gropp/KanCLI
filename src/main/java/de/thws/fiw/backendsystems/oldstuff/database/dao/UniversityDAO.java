package de.thws.fiw.backendsystems.oldstuff.database.dao;

import de.thws.fiw.backendsystems.adapter.out.persistence.inmemory.IDatabaseAccessObject;
import de.thws.fiw.backendsystems.adapter.out.persistence.inmemory.SearchParameter;
import de.thws.fiw.backendsystems.adapter.out.persistence.inmemory.UniversityEntity;
import de.thws.fiw.backendsystems.domain.results.CollectionModelResult;

public interface UniversityDAO extends IDatabaseAccessObject<UniversityEntity>
{
    CollectionModelResult<UniversityEntity> readByQuery(String query, SearchParameter searchParameter);
}
