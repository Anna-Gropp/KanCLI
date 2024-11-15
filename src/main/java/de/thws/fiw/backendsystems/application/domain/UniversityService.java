package de.thws.fiw.backendsystems.application.domain;

import com.github.javafaker.Faker;
import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.NoContentResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversitiesResult;
import de.thws.fiw.backendsystems.application.domain.results.UniversityResult;
import de.thws.fiw.backendsystems.application.port.in.*;
import de.thws.fiw.backendsystems.application.port.out.*;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.stream.IntStream;

@ApplicationScoped
public class UniversityService
	implements CreateUniversityUseCase, LoadUniversityByIdUseCase, LoadAllUniversitiesUseCase,
	UpdateUniversityUseCase, DeleteUniversityUseCase
{
	private final Faker faker = new Faker( );

	@Inject
	private PersistUniversityPort persistUniversityPort;

	@Inject
	private ReadUniversityByIdPort readUniversityByIdPort;

	@Inject
	private ReadAllUniversitiesPort readAllUniversitiesPort;

	@Inject
	private DeleteUniversityPort deleteUniversityPort;

	@Inject
	private UpdateUniversityPort updateUniversityPort;

	public UniversityService( )
	{
	}

	@Override public NoContentResult create( University university )
	{
		return this.persistUniversityPort.persistUniversity( university );
	}

	@Override public UniversityResult loadUniversityById( UniversityId id )
	{
		return this.readUniversityByIdPort.readUniversityById( id );
	}

	@Override public UniversitiesResult loadAllUniversities( )
	{
		return this.readAllUniversitiesPort.loadAllUniversities( );
	}

	@Override public NoContentResult deleteUniversityById( UniversityId universityId )
	{
		final var result = this.readUniversityByIdPort.readUniversityById( universityId );
		final var returnValue = new NoContentResult();

		if( result.hasError() )
		{
			returnValue.setError();
		}
		else
		{
			this.deleteUniversityPort.deleteUniversity( result.getResult( ) );
		}

		return returnValue;
	}

	@Override public NoContentResult updateUniversity( University university )
	{
		this.updateUniversityPort.updateUniversity( university );
		return new NoContentResult();
	}

	@PostConstruct
	public void populate( )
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
