package de.thws.fiw.backendsystems.application;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.application.port.in.CreateUniversityUseCase;
import de.thws.fiw.backendsystems.application.port.in.LoadUniversityByIdUseCase;
import de.thws.fiw.backendsystems.application.port.out.PersistUniversityPort;
import de.thws.fiw.backendsystems.application.port.out.ReadUniversityByIdPort;
import de.thws.fiw.backendsystems.domain.University;
import de.thws.fiw.backendsystems.domain.UniversityId;
import de.thws.fiw.backendsystems.domain.UniversityResult;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.stream.IntStream;

@ApplicationScoped
public class UniversityService implements CreateUniversityUseCase, LoadUniversityByIdUseCase
{
	private final Faker faker = new Faker( );

	@Inject
	PersistUniversityPort persistUniversityPort;

	@Inject
	ReadUniversityByIdPort readUniversityByIdPort;

	public UniversityService( )
	{
	}

	@Override public void create( University university )
	{
		this.persistUniversityPort.persistUniversity( university );
	}

	@Override public UniversityResult loadUniversityById( UniversityId id )
	{
		return this.readUniversityByIdPort.readUniversityById( id );
	}

	@PostConstruct
	private void populate( )
	{
		IntStream.range( 0, 100 ).forEach( _ -> createModel( ) );
	}

	private void createModel( )
	{
		final var model = new University( );
		final var city = this.faker.address( ).city( );

		model.setUniversityName( "Fachhochschule " + city );
		model.setUniversityCity( city );
		model.setUniversityCountry( this.faker.address( ).country( ) );

		create( model );
	}
}
