package de.thws.fiw.backendsystems.oldstuff.database.hibernate;

import de.thws.fiw.backendsystems.adapter.out.persistence.inmemory.SearchParameter;
import de.thws.fiw.backendsystems.adapter.out.persistence.inmemory.UniversityEntity;
import de.thws.fiw.backendsystems.domain.results.CollectionModelResult;
import de.thws.fiw.backendsystems.domain.results.NoContentResult;
import de.thws.fiw.backendsystems.domain.results.SingleModelResult;
import de.thws.fiw.backendsystems.oldstuff.database.dao.UniversityDAO;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UniversityDaoImpl implements UniversityDAO {
    @Inject
    EntityManager entityManager;


    public UniversityDaoImpl() {
    }


    @Override
    @Transactional
    public NoContentResult create( UniversityEntity model) {
        this.entityManager.persist(model);
        return new NoContentResult();
    }

    @Override
    @Transactional
    public SingleModelResult<UniversityEntity> readById(long id) {
        try {
            final UniversityEntity result = this.entityManager.find( UniversityEntity.class, id);
            return new SingleModelResult<>(result);
        } catch( IllegalArgumentException e ) {
            return new SingleModelResult<>();
        }
    }

    @Override
    @Transactional
    public CollectionModelResult<UniversityEntity> readAll() {
        final var cb = this.entityManager.getCriteriaBuilder();
        final var cq = cb.createQuery( UniversityEntity.class);
        final var rootEntry = cq.from( UniversityEntity.class);

        final var all = cq.select(rootEntry).where();
        final var allQuery = this.entityManager.createQuery(all);

        final var result = allQuery.getResultList();

        return new CollectionModelResult<>(result);
    }

    @Override
    @Transactional
    public CollectionModelResult<UniversityEntity> readByQuery(String q, SearchParameter searchParameter) {
        final var cb = this.entityManager.getCriteriaBuilder();
        final var query = cb.createQuery( UniversityEntity.class);
        final var root = query.from( UniversityEntity.class);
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
    public NoContentResult update( UniversityEntity model) {
        this.entityManager.merge(model);
        return new NoContentResult();
    }

    @Override
    @Transactional
    public NoContentResult delete(long id) {
        try {
            var model = this.entityManager.find( UniversityEntity.class, id);
            this.entityManager.remove(model);
            return new NoContentResult();
        }
        catch( IllegalArgumentException e ) {
            return new NoContentResult();
        }
    }
}
