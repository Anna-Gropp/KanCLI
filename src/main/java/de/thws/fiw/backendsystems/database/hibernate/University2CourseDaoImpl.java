package de.thws.fiw.backendsystems.database.hibernate;

import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.dao.University2CourseDAO;
import de.thws.fiw.backendsystems.database.models.CourseDBModel;
import de.thws.fiw.backendsystems.database.models.SuttonColumnConstants;
import de.thws.fiw.backendsystems.database.models.UniversityCourseDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;
import de.thws.fiw.backendsystems.database.results.NoContentResult;
import de.thws.fiw.backendsystems.database.results.SingleModelResult;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;

import javax.management.relation.Relation;
import java.util.Optional;

public class University2CourseDaoImpl implements University2CourseDAO {
    @Inject
    EntityManager entityManager;

    @Override
    @Transactional
    public CollectionModelResult<CourseDBModel> readByCourseName(long primaryId, boolean onlyLinked, String courseName, SearchParameter searchParameter) {
        return null;
    }

    @Override
    @Transactional
    public SingleModelResult<CourseDBModel> readById(long primaryId, long secondaryId) {
        var cb = this.entityManager.getCriteriaBuilder();
        var find = cb.createQuery(UniversityCourseDBModel.class);
        var rootEntry = find.from(UniversityCourseDBModel.class);

        var primaryIdEquals = cb.equal(rootEntry.get(SuttonColumnConstants.DB_RELATION_ID).get(SuttonColumnConstants.PRIMARY_ID), primaryId);
        var secondaryIdEquals = cb.equal(rootEntry.get(SuttonColumnConstants.DB_RELATION_ID).get(SuttonColumnConstants.SECONDARY_ID), secondaryId);
        find.where(primaryIdEquals, secondaryIdEquals);

        var result = this.entityManager.createQuery(find).getResultStream().findFirst();
        return result.map(relation -> new SingleModelResult<>(relation.getSecondaryModel())).orElseGet(SingleModelResult::new);
    }

    @Override
    @Transactional
    public CollectionModelResult<CourseDBModel> readAllSecondary(long primaryId, boolean onlyLinked) {
        return null;
    }

    @Override
    @Transactional
    public NoContentResult create(long primaryId, CourseDBModel secondary) {
        return null;
    }

    @Override
    @Transactional
    public NoContentResult update(long primaryId, CourseDBModel secondary) {
        return null;
    }

    @Override
    @Transactional
    public NoContentResult deleteRelation(long primaryId, long secondaryId) {
        return null;
    }

    @Override
    @Transactional
    public NoContentResult deleteRelationsFromPrimary(long primaryId) {
        return null;
    }

    @Override
    @Transactional
    public NoContentResult deleteRelationsToSecondary(long secondaryId) {
        return null;
    }
}
