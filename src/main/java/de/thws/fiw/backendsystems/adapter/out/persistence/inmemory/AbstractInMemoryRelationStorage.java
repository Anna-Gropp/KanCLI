package de.thws.fiw.backendsystems.adapter.out.persistence.inmemory;


import de.thws.fiw.backendsystems.domain.results.CollectionModelResult;
import de.thws.fiw.backendsystems.domain.results.NoContentResult;
import de.thws.fiw.backendsystems.domain.results.SingleModelResult;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.HashSetValuedHashMap;
import org.apache.commons.lang3.ObjectUtils;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class AbstractInMemoryRelationStorage<T extends AbstractInMemoryEntity> {
    protected MultiValuedMap<Long, Long> storage;

    protected AbstractInMemoryRelationStorage() {
        this.storage = new HashSetValuedHashMap<>();
    }

    public SingleModelResult<T> readById(final long primaryId, final long secondaryId) {
        if (this.storage.containsMapping(primaryId, secondaryId)) {
            return clone(primaryId, getSecondaryStorage().readById(secondaryId));
        } else {
            return new SingleModelResult<>();
        }
    }

    public CollectionModelResult<T> readAllSecondary(final long primaryId, boolean onlyLinked) {
        return readSecondariesByPredicate(
                primaryId,
                onlyLinked,
                e -> true,
                Comparator.comparing(AbstractInMemoryEntity::getId),
                0,
                Long.MAX_VALUE
        );
    }

    public NoContentResult create(final long primaryId, final T secondary) {
        getSecondaryStorage().create(secondary);
        this.storage.put(primaryId, secondary.getId());
        return new NoContentResult();
    }

    public NoContentResult update(final long primaryId, final T secondary) {
        getSecondaryStorage().update(secondary);

        if (this.storage.containsMapping(primaryId, secondary.getId()) == false) {
            this.storage.put(primaryId, secondary.getId());
        }

        return new NoContentResult();
    }

    public NoContentResult deleteRelation(final long primaryId, final long secondaryId) {
        if (this.storage.containsMapping(primaryId, secondaryId)) {
            this.storage.removeMapping(primaryId, secondaryId);
            return new NoContentResult();
        } else {
            return noMappingError();
        }
    }

    public NoContentResult deleteRelationsFromPrimary(final long primaryId) {
        this.storage.get(primaryId).stream().forEach(s -> deleteRelation(primaryId, s));
        return new NoContentResult();
    }

    public NoContentResult deleteRelationsToSecondary(final long secondaryId) {
        new HashSet<>(this.storage.keySet())
                .forEach(primaryId -> deleteRelation(primaryId, secondaryId));

        return noMappingError();
    }


    /**
     * Reads all sub-resources linked to a primary resource defined by the provided
     * primaryId
     *
     * @param primaryId
     * @param primaryId
     * @param predicate
     * @return
     */

    protected CollectionModelResult<T> readSecondariesByPredicate(
            final long primaryId,
            boolean onlyLinked,
            final Predicate<T> predicate,
            final Comparator<T> comparator,
            final long offset,
            final long size
    ) {
        var secondaries = loadSecondaries(primaryId, onlyLinked);
        var filteredResult = new LinkedList<>(secondaries.stream().filter(predicate).toList());
        filteredResult.sort(comparator);
        final CollectionModelResult<T> orderedResult = new CollectionModelResult<>(clone(primaryId, filteredResult));
        return InMemoryPaging.page(orderedResult, offset, size);
    }

    private Collection<T> loadSecondaries(final long primaryId, final boolean onlyLinked) {
        if (onlyLinked) {
            return this.storage.get(primaryId).stream()
                    .map(this::loadSecondary)
                    .filter(result -> !result.isEmpty())
                    .map(SingleModelResult::getResult)
                    .collect(Collectors.toList());
        } else {
            return getSecondaryStorage().readAll().getResult();
        }
    }

    protected abstract IDatabaseAccessObject<T> getSecondaryStorage();

    private SingleModelResult<T> loadSecondary(final long id) {
        return getSecondaryStorage().readById(id);
    }

    private NoContentResult noMappingError() {
        final NoContentResult errorResult = new NoContentResult();
        errorResult.setError(1, "No mapping between resources");
        return errorResult;
    }

    private SingleModelResult<T> clone(final long primaryId, final SingleModelResult<T> result) {
        return new SingleModelResult<>(clone(primaryId, result.getResult()));
    }

    private CollectionModelResult<T> clone(final long primaryId, final CollectionModelResult<T> result) {
        return new CollectionModelResult<>(clone(primaryId, result.getResult()));
    }

    private Collection<T> clone(final long primaryId, final Collection<T> result) {
        return result.stream().map(e -> clone(primaryId, e)).collect(Collectors.toList());
    }

    private T clone(final long primaryId, final T result) {
        final T clone = (T) ObjectUtils.cloneIfPossible(result);
        clone.setPrimaryId(primaryId);
        return clone;
    }
}
