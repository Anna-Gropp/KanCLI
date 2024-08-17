package de.thws.fiw.backendsystems.services;

import de.thws.fiw.backendsystems.api.models.CourseModel;
import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.hibernate.UniversityDaoImpl;
import de.thws.fiw.backendsystems.database.inmemory.University2CourseInMemoryStorage;
import de.thws.fiw.backendsystems.database.models.CourseDBModel;
import de.thws.fiw.backendsystems.database.models.UniversityCourseDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.modelmapper.ModelMapper;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class UniversityCourseService {
    @Inject
    University2CourseInMemoryStorage dao;

    private final ModelMapper modelMapper = new ModelMapper();

    public UniversityCourseService() {
    }

    public List<CourseModel> getAllCourses(long primaryId, long offset, long size) {
        final var param = new SearchParameter(offset, size);
        final var databaseResult = dao.readByCourseName(primaryId, true, "", param);
        return createResult(databaseResult);
    }

    private CourseModel createFrom(CourseDBModel model) {
        return modelMapper.map(model, CourseModel.class);
    }

    private CourseDBModel createFrom(CourseModel model) {
        return modelMapper.map(model, CourseDBModel.class);
    }

    private Collection<CourseModel> createFrom(Collection<CourseDBModel> models) {
        return models.stream().map(this::createFrom).collect(Collectors.toList());
    }

    private List<CourseModel> createResult(CollectionModelResult<CourseDBModel> result) {
        return new LinkedList<>(createFrom(result.getResult()));
    }
}
