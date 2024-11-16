package de.thws.fiw.backendsystems.adapters.out.persistence;

import de.thws.fiw.backendsystems.application.domain.models.University;

import java.util.List;
import java.util.stream.Collectors;

public class Mapper
{
	public UniversityJpaEntity toEntity( University university )
	{
		final var returnValue = new UniversityJpaEntity( );

		returnValue.setId( university.getId( ).getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

	public List<University> toDomainModels( List<UniversityJpaEntity> resultList )
	{
		return resultList.stream( ).map( this::toDomainModel ).collect( Collectors.toList( ) );
	}

	public University toDomainModel( UniversityJpaEntity university )
	{
		final var returnValue = new University( );

		returnValue.getId( ).setId( university.getId( ) );
		returnValue.setUniversityName( university.getUniversityName( ) );
		returnValue.setUniversityCity( university.getUniversityCity( ) );
		returnValue.setUniversityCountry( university.getUniversityCountry( ) );

		return returnValue;
	}

}
