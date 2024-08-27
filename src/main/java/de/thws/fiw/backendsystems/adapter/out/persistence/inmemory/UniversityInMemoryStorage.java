package de.thws.fiw.backendsystems.adapter.out.persistence.inmemory;

import de.thws.fiw.backendsystems.domain.results.CollectionModelResult;
import de.thws.fiw.backendsystems.oldstuff.database.dao.UniversityDAO;
import org.apache.commons.lang3.ObjectUtils;

import java.util.function.Predicate;

public class UniversityInMemoryStorage extends AbstractInMemoryStorage<UniversityEntity> implements UniversityDAO  {

    public UniversityInMemoryStorage() {
    }


    public CollectionModelResult<UniversityEntity> readByQuery(String query, SearchParameter searchParameter )
    {
        return this.readByPredicate(
                byQuery(query),
                byId(),
                searchParameter.getOffset(),
                searchParameter.getSize()
        );
    }

    private Predicate<UniversityEntity> byQuery(String query) {
        final String q = ObjectUtils.defaultIfNull(query, "").toLowerCase();
        return model -> q.isEmpty()
                || model.getUniversityName().toLowerCase().contains(q)
                || model.getUniversityCity().toLowerCase().contains(q)
                || model.getUniversityCountry().toLowerCase().contains(q);
    }
}
