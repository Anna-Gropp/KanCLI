package de.thws.fiw.backendsystems.application.domain;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.application.domain.models.University;

public class UniversityDataFaker
{
	private final Faker faker = new Faker( );

	public University createModel( )
	{
		final var model = new University( );
		final var city = this.faker.address( ).city( );

		model.setUniversityName( "Fachhochschule " + city );
		model.setUniversityCity( city );
		model.setUniversityCountry( this.faker.address( ).country( ) );

		return model;
	}

}
