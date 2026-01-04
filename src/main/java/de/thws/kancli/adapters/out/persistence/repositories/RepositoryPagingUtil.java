package de.thws.kancli.adapters.out.persistence.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.function.Function;


public class RepositoryPagingUtil {
    public static <E, D, R> R findByAttributePaged(
            EntityManager em,
            String queryString,
            String countQueryString,
            String attributeName,
            Object attributePattern,
            int offset,
            int size,
            Class<E> entityClass,
            Function<E, D> mapper,
            ResultBuilder<List<D>, Integer, R> resultBuilder) {
        TypedQuery<E> query = em.createQuery(queryString, entityClass);
        TypedQuery<Long> countQuery = em.createQuery(countQueryString, Long.class);
        if (attributeName != null) {
            query.setParameter(attributeName, attributePattern);
            countQuery.setParameter(attributeName, attributePattern);
        }
        Long total = countQuery.getSingleResult();
        query.setFirstResult(offset);
        query.setMaxResults(size);
        List<E> entities = query.getResultList();
        List<D> domainList = entities.stream().map(mapper).toList();
        return resultBuilder.apply(domainList, total.intValue());
    }

    @FunctionalInterface
    public interface ResultBuilder<T, U, R> {
        R apply(T t, U u);
    }
}
