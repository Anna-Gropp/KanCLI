/*
 * Copyright 2019 University of Applied Sciences Würzburg-Schweinfurt, Germany
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package de.thws.fiw.backendsystems.adapter.out.persistence.inmemory;

import de.thws.fiw.backendsystems.domain.results.CollectionModelResult;
import de.thws.fiw.backendsystems.domain.results.NoContentResult;
import de.thws.fiw.backendsystems.domain.results.SingleModelResult;
import org.apache.commons.lang3.ObjectUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class AbstractInMemoryStorage<T extends AbstractInMemoryEntity> {
    protected Map<Long, T> storage;

    private AtomicLong nextId;

    protected AbstractInMemoryStorage() {
        this.storage = new HashMap<>();
        this.nextId = new AtomicLong(1L);
    }

    public NoContentResult create(final T model) {
        model.setId(nextId());
        this.storage.put(model.getId(), model);
        return new NoContentResult();
    }

    public SingleModelResult<T> readById(final long id) {
        if (this.storage.containsKey(id)) {
            return new SingleModelResult<>(clone(this.storage.get(id)));
        } else {
            return new SingleModelResult<>();
        }
    }

    public CollectionModelResult<T> readAll() {
        return this.readByPredicate(
                all(),
                byId(),
                0,
                Long.MAX_VALUE
        );
    }

    public NoContentResult update(final T model) {
        this.storage.put(model.getId(), model);
        return new NoContentResult();
    }

    public NoContentResult delete(final long id) {
        this.storage.remove(id);
        return new NoContentResult();
    }

    public void deleteAll() {
        this.storage.clear();
        this.nextId = new AtomicLong(1);
    }

    protected CollectionModelResult<T> readByPredicate(
            final Predicate<T> predicate,
            final Comparator<T> comparator,
            final long offset,
            final long size) {
        /* First, filter all results */
        final List<T> filteredResult = filterBy(predicate);

        /* Second, sort the result using the given comparator */
        filteredResult.sort(comparator);

        /* Third, page the result */
        final CollectionModelResult<T> orderedResult = new CollectionModelResult<>(clone(filteredResult));

        return InMemoryPaging.page(orderedResult, offset, size);
    }

    protected List<T> filterBy(final Predicate<T> predicate) {
        return this.storage.values().stream().filter(predicate).collect(Collectors.toList());
    }

    protected Predicate<T> all() {
        return p -> true;
    }

    protected Comparator<T> byId() {
        return Comparator.comparing(AbstractInMemoryEntity::getId);
    }

    private final long nextId() {
        return this.nextId.getAndIncrement();
    }

    private Collection<T> clone(final Collection<T> result) {
        return result.stream().map(this::clone).collect(Collectors.toList());
    }

    private T clone(final T result) {
        return (T) ObjectUtils.cloneIfPossible(result);
    }

}
