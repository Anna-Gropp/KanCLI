package de.thws.kancli.adapters.out.persistence.mappers;

import java.util.List;
import java.util.stream.Collectors;

public abstract class BaseMapper<D, E> {

    public abstract D toDomain(E entity);

    public abstract E toEntity(D domain);

    public List<D> toDomainList(List<E> entities) {
        return entities.stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    public List<E> toEntityList(List<D> domains) {
        return domains.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}