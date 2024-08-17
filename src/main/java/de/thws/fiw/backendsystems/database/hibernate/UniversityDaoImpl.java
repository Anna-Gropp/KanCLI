package de.thws.fiw.backendsystems.database.hibernate;

import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.dao.UniversityDAO;
import de.thws.fiw.backendsystems.database.models.UniversityDBModel;
import de.thws.fiw.backendsystems.database.populate.PopulateDatabase;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;
import de.thws.fiw.backendsystems.database.results.NoContentResult;
import de.thws.fiw.backendsystems.database.results.SingleModelResult;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UniversityDaoImpl implements UniversityDAO {
    @Inject
    EntityManager entityManager;

    @Inject
    PopulateDatabase populateDatabase;

    public UniversityDaoImpl() {
    }

    @PostConstruct
    private void populate() {
        this.populateDatabase.populate(this);
    }

    @Override
    @Transactional
    public NoContentResult create(UniversityDBModel model) {
        this.entityManager.persist(model);
        return new NoContentResult();
    }

    @Override
    @Transactional
    public SingleModelResult<UniversityDBModel> readById(long id) {
        try {
            final UniversityDBModel result = this.entityManager.find(UniversityDBModel.class, id);
            return new SingleModelResult<>(result);
        } catch( IllegalArgumentException e ) {
            return new SingleModelResult<>();
        }
    }

    @Override
    @Transactional
    public CollectionModelResult<UniversityDBModel> readAll() {
        final var cb = this.entityManager.getCriteriaBuilder();
        final var cq = cb.createQuery(UniversityDBModel.class);
        final var rootEntry = cq.from(UniversityDBModel.class);

        final var all = cq.select(rootEntry).where();
        final var allQuery = this.entityManager.createQuery(all);

        final var result = allQuery.getResultList();

        return new CollectionModelResult<>(result);
    }

    @Override
    @Transactional
    public CollectionModelResult<UniversityDBModel> readByQuery(String q, SearchParameter searchParameter) {
        final var cb = this.entityManager.getCriteriaBuilder();
        final var query = cb.createQuery(UniversityDBModel.class);
        final var root = query.from(UniversityDBModel.class);
        final var predicateCity = cb.like(cb.lower(root.get("universityCity")), q.toLowerCase() + "%");
        final var order = cb.asc(root.get("id"));

        query.select(root).where(predicateCity).orderBy(order);

        final var result = this.entityManager.createQuery(query)
                .setFirstResult((int)searchParameter.getOffset())
                .setMaxResults((int)searchParameter.getSize())
                .getResultList();

        return new CollectionModelResult<>(result);
    }

    @Override
    @Transactional
    public NoContentResult update(UniversityDBModel model) {
        this.entityManager.merge(model);
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult delete(long id) {
        try {
            var model = this.entityManager.find(UniversityDBModel.class, id);
            this.entityManager.remove(model);
            return new NoContentResult();
        }
        catch( IllegalArgumentException e ) {
            return new NoContentResult();
        }
    }
}
