package de.thws.fiw.backendsystems.database.inmemory;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.dao.UniversityDAO;
import de.thws.fiw.backendsystems.database.models.UniversityDBModel;
import de.thws.fiw.backendsystems.database.populate.PopulateDatabase;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import org.apache.commons.lang3.ObjectUtils;

import java.util.function.Predicate;

public class UniversityInMemoryStorage extends AbstractInMemoryStorage<UniversityDBModel> implements UniversityDAO  {

    @Inject
    PopulateDatabase populateDatabase;

    public UniversityInMemoryStorage() {
    }

    @PostConstruct
    private void populate() {
        this.populateDatabase.populate(this);
    }

    public CollectionModelResult<UniversityDBModel> readByQuery(String query, SearchParameter searchParameter )
    {
        return this.readByPredicate(
                byQuery(query),
                byId(),
                searchParameter.getOffset(),
                searchParameter.getSize()
        );
    }

    private Predicate<UniversityDBModel> byQuery(String query) {
        final String q = ObjectUtils.defaultIfNull(query, "").toLowerCase();
        return model -> q.isEmpty()
                || model.getUniversityName().toLowerCase().contains(q)
                || model.getUniversityCity().toLowerCase().contains(q)
                || model.getUniversityCountry().toLowerCase().contains(q);
    }
}
