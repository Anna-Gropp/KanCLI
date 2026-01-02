package de.thws.kancli.adapters.out.persistence.repositories;

import de.thws.kancli.adapters.out.persistence.entities.TagEntity;
import de.thws.kancli.adapters.out.persistence.mappers.TagMapper;
import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.TagResult;
import de.thws.kancli.application.domain.results.TagsResult;
import de.thws.kancli.application.port.out.PageRequest;
import de.thws.kancli.application.port.out.tag.CreateTag;
import de.thws.kancli.application.port.out.tag.DeleteTag;
import de.thws.kancli.application.port.out.tag.UpdateTag;
import de.thws.kancli.application.port.out.tag.FindAllTags;
import de.thws.kancli.application.port.out.tag.FindTagById;
import de.thws.kancli.application.port.out.tag.FindTagByName;
import de.thws.kancli.application.port.out.tag.FindTagsByNameContaining;
import de.thws.kancli.application.port.out.tag.FindTagsByTask;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TagRepositoryImpl implements
    CreateTag,
    UpdateTag,
    DeleteTag,
    FindAllTags,
    FindTagById,
    FindTagByName,
    FindTagsByTask, 
    FindTagsByNameContaining {

    @Inject
    EntityManager em;

    @Inject
    TagMapper mapper;

   @Transactional
    public TagResult create(Tag tag) {
        if (tag.hasId()) {
            throw new IllegalArgumentException("New tag must not have an ID (was: " + tag.getId() + ")");
        }
        TagEntity entity = mapper.toEntity(tag);
        em.persist(entity);
        em.flush();
        return new TagResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public TagResult update(Tag tag) {
        if (!tag.hasId()) {
            throw new IllegalArgumentException("Tag to update must have an ID");
        }
        TagEntity entity = em.find(TagEntity.class, tag.getId().value());
        if (entity == null) {
            throw new IllegalArgumentException("Tag with ID " + tag.getId() + " not found");
        }
        entity.setName(tag.getName());
        em.merge(entity);
        em.flush();
        return new TagResult(mapper.toDomain(entity));
    }

    @Override
    @Transactional
    public NoContentResult deleteById(TagId tagId) {
        TagEntity entity = em.find(TagEntity.class, tagId.value());
        if (entity != null) {
            em.remove(entity);
        }
        return new NoContentResult();
    }

    @Override
    @Transactional
    public TagsResult findAll(PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TagEntity t ORDER BY t.id",
            "SELECT COUNT(t) FROM TagEntity t",
            null,
            null,
            pageRequest.offset(),
            pageRequest.size(),
            TagEntity.class,
            mapper::toDomain,
            TagsResult::new
        );
    }

    @Override
    @Transactional
    public TagResult findById(TagId tagId) {
        TagEntity entity = em.find(TagEntity.class, tagId.value());
        if (entity == null) {
            return new TagResult();  
        } else {
            return new TagResult(mapper.toDomain(entity));
        }       
    }

    @Override
    @Transactional
    public TagResult findByName(String name) {
        var query = em.createQuery("SELECT t FROM TagEntity t WHERE t.name = :name", TagEntity.class);
        var entity = query.setParameter("name", name).getResultStream().findFirst().orElse(null);
        if (entity == null) {
            return new TagResult();
        } else {
            return new TagResult(mapper.toDomain(entity));
        }
    }

    @Override
    @Transactional
    public TagsResult findByTaskId(TaskId taskId, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TagEntity t JOIN TaskTagEntity tt ON tt.id.tagId = t.id WHERE tt.id.taskId = :taskId ORDER BY t.id",
            "SELECT COUNT(t) FROM TagEntity t JOIN TaskTagEntity tt ON tt.id.tagId = t.id WHERE tt.id.taskId = :taskId",
            "taskId",
            taskId.value(),
            pageRequest.offset(),
            pageRequest.size(),
            TagEntity.class,
            mapper::toDomain,
            TagsResult::new
        );
    }

    @Override
    @Transactional
    public TagsResult findByNameContaining(String name, PageRequest pageRequest) {
        return RepositoryPagingUtil.findByAttributePaged(
            em,
            "SELECT t FROM TagEntity t WHERE t.name LIKE :name ORDER BY t.id",
            "SELECT COUNT(t) FROM TagEntity t WHERE t.name LIKE :name",
            "name",
            "%" + name + "%",
            pageRequest.offset(),
            pageRequest.size(),
            TagEntity.class,
            mapper::toDomain,
            TagsResult::new
        );
    }

    
}