package de.thws.kancli.adapters.out.persistence.mappers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

public abstract class MapperTestTemplate<D, E> {

    protected abstract BaseMapper<D, E> mapper();

    protected abstract D createDomainInstance(String suffix);

    protected abstract void assertDomainEqualsEntity(D domain, E entity);
    protected abstract void assertDomainEqualsDomain(D original, D result);


    protected void setEntityId(E entity, Long id) {
        try {
            entity.getClass().getMethod("setId", Long.class).invoke(entity, id);
        } catch (Exception e) {
            throw new UnsupportedOperationException("Entity does not support setId(Long)");
        }
    }

    protected Long getDomainId(D domain) {
        try {
            Object id = domain.getClass().getMethod("getId").invoke(domain);
            if (id == null) return null;
            return (Long) id.getClass().getMethod("value").invoke(id);
        } catch (Exception e) {
            throw new UnsupportedOperationException("Domain does not support getId()");
        }
    }


    @Test
    void toEntityAndBack_shouldPreserveFields() {
        D original = createDomainInstance("1");
        E entity = mapper().toEntity(original);
        setEntityId(entity, 123L);

        D roundTripped = mapper().toDomain(entity);

        // check correctness of mapping
        assertDomainEqualsEntity(roundTripped, entity);

        // check that everything except ID is equal after round trip
        assertDomainEqualsDomain(original, roundTripped);
    }


    @Test
    void shouldReturnNullForNullInput() {
        assertNull(mapper().toEntity(null));
        assertNull(mapper().toDomain(null));
    }

    @Test
    void toEntityAndToDomain_shouldHandleListsWithNullElements() {
        D d1 = createDomainInstance("1");
        D d2 = null;
        D d3 = createDomainInstance("3");

        List<D> domains = Arrays.asList(d1, d2, d3);
        List<E> entities = mapper().toEntityList(domains);

        assertEquals(3, entities.size());
        assertNull(entities.get(1));

        setEntityId(entities.get(0), 1L);
        setEntityId(entities.get(2), 3L);

        List<D> mappedBack = mapper().toDomainList(entities);
        assertEquals(3, mappedBack.size());

        assertDomainEqualsDomain(d1, mappedBack.get(0));
        assertNull(mappedBack.get(1));
        assertDomainEqualsDomain(d3, mappedBack.get(2));
    }
}
