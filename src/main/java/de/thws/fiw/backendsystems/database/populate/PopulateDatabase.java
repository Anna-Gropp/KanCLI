package de.thws.fiw.backendsystems.database.populate;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.database.dao.UniversityDAO;
import de.thws.fiw.backendsystems.database.models.UniversityDBModel;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.stream.IntStream;

@ApplicationScoped
public class PopulateDatabase {
    private final Faker faker = new Faker();

    public void populate(UniversityDAO dao) {
        IntStream.range(0, 100).forEach(i -> createModel(dao));
    }



    private void createModel(UniversityDAO dao) {
        final var model = new UniversityDBModel();
        final var city = this.faker.address().city();
        model.setUniversityName("Fachhochschule " + city);
        model.setUniversityCity(city);
        model.setUniversityCountry(this.faker.address().country());
        dao.create(model);
    }
}
