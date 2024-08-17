package de.thws.fiw.backendsystems.services;

import de.thws.fiw.backendsystems.api.exceptions.IllegalUpdateException;
import de.thws.fiw.backendsystems.api.models.UniversityModel;
import de.thws.fiw.backendsystems.database.dao.SearchParameter;
import de.thws.fiw.backendsystems.database.hibernate.UniversityDaoImpl;
import de.thws.fiw.backendsystems.database.models.UniversityDBModel;
import de.thws.fiw.backendsystems.database.results.CollectionModelResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import org.modelmapper.ModelMapper;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class UniversityService {

    @Inject
    UniversityDaoImpl dao;

    private final ModelMapper modelMapper = new ModelMapper();

    public UniversityService() {
    }

    public List<UniversityModel> getAllUniversities(String query, long offset, long size) {
        final var param = new SearchParameter(offset, size);
        final var databaseResult = dao.readByQuery(query, param);
        return createResult(databaseResult);
    }

    public UniversityModel getUniversityById(long id) {
        final var databaseResult = dao.readById(id);
        if (databaseResult.isEmpty()) {
            throw new NotFoundException("University with ID " + id + " not found");
        } else {
            return createFrom(databaseResult.getResult());
        }
    }

    public UniversityModel createUniversity(UniversityModel model) {
        final var dbModel = createFrom(model);
        dao.create(dbModel);
        model.setId(dbModel.getId());
        return model;
    }

    public UniversityModel updateUniversity(long id, UniversityModel model) {
        if (id != model.getId()) {
            throw new IllegalUpdateException("ID in path and ID in model do not match");
        } else if (dao.readById(id).isEmpty()) {
            throw new NotFoundException("University with ID " + id + " not found");
        }

        final var dbModel = createFrom(model);
        dao.update(dbModel);
        return model;
    }

    public void deleteUniversity(long id) {
        dao.delete(id);
    }

    private UniversityModel createFrom(UniversityDBModel model) {
        return modelMapper.map(model, UniversityModel.class);
    }

    private UniversityDBModel createFrom(UniversityModel model) {
        return modelMapper.map(model, UniversityDBModel.class);
    }

    private Collection<UniversityModel> createFrom(Collection<UniversityDBModel> models) {
        return models.stream().map(this::createFrom).collect(Collectors.toList());
    }

    private List<UniversityModel> createResult(CollectionModelResult<UniversityDBModel> result) {
        return new LinkedList<>(createFrom(result.getResult()));
    }
}
