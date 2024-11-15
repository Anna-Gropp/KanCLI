package de.thws.fiw.backendsystems.adapter.in.api.adapter;

import de.thws.fiw.backendsystems.adapter.in.api.models.UniversityModel;
import de.thws.fiw.backendsystems.adapter.in.api.results.CollectionUniversityModelResult;
import de.thws.fiw.backendsystems.adapter.in.api.results.SingleUniversityModelResult;
import de.thws.fiw.backendsystems.application.domain.models.University;
import de.thws.fiw.backendsystems.application.domain.models.UniversityId;
import de.thws.fiw.backendsystems.application.port.in.CreateUniversityUseCase;
import de.thws.fiw.backendsystems.application.port.in.LoadAllUniversitiesUseCase;
import de.thws.fiw.backendsystems.application.port.in.LoadUniversityByIdUseCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class UniversityServiceAdapter
{
	@Inject private CreateUniversityUseCase createUniversityUseCase;

	@Inject private LoadUniversityByIdUseCase loadUniversityByIdUseCase;

	@Inject private LoadAllUniversitiesUseCase loadAllUniversitiesUseCase;

	public SingleUniversityModelResult getUniversityById( long id )
	{
		final var requestedId = new UniversityId( id );
		return Optional.ofNullable( this.loadUniversityByIdUseCase.loadUniversityById( requestedId ).getResult( ) )
					   .map( r -> new SingleUniversityModelResult( toApiModel( r ) ) )
					   .orElseGet( SingleUniversityModelResult::new );
	}

	public CollectionUniversityModelResult getAllUniversities( )
	{
		return new CollectionUniversityModelResult(
			toApiModels( this.loadAllUniversitiesUseCase.loadAllUniversities( ).getResult( ) )
		);
	}

	public SingleUniversityModelResult createNewUniversity( UniversityModel universityModel )
	{
		final var uni = toDomainModel( universityModel );
		this.createUniversityUseCase.create( uni );
		return new SingleUniversityModelResult( toApiModel( uni ) );
	}

	private List<UniversityModel> toApiModels( List<University> universities )
	{
		return universities.stream( ).map( this::toApiModel ).collect( Collectors.toList( ) );
	}

	private UniversityModel toApiModel( University university )
	{
		final var returnValue = new UniversityModel( );

		returnValue.setId( university.getId( ).getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

	private University toDomainModel( UniversityModel universityModel )
	{
		final var returnValue = new University( );

		returnValue.getId( ).setId( universityModel.getId( ) );
		returnValue.setUniversityName( universityModel.getUniversityName( ) );
		returnValue.setUniversityCity( universityModel.getUniversityCity( ) );
		returnValue.setUniversityCountry( universityModel.getUniversityCountry( ) );

		return returnValue;
	}
}

