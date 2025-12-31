package de.thws.kancli.adapters.out.persistence.mappers;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.adapters.out.persistence.entities.TagEntity;
import de.thws.kancli.application.domain.models.TagId;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TagMapper extends BaseMapper<Tag, TagEntity> {

    @Override
    public Tag toDomain(TagEntity entity) {
        if (entity == null) return null;

        return Tag.reconstitute(
            TagId.of(entity.getId()),
            entity.getName()
        );

    }

    @Override
    public TagEntity toEntity(Tag domain) {
        if (domain == null) return null;

        final TagEntity entity = TagEntity.create();
        if (domain.hasId()) {
            entity.setId(domain.getId().value());
        }
        entity.setName(domain.getName());

        return entity;
    }
}
