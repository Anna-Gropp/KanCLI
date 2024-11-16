package de.thws.fiw.backendsystems.adapters.in.api.adapter;

import de.thws.fiw.backendsystems.adapters.in.api.models.UniversityDTO;
import de.thws.fiw.backendsystems.application.domain.models.University;

import java.util.List;
import java.util.stream.Collectors;

public class Mapper
{
	public List<UniversityDTO> toApiModels( List<University> universities )
	{
		return universities.stream( ).map( this::toApiModel ).collect( Collectors.toList( ) );
	}

	public UniversityDTO toApiModel( University university )
	{
		final var returnValue = new UniversityDTO( );

		returnValue.setId( university.getId( ).getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

	public University toDomainModel( UniversityDTO universityModel )
	{
		final var returnValue = new University( );

		returnValue.getId( ).setId( universityModel.getId( ) );
		returnValue.setUniversityName( universityModel.getUniversityName( ) );
		returnValue.setUniversityCity( universityModel.getUniversityCity( ) );
		returnValue.setUniversityCountry( universityModel.getUniversityCountry( ) );

		return returnValue;
	}
}
