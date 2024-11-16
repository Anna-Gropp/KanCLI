package de.thws.fiw.backendsystems.adapters.in.api.adapter;

import de.thws.fiw.backendsystems.adapters.in.api.exceptions.IllegalUpdateException;
import de.thws.fiw.backendsystems.adapters.in.api.models.UniversityDTO;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.domain.results.ErrorCodes;
import de.thws.fiw.backendsystems.application.port.in.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class UniversityServiceAdapter
{
	@Inject private CreateUniversityUseCase createUniversityUseCase;

	@Inject private LoadUniversityByIdUseCase loadUniversityByIdUseCase;

	@Inject private LoadAllUniversitiesUseCase loadAllUniversitiesUseCase;

	@Inject private DeleteUniversityUseCase deleteUniversityUseCase;

	@Inject private UpdateUniversityUseCase updateUniversityUseCase;

	private Mapper mapper = new Mapper( );

	public UniversityResult getUniversityById( long id )
	{
		final var requestedId = new UniversityId( id );
		final var domainResult = this.loadUniversityByIdUseCase.loadUniversityById( requestedId );

		if ( domainResult.isEmpty( ) )
		{
			throw new NotFoundException( );
		}
		else if ( domainResult.hasError( ) )
		{
			throw new InternalServerErrorException( domainResult.getErrorMessage( ) );
		}
		else
		{
			return new UniversityResult( this.mapper.toApiModel( domainResult.getResult( ) ) );
		}
	}

	public UniversitiesResult getAllUniversities( )
	{
		final var domainResult = this.loadAllUniversitiesUseCase.loadAllUniversities( );

		if ( domainResult.hasError( ) )
		{
			throw new InternalServerErrorException( domainResult.getErrorMessage( ) );
		}
		else
		{
			return new UniversitiesResult( this.mapper.toApiModels( domainResult.getResult( ) ) );
		}
	}

	public UniversityResult createNewUniversity( UniversityDTO universityModel )
	{
		final var domainUniversityModel = this.mapper.toDomainModel( universityModel );
		final var domainResult = this.createUniversityUseCase.create( domainUniversityModel );

		if ( domainResult.hasError( ) )
		{
			throw new InternalServerErrorException( domainResult.getErrorMessage( ) );
		}
		else
		{
			return new UniversityResult( this.mapper.toApiModel( domainUniversityModel ) );
		}
	}

	public void deleteUniversity( long id )
	{
		final var domainResult = this.deleteUniversityUseCase.deleteUniversityById( new UniversityId( id ) );

		if ( domainResult.hasError( ) )
		{
			if( domainResult.getErrorCode() == ErrorCodes.RESOURCE_TO_DELETE_NOT_FOUND )
			{
				throw new NotFoundException( domainResult.getErrorMessage( ) );
			}
			else
			{
				throw new InternalServerErrorException( domainResult.getErrorMessage( ) );
			}
		}
	}

	public void updateUniversity( long universityId, UniversityDTO universityModel )
	{
		final var domainUniversityId = new UniversityId( universityId  );
		final var domainUniversityModel = this.mapper.toDomainModel( universityModel );
		final var domainResult = this.updateUniversityUseCase.updateUniversity( domainUniversityId, domainUniversityModel);

		if ( domainResult.hasError( ) )
		{
			if( domainResult.getErrorCode() == ErrorCodes.RESOURCE_TO_UPDATE_NOT_FOUND )
			{
				throw new NotFoundException( domainResult.getErrorMessage( ) );
			}
			if( domainResult.getErrorCode() == ErrorCodes.RESOURCE_ID_DOES_NOT_MATCH )
			{
				throw new IllegalUpdateException( domainResult.getErrorMessage( ) );
			}
			else
			{
				throw new InternalServerErrorException( domainResult.getErrorMessage( ) );
			}
		}
	}
}

