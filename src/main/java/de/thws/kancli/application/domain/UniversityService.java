package de.thws.kancli.application.domain;

import de.thws.kancli.application.domain.models.University;
import de.thws.kancli.application.domain.models.UniversityId;
import de.thws.kancli.application.domain.results.ErrorCodes;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.UniversitiesResult;
import de.thws.kancli.application.domain.results.UniversityResult;
import de.thws.fiw.backendsystems.application.port.in.*;
import de.thws.fiw.backendsystems.application.port.out.*;
import de.thws.kancli.application.port.in.*;
import de.thws.kancli.application.port.out.*;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.IntStream;

@ApplicationScoped
public class UniversityService
	implements CreateUniversityUseCase, LoadUniversityByIdUseCase, LoadAllUniversitiesUseCase,
		UpdateUniversityUseCase, DeleteUniversityUseCase
{
	private static final Logger LOG = LoggerFactory.getLogger( UniversityService.class );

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
		LOG.info( "Loading all universities" );
		return this.readAllUniversitiesPort.loadAllUniversities( );
	}

	@Override public NoContentResult deleteUniversityById( UniversityId universityId )
	{
		final var result = this.readUniversityByIdPort.readUniversityById( universityId );
		final var returnValue = new NoContentResult();

		if( result.isEmpty() )
		{
			returnValue.setError( ErrorCodes.RESOURCE_TO_DELETE_NOT_FOUND, "id " + universityId );
		}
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

	@Override public NoContentResult updateUniversity( UniversityId universityId, University university )
	{
		final var result = this.readUniversityByIdPort.readUniversityById( universityId );
		final var returnValue = new NoContentResult();

		if( result.isEmpty() )
		{
			returnValue.setError( ErrorCodes.RESOURCE_TO_UPDATE_NOT_FOUND, "path id: " + universityId.getId() );
		}
		else if( universityId.getId() != university.getId().getId() )
		{
			returnValue.setError( ErrorCodes.RESOURCE_ID_DOES_NOT_MATCH, "path id: " + universityId.getId() + ", resource id: " + university.getId().getId() );
		}
		else
		{
			this.updateUniversityPort.updateUniversity( university );
		}

		return returnValue;
	}

	@PostConstruct
	public void populate( )
	{
		final var faker = new UniversityDataFaker();
		IntStream.range( 0, 100 ).mapToObj( _ -> faker.createModel( ) ).forEach( this::create );
	}
}
